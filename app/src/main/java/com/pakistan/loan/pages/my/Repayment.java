package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityRepaymentBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.OrderListQo;
import com.pakistan.loan.model.PayResult;
import com.pakistan.loan.model.PlaceAnOrderQo;
import com.pakistan.loan.model.QuotaMoneyQo;
import com.pakistan.loan.model.RepayData;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.home.NumberLoans;
import com.pakistan.loan.pages.home.WebViewActivity;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.pages.order.BillDetails;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Repayment extends AppCompatActivity {

    private ActivityRepaymentBinding binding;
    private OrderListQo orderData;
    DialogOrbitLoading loadingDialog;
    List<QuotaMoneyQo> list;
    Dialog dialog;
    Button goReturn;
    RadioGroup radioGroup;
    String token = null;
    GetUserInfoData myInfo = new GetUserInfoData();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityRepaymentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        List<QuotaMoneyQo> list = Collections.emptyList();


        loadingDialog = new DialogOrbitLoading(this);

//        if (list == null || list.isEmpty()) {
//            // 没有数据
//            binding.layoutEmpty.setVisibility(View.GONE);
//        } else {
//            // 有数据
//            binding.layoutEmpty.setVisibility(View.VISIBLE);
//        }
        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );

        binding.toolbar.setOnClickListener(view -> {
            finish();
        });

        getUserInfo();

        binding.server.setOnClickListener(view -> {
            token = PrefsUtil.getToken(this);
            if(token == null || token.isEmpty()){
                Intent intent = new Intent(this, LoginActivity.class);
                startActivity(intent);
                return;
            }
            if(myInfo.getEmail() == null || myInfo.getEmail().isEmpty()) return;
            Intent intent = new Intent(this, WebViewActivity.class);
            intent.putExtra("url", "https://service.upstart.fit/h5/#/pages/chat/chat-box?email=" + myInfo.getEmail() + "&code=Aa11111&chatIdx=0");
            startActivity(intent);
        });

        dialog = new Dialog(this);
        dialog.setContentView(R.layout.activity_dialog_selection_method); // 替换为你的布局文件名
        goReturn = dialog.findViewById(R.id.go_return);
        radioGroup = dialog.findViewById(R.id.radio_group);
        // 设置窗口属性（圆角背景需要）
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.width = Common.dp2px(this,260);  // 固定宽度 300dp
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            dialog.getWindow().setAttributes(params);
        }

        binding.btnNextstep.setOnClickListener(view -> {
            if (ClickUtils.isFastClick(1000)) {
                return;
            }
            // 显示弹窗
            dialog.show();
            goReturn.setOnClickListener(v -> {
                int checkedId = radioGroup.getCheckedRadioButtonId();
                RadioButton radioButton = dialog.findViewById(checkedId);
                String text = radioButton.getText().toString();
                dialog.dismiss();
                loadingDialog.show();
                PlaceAnOrderQo placeAnOrderQo = new PlaceAnOrderQo();
                placeAnOrderQo.setOrderNo(orderData.getId());
                placeAnOrderQo.setChannelText(text);
                apiService.repayment(placeAnOrderQo).enqueue(new Callback<ResultData<PayResult<RepayData>>>() {
                    @Override
                    public void onResponse(Call<ResultData<PayResult<RepayData>>> call, Response<ResultData<PayResult<RepayData>>> response) {
                        loadingDialog.dismiss();
                        if (Common.isValidReq(response)) {
                            RepayData data = response.body().getData().getData();
                            Intent intent = new Intent(Repayment.this, WebViewActivity.class);
                            intent.putExtra("url", data.getOrder_data());
                            startActivity(intent);
                        } else {
                            MyToast.showCustom(Repayment.this, getString(R.string.system_maintenance));
                        }
                    }
                    @Override
                    public void onFailure(Call<ResultData<PayResult<RepayData>>> call, Throwable t) {
                        loadingDialog.dismiss();
                    }
                });
            });
        });

        getRePayMoney();
    }
    public void getUserInfo() {
        apiService.getInfo().enqueue(new Callback<ResultData<GetUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetUserInfoData>> call, Response<ResultData<GetUserInfoData>> response) {
                if (Common.isValidReq(response)) {
                    myInfo = response.body().getData();
                    PrefsUtil.saveUserInfo(Repayment.this,myInfo);
                }
            }
            @Override
            public void onFailure(Call<ResultData<GetUserInfoData>> call, Throwable t) {
            }
        });
    }
    public void getRePayMoney() {
        apiService.getRePayMoney().enqueue(new Callback<ResultData<OrderListQo>>() {
            @Override
            public void onResponse(Call<ResultData<OrderListQo>> call, Response<ResultData<OrderListQo>> response) {
                if (Common.isValidReq(response)) {
                    System.out.println("responxxx" + response.body().getData());
                    if (response.body().getData() != null) {
                        orderData = response.body().getData();
                        binding.layoutEmpty.setVisibility(View.VISIBLE);
                        binding.repaymentSettlement.setText(String.valueOf(orderData.getAmountDue()));
                        binding.repaymentAmount.setText(String.valueOf(orderData.getLoanAmount()));
                        binding.repaymentInterest.setText(getString(R.string.currency_rs) + " " + orderData.getInterest());
                        binding.repaymentTax.setText(getString(R.string.currency_rs) + " " + orderData.getTax());
                        binding.repaymentReview.setText(getString(R.string.currency_rs) + " " + orderData.getAudit());
                        binding.repaymentDate.setText(String.valueOf(orderData.getRepayTime()));
                        binding.layoutEmptyNone.setVisibility(View.GONE);
                        if (orderData.getStatus() == 7) {
                            binding.dueMoney.setVisibility(View.VISIBLE);
                            binding.dueInterest.setVisibility(View.VISIBLE);
                            binding.dueDay.setVisibility(View.VISIBLE);
                            binding.dueDayTime.setVisibility(View.VISIBLE);
                            String dueInterestStr = String.format(Locale.getDefault(), "%.2f%%", orderData.getOverdueInterest() * 10000 / 100);
                            binding.tvDueInterest.setText(dueInterestStr);
                            binding.tvDueDay.setText(getString(R.string.overdue_days_format, Integer.parseInt(orderData.getOverdueDay())));
                            binding.dueNext.setVisibility(View.VISIBLE);
                            binding.tvDueNext.setText(addTwoDaysToRepayTime(orderData.getRepayTime(), Integer.parseInt(orderData.getOverdueDay()) + 1));
                            String dueMoneyStr = String.format(Locale.getDefault(), "%.2f", (orderData.getAmountDue() - orderData.getSettlementAmount()) * 10000 / 10000);
                            binding.tvDueMoney.setText(getString(R.string.currency_rs) + dueMoneyStr);
                            binding.tvDueDayTime.setText(orderData.getOverdueTime());
                        }
                    } else {
                        binding.layoutEmpty.setVisibility(View.GONE);
                        binding.layoutEmptyNone.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onFailure(Call<ResultData<OrderListQo>> call, Throwable t) {
                System.out.println(getString(R.string.network_request_failed));
            }
        });
    }

    public static String addTwoDaysToRepayTime(String repayTime, Integer day) {
        if (repayTime == null || repayTime.isEmpty()) {
            return repayTime;
        }

        try {
            // 解析时间
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date date = sdf.parse(repayTime);

            // 使用Calendar加2天
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.DAY_OF_MONTH, day);

            // 格式化返回
            return sdf.format(calendar.getTime());
        } catch (Exception e) {
            e.printStackTrace();
            return repayTime;
        }
    }

}