package com.pakistan.loan.pages.order;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;
import com.pakistan.loan.R;
import com.pakistan.loan.databinding.ActivityBillDetailsBinding;
import com.pakistan.loan.databinding.ActivityFeedbackSuggestionsBinding;
import com.pakistan.loan.model.OrderListQo;
import com.pakistan.loan.utils.Common;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.model.OrderDetailsQo;

public class BillDetails extends AppCompatActivity {
    private ActivityBillDetailsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        binding = ActivityBillDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
        binding.btnNextstep.setOnClickListener(view -> {
            showUnfollowDialog();
        });
        binding.toolbar.setOnClickListener(view -> {
            finish();
        });
        loadOrder();
    }

    //弹窗
    private void showUnfollowDialog() {
        // 直接使用 Dialog，而不是 AlertDialog.Builder
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.activity_dialog_audit);

        // 设置窗口属性
        if (dialog.getWindow() != null) {
            // 关键：设置背景透明
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            // 设置宽度
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.width = dpToPx(260);  // 固定宽度 300dp
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            dialog.getWindow().setAttributes(params);
        }

        // 设置按钮点击事件
        Button btnCancel = dialog.findViewById(R.id.go_return);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    // dp 转 px 工具方法
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void loadOrder() {
        String orderNo = getIntent().getStringExtra("order_no");
        System.out.println("order_no" + orderNo);
        apiService.getOrderDetails(orderNo).enqueue(new Callback<ResultData<OrderListQo>>() {
            @Override
            public void onResponse(Call<ResultData<OrderListQo>> call, Response<ResultData<OrderListQo>> response) {
                if (Common.isValidReq(response)) {
                    OrderListQo detail = response.body().getData();
                    binding.tvAmount.setText("Rs." + detail.getLoanAmount());
                    binding.paymentOrderNo.setText("Rs." + detail.getPaymentAmount());

                    binding.tvInterest.setText("Rs." + detail.getInterest());
                    binding.disbursement.setText("Rs." + detail.getTax());

                    binding.repayment.setText("Rs." + detail.getSettlementAmount());
                    binding.loanAccount.setText(String.valueOf( detail.getLoanAccount()));

                    binding.overdueTime.setText(detail.getRepayTime());

                    if (detail.getPaymentTime() != null && !detail.getPaymentTime().isEmpty()) {
                        binding.createTime.setText(detail.getPaymentTime());
                    } else {
                        binding.createTime.setText("--");
                    }

                    // 0 1 8 放款中联系客服
                    // 2 提前还款
                    //
                }
            }
            @Override
            public void onFailure(Call<ResultData<OrderListQo>> call, Throwable t) {

            }
        });

    }


}