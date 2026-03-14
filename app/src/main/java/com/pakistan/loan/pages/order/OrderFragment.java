package com.pakistan.loan.pages.order;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import com.pakistan.loan.adapter.OrderAdapter;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.FragmentOrderBinding;
import com.pakistan.loan.model.OrderListQo;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.pages.login.RegisterActivity;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;


import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderFragment extends Fragment {
    private FragmentOrderBinding binding;
    private OrderAdapter adapter;
    private List<OrderListQo> orderList = new ArrayList<>();
    String token = null;
    private void initRecycler() {
        binding.list.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new OrderAdapter(requireContext(), orderList);
        binding.list.setAdapter(adapter);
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
        getOrderList();
        return binding.getRoot();
    }

    public void getOrderList() {
        token = PrefsUtil.getToken(requireContext());
        if(token == null || token.isEmpty()){
            binding.NoOrders.setVisibility(View.VISIBLE);
            return;
        }
        apiService.getOrderList().enqueue(new Callback<ResultData<List<OrderListQo>>>() {
            @Override
            public void onResponse(Call<ResultData<List<OrderListQo>>> call, Response<ResultData<List<OrderListQo>>> response) {
                if (response.body() != null) {
                    List<OrderListQo> list = response.body().getData();
                    if (list == null || list.isEmpty()) {
                        binding.NoOrders.setVisibility(View.VISIBLE);
                    } else {
                        binding.NoOrders.setVisibility(View.GONE);
                        List<OrderListQo> orderList = response.body().getData();
                        System.out.println("orderListorderList" + orderList);
                        OrderAdapter indexRoomAdapter = new OrderAdapter(requireContext(), orderList);
//                        indexRoomAdapter.clearData();
                        binding.list.setLayoutManager(
                                new GridLayoutManager(getContext(), 1)
                        );
                        binding.list.setAdapter(indexRoomAdapter);
                        indexRoomAdapter.setOnItemClickListener(new OrderAdapter.OnItemClickListener() {
                            @Override
                            public void onItemClick(OrderListQo order) {
                                // 处理整个item点击（如果还有的话）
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
                } else {
                    binding.NoOrders.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<ResultData<List<OrderListQo>>> call, Throwable t) {
                MyToast.showCustom(getContext(), "网络超时，请检查网络连接");
            }
        });
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}