package com.pakistan.loan.pages.order;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;
import com.pakistan.loan.R;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityBillDetailsBinding;
import com.pakistan.loan.databinding.ActivityFeedbackSuggestionsBinding;
import com.pakistan.loan.model.OrderListQo;
import com.pakistan.loan.model.PayResult;
import com.pakistan.loan.model.PlaceAnOrderQo;
import com.pakistan.loan.model.RepayData;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.home.WebViewActivity;
import com.pakistan.loan.pages.my.Repayment;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.model.OrderDetailsQo;
import com.pakistan.loan.utils.MyToast;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class BillDetails extends AppCompatActivity {
    private ActivityBillDetailsBinding binding;
    DialogOrbitLoading loadingDialog;
    OrderListQo detail = new OrderListQo();
    Dialog dialog;
    Button goReturn;
    RadioGroup radioGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        binding = ActivityBillDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Common.transparentStatusBar(this);
        loadingDialog = new DialogOrbitLoading(this);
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
                String orderNo = getIntent().getStringExtra("order_no");
                placeAnOrderQo.setOrderNo(orderNo);
                placeAnOrderQo.setChannelText(text);
                apiService.repayment(placeAnOrderQo).enqueue(new Callback<ResultData<PayResult<RepayData>>>() {
                    @Override
                    public void onResponse(Call<ResultData<PayResult<RepayData>>> call, Response<ResultData<PayResult<RepayData>>> response) {
                        loadingDialog.dismiss();
                        if (Common.isValidReq(response)) {
                            RepayData data = response.body().getData().getData();
////                            Intent intent = new Intent(Intent.ACTION_VIEW);
//                            intent.setData(Uri.parse(data.getOrder_data()));
//                            startActivity(intent);

                            Intent intent = new Intent(BillDetails.this, WebViewActivity.class);
                            intent.putExtra("url", data.getOrder_data());
                            startActivity(intent);
                        } else {
                            MyToast.showCustom(BillDetails.this, getString(R.string.system_maintenance));
                        }
                    }
                    @Override
                    public void onFailure(Call<ResultData<PayResult<RepayData>>> call, Throwable t) {
                        loadingDialog.dismiss();
                    }
                });
            });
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
            @SuppressLint("ResourceAsColor")
            @Override
            public void onResponse(Call<ResultData<OrderListQo>> call, Response<ResultData<OrderListQo>> response) {
                if (Common.isValidReq(response)) {
                    detail = response.body().getData();

                    if (detail.getStatus() == 10) {
                        binding.loanType.setText(getString(R.string.application_failed));
                        binding.loanType.setTextColor(getResources().getColor(R.color.red));
                        binding.loanType.setBackgroundResource(R.drawable.bill_btn3);
                        binding.loanTitle.setText(AppConfig.CURRENCY_SYMBOL + detail.getAmountDue());
                        binding.orderTopNo.setVisibility(View.VISIBLE);
                        binding.orderBottomNo.setVisibility(View.VISIBLE);
                        binding.orderTop.setVisibility(View.GONE);
                        binding.orderBottom.setVisibility(View.GONE);
                    } else {
                        binding.orderTopNo.setVisibility(View.GONE);
                        binding.orderBottomNo.setVisibility(View.GONE);
                        binding.orderTop.setVisibility(View.VISIBLE);
                        binding.orderBottom.setVisibility(View.VISIBLE);
                    }
                    if (detail.getStatus() == 0 || detail.getStatus() == 1 || detail.getStatus() == 8) {
                        binding.loanPrompt.setText(getString(R.string.loan_prompt_wait));
                        binding.loanTitle.setText(getString(R.string.loan_title_placeholder));
                        binding.loanType.setText(getString(R.string.loan_status_lending));
                        binding.loanType.setTextColor(getResources().getColor(R.color.white));
                        binding.loanType.setBackgroundResource(R.drawable.bill_btn0);
                        binding.btnNextstep.setVisibility(View.GONE);
                    } else if (detail.getStatus() == 2) {
                        binding.loanPrompt.setText(getString(R.string.loan_prompt_repayment));
                        binding.loanTitle.setText(AppConfig.CURRENCY_SYMBOL + detail.getAmountDue());
                        long daysRemaining = calculateDaysRemaining(detail.getRepayTime());
                        if (daysRemaining == 0) {
                            binding.loanType.setText(getString(R.string.loan_status_due_today));
                            binding.loanType.setTextColor(getResources().getColor(R.color.red));
                            binding.loanType.setBackgroundResource(R.drawable.bill_btn3);
                            binding.btnNextstep.setVisibility(View.VISIBLE);
                            binding.loanWarning.setVisibility(View.VISIBLE);
                            binding.loanWarning.setText(getString(R.string.warning_due_today));
                        } else {
                            binding.loanType.setText(getString(R.string.remaining_days, daysRemaining));
                            binding.loanType.setTextColor(getResources().getColor(R.color.white));
                            binding.loanType.setBackgroundResource(R.drawable.bill_btn0);
                            binding.btnNextstep.setVisibility(View.VISIBLE);
                        }
                    } else if (detail.getStatus() == 3 || detail.getStatus() == 4 || detail.getStatus() == 5 || detail.getStatus() == 6) {
                        binding.loanPrompt.setText(getString(R.string.loan_prompt_repayment));
                        binding.loanTitle.setText(AppConfig.CURRENCY_SYMBOL + detail.getAmountDue());
                        binding.loanType.setText(getString(R.string.loan_status_settled));
                        binding.loanType.setTextColor(getResources().getColor(R.color.white));
                        binding.loanType.setBackgroundResource(R.drawable.bill_btn0);
                        binding.btnNextstep.setVisibility(View.GONE);
                    } else if (detail.getStatus() == 7) {
                        binding.loanPrompt.setText(getString(R.string.loan_prompt_repayment));
                        binding.loanTitle.setText(AppConfig.CURRENCY_SYMBOL + + detail.getAmountDue());
                        binding.loanType.setText(getString(R.string.loan_status_overdue));
                        binding.loanType.setTextColor(getResources().getColor(R.color.red));
                        binding.loanType.setBackgroundResource(R.drawable.bill_btn3);
                        binding.btnNextstep.setVisibility(View.VISIBLE);
                        binding.loanWarning.setVisibility(View.VISIBLE);
                        binding.rewardText.setVisibility(View.GONE);
//                    binding.overdueLock.setText(getString(R.string.overdue_lock_warning, response.body().getData().getLockInFee()));
                        binding.loanWarning.setText(getString(R.string.overdue_lock_warning, 1100));
                    } else if (detail.getStatus() == 9) {
                        binding.loanType.setText(getString(R.string.order_cancelled));
                        binding.loanType.setTextColor(getResources().getColor(R.color.red));
                        binding.loanType.setBackgroundResource(R.drawable.bill_btn3);
                        binding.loanTitle.setText(AppConfig.CURRENCY_SYMBOL + + detail.getAmountDue());
                    }
//                    if (detail.getSettlementAccount() == null) {
//                        binding.settlementAccount.setText("--");
//                    } else {
//                        binding.settlementAccount.setText(detail.getSettlementAccount());
//                    }

                    binding.overdueTime.setText(detail.getRepayTime());
                    binding.tvAmount.setText(AppConfig.CURRENCY_SYMBOL + detail.getLoanAmount());
                    binding.paymentOrderNo.setText(AppConfig.CURRENCY_SYMBOL + detail.getPaymentAmount());

                    binding.tvInterest.setText(AppConfig.CURRENCY_SYMBOL + detail.getInterest());
                    binding.disbursement.setText(AppConfig.CURRENCY_SYMBOL + detail.getTax());
                    binding.audit.setText(AppConfig.CURRENCY_SYMBOL + detail.getAudit());

                    //贷款金额
                    binding.loanAccount.setText(String.valueOf( detail.getLoanAccount()));

                    binding.createTime.setText(String.valueOf( detail.getCreateTime()));

                    if (detail.getStatus() == 4 || detail.getStatus() == 5 || detail.getStatus() == 6 || detail.getStatus() == 7) {
                        binding.dueMoney.setVisibility(View.VISIBLE);
                        binding.dueInterest.setVisibility(View.VISIBLE);
                        binding.dueDay.setVisibility(View.VISIBLE);
                        binding.dueDayTime.setVisibility(View.VISIBLE);
                        String dueInterestStr = String.format(Locale.getDefault(), "%.2f%%", detail.getOverdueInterest() * 10000 / 100);
                        binding.tvDueInterest.setText(dueInterestStr);
                        binding.tvDueDay.setText(getString(R.string.overdue_days_format, Integer.parseInt(detail.getOverdueDay())));
                        if (!(detail.getStatus() == 4 || detail.getStatus() == 5 || detail.getStatus() == 6)) {
                            binding.dueNext.setVisibility(View.VISIBLE);
                            binding.tvDueNext.setText(addTwoDaysToRepayTime(detail.getRepayTime(),Integer.parseInt(detail.getOverdueDay()) + 1));
                        }
                        String dueMoneyStr = String.format(Locale.getDefault(), "%.2f", (detail.getAmountDue() - detail.getSettlementAmount()) * 10000 / 10000);
                        binding.tvDueMoney.setText(AppConfig.CURRENCY_SYMBOL + dueMoneyStr);
                        binding.tvDueDayTime.setText(detail.getOverdueTime());
                    }
                }
            }
            @Override
            public void onFailure(Call<ResultData<OrderListQo>> call, Throwable t) {

            }
        });

    }
    public static String addTwoDaysToRepayTime(String repayTime,Integer day) {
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
    public static long calculateDaysRemaining(String targetTimeStr) {
        // 定义时间格式
        DateTimeFormatter formatter = null;
        // 解析目标时间
        LocalDateTime targetTime = null;
        // 获取当前时间
        LocalDateTime now = null;
        // 计算天数差
        long daysRemaining = 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            targetTime = LocalDateTime.parse(targetTimeStr, formatter);
            now = LocalDateTime.now();
            daysRemaining = ChronoUnit.DAYS.between(now, targetTime);
        }
        return daysRemaining;
    }
    // status 0 1 8 放款中  联系客服
    // 2 待还款
    // 3
}