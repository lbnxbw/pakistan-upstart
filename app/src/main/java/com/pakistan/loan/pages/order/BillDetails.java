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
//        String orderNo = getIntent().getStringExtra("orderNo");
//        apiService.orderDetail("2032021687314169857").enqueue(new Callback<ResultData<OrderDetailsQo>>() {
//
//            @Override
//            public void onResponse(Call<ResultData<OrderDetailsQo>> call, Response<ResultData<OrderDetailsQo>> response) {
//
//                if (Common.isValidReq(response)) {
//                    OrderDetailsQo detail = response.body().getData();
//
//                    binding.tvAmount.setText(String.valueOf("Rs." + detail.getLoanAmount()));
//
//                    binding.tvInterest.setText(String.valueOf("Rs." + detail.getInterest()));
//                    binding.disbursement.setText(String.valueOf("Rs." + detail.getTax()));
//                    binding.paymentOrderNo.setText(String.valueOf("Rs." + detail.getPaymentAmount()));
//                    binding.repayment.setText(String.valueOf("Rs." + detail.getSettlementAmount()));
//                    binding.loanAccount.setText(String.valueOf( detail.getLoanAccount()));
//                    binding.createTime.setText(detail.getCreateTime());
////
////                    binding.tvCreateTime.setText(detail.getCreateTime());
//
//
//                    Log.d("11111", "data: " + detail.toString());
//                }
//
//            }
//
//            @Override
//            public void onFailure(Call<ResultData<OrderDetailsQo>> call, Throwable t) {
//
//            }
//        });

    }


}