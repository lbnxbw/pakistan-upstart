package com.pakistan.loan.pages.order;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.List;

import com.pakistan.loan.R;
import com.pakistan.loan.adapter.OrderAdapter;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.FragmentOrderBinding;
import com.pakistan.loan.model.OrderListQo;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderFragment extends Fragment {
    private FragmentOrderBinding binding;
    OrderAdapter indexRoomAdapter;
    String token = null;
    Dialog loanProgressDialog;

    private void initRecycler() {
        if (getContext() == null) return;
        binding.list.setLayoutManager(new LinearLayoutManager(getContext()));
        indexRoomAdapter = new OrderAdapter(getContext());
        indexRoomAdapter.clearData();
        binding.list.setAdapter(indexRoomAdapter);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentOrderBinding.inflate(inflater, container, false);
        int statusBarHeight = Common.getStatusBarHeight(requireContext());
        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
        initRecycler();
        if (PrefsUtil.getToken(requireContext()) != null && !PrefsUtil.getToken(requireContext()).isEmpty()) {
            getOrderList();
        }
        return binding.getRoot();
    }

    public void getOrderList() {
        // ✅ 检查 Fragment 是否存活
        if (!isAdded() || isDetached() || getActivity() == null) {
            return;
        }

        if (indexRoomAdapter != null) {
            indexRoomAdapter.clearData();
        }

        token = PrefsUtil.getToken(requireContext());
        if (token == null || token.isEmpty()) {
            if (binding != null) {
                binding.NoOrders.setVisibility(View.VISIBLE);
            }
            return;
        }

        apiService.getOrderList().enqueue(new Callback<ResultData<List<OrderListQo>>>() {
            @Override
            public void onResponse(Call<ResultData<List<OrderListQo>>> call, Response<ResultData<List<OrderListQo>>> response) {
                // ✅ 检查 Fragment 是否还存活
                if (!isAdded() || isDetached() || getActivity() == null) {
                    return;
                }

                // ✅ 检查 binding 是否为空
                if (binding == null) {
                    return;
                }

                if (Common.isValidReq(response)) {
                    if (response.body() != null) {
                        List<OrderListQo> list = response.body().getData();
                        if (list == null || list.isEmpty()) {
                            binding.NoOrders.setVisibility(View.VISIBLE);
                            stopPolling();
                        } else {
                            binding.NoOrders.setVisibility(View.GONE);

                            // 检查是否有状态为 0,1,8 的订单
                            boolean hasSpecialStatus = false;
                            for (OrderListQo order : list) {
                                int status = order.getStatus();
                                if (status == 0 || status == 1 || status == 8) {
                                    hasSpecialStatus = true;
                                    break;
                                }
                            }

                            // 如果有特殊状态，启动轮询
                            if (hasSpecialStatus) {
                                startPolling();
                            } else {
                                stopPolling();
                            }

                            // 更新列表数据
                            if (indexRoomAdapter != null) {
                                indexRoomAdapter.clearData();
                                indexRoomAdapter.addData(list);
                                setupRecyclerView();
                            }
                        }
                    } else {
                        binding.NoOrders.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onFailure(Call<ResultData<List<OrderListQo>>> call, Throwable t) {
                // ✅ 检查 Fragment 是否还存活
                if (!isAdded() || isDetached() || getActivity() == null) {
                    return;
                }

                // ✅ 检查 binding 是否为空
                if (binding != null) {
                    binding.NoOrders.setVisibility(View.VISIBLE);
                }
                if (getContext() != null) {
                    MyToast.showCustom(getContext(), getString(R.string.error_network_check));
                }
            }
        });
    }

    private Handler pollingHandler = new Handler(Looper.getMainLooper());
    private Runnable pollingRunnable;
    private boolean isPolling = false;

    /**
     * 开始轮询
     */
    private void startPolling() {
        if (isPolling) return;
        isPolling = true;
        pollingRunnable = new Runnable() {
            @Override
            public void run() {
                // ✅ 检查 Fragment 是否还存活
                if (!isAdded() || isDetached() || getActivity() == null) {
                    stopPolling();
                    return;
                }

                // 重新请求接口
                apiService.getOrderList().enqueue(new Callback<ResultData<List<OrderListQo>>>() {
                    @Override
                    public void onResponse(Call<ResultData<List<OrderListQo>>> call, Response<ResultData<List<OrderListQo>>> response) {
                        // ✅ 检查 Fragment 是否还存活
                        if (!isAdded() || isDetached() || getActivity() == null) {
                            stopPolling();
                            return;
                        }

                        if (binding == null) {
                            stopPolling();
                            return;
                        }
                        // ✅ 检查 response 是否有效
                        if (!Common.isValidReq(response)) {
                            if (isPolling) {
                                pollingHandler.postDelayed(pollingRunnable, 5000);
                            }
                            return;
                        }

                        if (response.body() == null) {
                            if (isPolling) {
                                pollingHandler.postDelayed(pollingRunnable, 5000);
                            }
                            return;
                        }

                        List<OrderListQo> list = response.body().getData();

                        if (indexRoomAdapter != null && indexRoomAdapter.orderList != null && indexRoomAdapter.orderList.isEmpty()) {
                            indexRoomAdapter.clearData();
                            indexRoomAdapter.addData(list);
                        }

                        if (list != null && !list.isEmpty()) {
                            boolean hasSpecialStatus = false;
                            for (OrderListQo order : list) {
                                int status = order.getStatus();
                                if (status == 0 || status == 1 || status == 8) {
                                    hasSpecialStatus = true;
                                    break;
                                } else if (status == 2) {
                                    if (indexRoomAdapter != null) {
                                        indexRoomAdapter.clearData();
                                        indexRoomAdapter.addData(list);
                                    }
                                    LoanProgressDialog(order);
                                }
                            }

                            // 如果还有特殊状态，继续轮询；否则停止
                            if (hasSpecialStatus && isPolling) {
                                pollingHandler.postDelayed(pollingRunnable, 10000);
                            } else {
                                stopPolling();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<ResultData<List<OrderListQo>>> call, Throwable t) {
                        // 失败时也继续轮询（可选）
                        if (isPolling) {
                            pollingHandler.postDelayed(pollingRunnable, 5000);
                        }
                    }
                });
            }
        };

        pollingHandler.postDelayed(pollingRunnable, 5000);
    }

    // 申请成功弹窗
    private void LoanProgressDialog(OrderListQo order) {
        // ✅ 检查 Fragment 是否存活
        if (!isAdded() || isDetached() || getActivity() == null) {
            return;
        }

        if (loanProgressDialog != null) {
            return;
        }

        loanProgressDialog = new Dialog(requireContext());
        loanProgressDialog.setContentView(R.layout.activity_dialog_loantrue);
        Button goReturn = loanProgressDialog.findViewById(R.id.go_return);
        TextView moneyType = loanProgressDialog.findViewById(R.id.money_type);
        TextView moneyId = loanProgressDialog.findViewById(R.id.money_id);

        moneyId.setText(getString(R.string.wallet_type_label) + order.getChannelText());
        moneyType.setText(getString(R.string.wallet_account_label) + order.getLoanAccount());

        if (loanProgressDialog.getWindow() != null) {
            loanProgressDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = loanProgressDialog.getWindow().getAttributes();
            params.width = dpToPx(260);
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            loanProgressDialog.getWindow().setAttributes(params);
        }

        loanProgressDialog.setCancelable(false);
        loanProgressDialog.setCanceledOnTouchOutside(false);
        loanProgressDialog.show();

        goReturn.setOnClickListener(v -> {
            if (loanProgressDialog != null && loanProgressDialog.isShowing()) {
                loanProgressDialog.dismiss();
                loanProgressDialog = null;
            }
        });
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    /**
     * 停止轮询
     */
    private void stopPolling() {
        isPolling = false;
        if (pollingHandler != null && pollingRunnable != null) {
            pollingHandler.removeCallbacks(pollingRunnable);
        }
    }

    /**
     * 设置RecyclerView
     */
    private void setupRecyclerView() {
        // ✅ 检查 Fragment 和 binding
        if (!isAdded() || isDetached() || getActivity() == null || binding == null) {
            return;
        }

        if (getContext() == null) {
            return;
        }

        binding.list.setLayoutManager(new GridLayoutManager(getContext(), 1));

        if (indexRoomAdapter != null) {
            indexRoomAdapter.setOnItemClickListener(new OrderAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(OrderListQo order) {
                    if (!isAdded() || isDetached() || getActivity() == null) {
                        return;
                    }
                    Intent intent = new Intent(getContext(), BillDetails.class);
                    intent.putExtra("order_no", String.valueOf(order.getId()));
                    startActivity(intent);
                }

                @Override
                public void onRepayClick(OrderListQo order) {
                    // 处理还款按钮点击
                }
            });
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // 停止轮询，防止内存泄漏
        stopPolling();

        // 关闭 dialog
        if (loanProgressDialog != null && loanProgressDialog.isShowing()) {
            try {
                loanProgressDialog.dismiss();
            } catch (Exception e) {
                e.printStackTrace();
            }
            loanProgressDialog = null;
        }

        binding = null;
        indexRoomAdapter = null;
    }
}