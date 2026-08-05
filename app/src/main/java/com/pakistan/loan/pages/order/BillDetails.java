package com.pakistan.loan.pages.order;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.R;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityBillDetailsBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.OrderListQo;
import com.pakistan.loan.model.PUserWallet;
import com.pakistan.loan.model.PayResult;
import com.pakistan.loan.model.PlaceAnOrderQo;
import com.pakistan.loan.model.RepayData;
import com.pakistan.loan.model.ResubmitTheOrderQo;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.home.WebViewActivity;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.utils.MyToast;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BillDetails extends AppCompatActivity {
    private ActivityBillDetailsBinding binding;
    DialogOrbitLoading loadingDialog;
    OrderListQo detail = new OrderListQo();
    Dialog dialog;
    Dialog dialogs;
    Button goReturn;
    RadioGroup radioGroup;
    Button goReturns;
    RadioGroup radioGroups;
    private GetUserInfoData myInfo = null;
    private List<PUserWallet> easyList = new ArrayList<>();
    private List<PUserWallet> jazzList = new ArrayList<>();
    private List<PUserWallet> gcashList = new ArrayList<>();
    private String loanAccount; // 钱包号
    private String channelText; // 收款渠道 Jazzcash ｜ Easypaisa
    private boolean isDestroyed = false;
    private Integer type = 0;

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

        // 还款选中渠道 ========================================================================================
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
        // 重新提交  ============================================================================================
        dialogs = new Dialog(this);
        dialogs.setContentView(R.layout.activity_dialog_selection_resubmit); // 替换为你的布局文件名
        goReturns = dialogs.findViewById(R.id.go_return);
        radioGroups = dialogs.findViewById(R.id.radio_group);
        // 设置窗口属性（圆角背景需要）
        if (dialogs.getWindow() != null) {
            dialogs.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = dialogs.getWindow().getAttributes();
            params.width = Common.dp2px(this,260);  // 固定宽度 300dp
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            dialogs.getWindow().setAttributes(params);
        }
        getInfo();

        // 切换还款末世模式  ============================================================================================
        // 重新提交 =============================================================================================
        findViewById(R.id.btn_resubmit).setOnClickListener(view -> {
            if (ClickUtils.isFastClick(1000)) {
                return;
            }
            if (AppConfig.COUNTRY.equals("PK")) {
                // 显示弹窗
                dialogs.show();
                RadioGroup easyGroup = dialogs.findViewById(R.id.easy_group);
                RadioGroup jazzGroup = dialogs.findViewById(R.id.jazz_group);
                easyGroup.setVisibility(View.GONE);
                jazzGroup.setVisibility(View.VISIBLE);


                if (myInfo.getEasypaisaArr() != null && !myInfo.getEasypaisaArr().isEmpty()) {

                    easyList = myInfo.getEasypaisaArr();
                    jazzList = myInfo.getJazzcashArr();

                    if (jazzList.size() > 0) {
                        RadioGroup radioGroupt = dialogs.findViewById(R.id.radio_group);
                        radioGroupt.check(R.id.rb_jazz);  // 选中 Jazzcash
                        easyGroup.setVisibility(View.GONE);
                        jazzGroup.setVisibility(View.VISIBLE);

                        loanAccount = jazzList.get(0).getAccount();
                        channelText = "Jazzcash";

                    } else {
                        RadioGroup radioGroupt = dialogs.findViewById(R.id.radio_group);
                        radioGroupt.check(R.id.rb_easy);  // 选中 Jazzcash
                        easyGroup.setVisibility(View.VISIBLE);
                        jazzGroup.setVisibility(View.GONE);

                        loanAccount = easyList.get(0).getAccount();
                        channelText = "Easypaisa";
                    }

                    System.out.println("====easyList" + easyList);
                    for (int i = 0; i < easyList.size(); i++) {
                        if (i == 0) {
                            RadioButton esayBut = dialogs.findViewById(R.id.easy_1);
                            esayBut.setText(easyList.get(0).getAccount());
                            esayBut.setVisibility(View.VISIBLE);
                        }
                        if (i == 1) {
                            RadioButton esayBut = dialogs.findViewById(R.id.easy_2);
                            esayBut.setText(easyList.get(1).getAccount());
                            esayBut.setVisibility(View.VISIBLE);
                        }
                        if (i == 2) {
                            RadioButton esayBut = dialogs.findViewById(R.id.easy_3);
                            esayBut.setText(easyList.get(2).getAccount());
                            esayBut.setVisibility(View.VISIBLE);
                        }
                    }
                }

                if (myInfo.getJazzcashArr() != null && !myInfo.getJazzcashArr().isEmpty()) {
                    for (int i = 0; i < jazzList.size(); i++) {
                        if (i == 0) {
                            RadioButton jazzBut = dialogs.findViewById(R.id.jazz_1);
                            jazzBut.setText(jazzList.get(0).getAccount());
                            jazzBut.setVisibility(View.VISIBLE);
                        }
                        if (i == 1) {
                            RadioButton jazzBut = dialogs.findViewById(R.id.jazz_2);
                            jazzBut.setText(jazzList.get(1).getAccount());
                            jazzBut.setVisibility(View.VISIBLE);
                        }
                        if (i == 2) {
                            RadioButton jazzBut = dialogs.findViewById(R.id.jazz_3);
                            jazzBut.setText(jazzList.get(2).getAccount());
                            jazzBut.setVisibility(View.VISIBLE);
                        }
                    }
                }

                RadioButton rbJazz = dialogs.findViewById(R.id.rb_jazz);
                rbJazz.setOnClickListener(v -> {
                    System.out.println("==1111111111");
                    easyGroup.setVisibility(View.GONE);
                    jazzGroup.setVisibility(View.VISIBLE);

                    if (jazzList.size() > 0) {
                        loanAccount = jazzList.get(0).getAccount();
                        channelText = "Jazzcash";
                    } else {
                        loanAccount = "";
                        channelText = "Jazzcash";
                    }
                });

                RadioButton rbEasy = dialogs.findViewById(R.id.rb_easy);
                rbEasy.setOnClickListener(v -> {
                    System.out.println("==2222222222");
                    easyGroup.setVisibility(View.VISIBLE);
                    jazzGroup.setVisibility(View.GONE);
                    if (easyList.size() > 0) {
                        loanAccount = easyList.get(0).getAccount();
                        channelText = "Easypaisa";
                    } else {
                        loanAccount = "";
                        channelText = "Easypaisa";
                    }
                });

                RadioButton easy1btn = dialogs.findViewById(R.id.easy_1);
                easy1btn.setOnClickListener(v -> {
                    loanAccount = easyList.get(0).getAccount();
                    channelText = "Easypaisa";
                });
                RadioButton easy2btn = dialogs.findViewById(R.id.easy_2);
                easy2btn.setOnClickListener(v -> {
                    loanAccount = easyList.get(1).getAccount();
                    channelText = "Easypaisa";
                });
                RadioButton easy3btn = dialogs.findViewById(R.id.easy_3);
                easy3btn.setOnClickListener(v -> {
                    loanAccount = easyList.get(2).getAccount();
                    channelText = "Easypaisa";
                });
                RadioButton jazz1btn = dialogs.findViewById(R.id.jazz_1);
                jazz1btn.setOnClickListener(v -> {
                    loanAccount = jazzList.get(0).getAccount();
                    channelText = "Jazzcash";
                });
                RadioButton jazz2btn = dialogs.findViewById(R.id.jazz_2);
                jazz2btn.setOnClickListener(v -> {
                    loanAccount = jazzList.get(1).getAccount();
                    channelText = "Jazzcash";
                });
                RadioButton jazz3btn = dialogs.findViewById(R.id.jazz_3);
                jazz3btn.setOnClickListener(v -> {
                    loanAccount = jazzList.get(2).getAccount();
                    channelText = "Jazzcash";
                });
                goReturns.setOnClickListener(v -> {
                    if (loanAccount == null || loanAccount.isEmpty()) {
                        System.out.println("===请选择钱包号");
                        MyToast.showCustom(BillDetails.this, getString(R.string.please_select_wallet_number));
                        return;
                    }
                    ResubmitTheOrderQo resubmitTheOrderQo = new ResubmitTheOrderQo();
                    String orderNo = getIntent().getStringExtra("order_no");
                    resubmitTheOrderQo.setId(orderNo);
                    resubmitTheOrderQo.setChannelText(channelText);
                    resubmitTheOrderQo.setLoanAccount(loanAccount);
                    System.out.println("=====提交" + orderNo + "|||" + channelText + "|||" + loanAccount);
                    apiService.resubmitTheOrder(resubmitTheOrderQo).enqueue(new Callback<ResultData<Object>>() {
                        @Override
                        public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                            if (Common.isValidReq(response)) {
                                System.out.println("=====提交");
                                loadingDialog.dismiss();
                                finish();
                            } else {
                                System.out.println("=====提交");
                                MyToast.showCustom(BillDetails.this, getString(R.string.wallet_errors));
                            }
                        }
                        @Override
                        public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                            loadingDialog.dismiss();
                        }
                    });
                    dialogs.dismiss();
                });
            } else {
                RadioGroup radioGroupt = dialogs.findViewById(R.id.radio_group);
                radioGroupt.setVisibility(View.GONE);
                RadioGroup gcashGroupt = dialogs.findViewById(R.id.gcash_group);
                gcashGroupt.setVisibility(View.VISIBLE);

                if (myInfo.getGcashArr() != null && !myInfo.getGcashArr().isEmpty()) {
                    gcashList = myInfo.getGcashArr();
                    channelText = "gcash";
                    loanAccount = gcashList.get(0).getAccount();

                    for (int i = 0; i < gcashList.size(); i++) {
                        if (i == 0) {
                            RadioButton gcashBut = dialogs.findViewById(R.id.gcash_1);
                            gcashBut.setText(easyList.get(0).getAccount());
                            gcashBut.setVisibility(View.VISIBLE);
                        }
                        if (i == 1) {
                            RadioButton gcashBut = dialogs.findViewById(R.id.gcash_2);
                            gcashBut.setText(easyList.get(1).getAccount());
                            gcashBut.setVisibility(View.VISIBLE);
                        }
                        if (i == 2) {
                            RadioButton gcashBut = dialogs.findViewById(R.id.gcash_3);
                            gcashBut.setText(easyList.get(2).getAccount());
                            gcashBut.setVisibility(View.VISIBLE);
                        }
                    }
                    RadioButton gcash1btn = dialogs.findViewById(R.id.gcash_1);
                    gcash1btn.setOnClickListener(v -> {
                        loanAccount = gcashList.get(0).getAccount();
                    });
                    RadioButton gcash2btn = dialogs.findViewById(R.id.gcash_2);
                    gcash2btn.setOnClickListener(v -> {
                        loanAccount = gcashList.get(1).getAccount();
                    });
                    RadioButton gcash3btn = dialogs.findViewById(R.id.gcash_3);
                    gcash3btn.setOnClickListener(v -> {
                        loanAccount = gcashList.get(2).getAccount();
                    });
                    goReturns.setOnClickListener(v -> {
                        if (loanAccount == null || loanAccount.isEmpty()) {
                            System.out.println("===请选择钱包号");
                            MyToast.showCustom(BillDetails.this, getString(R.string.please_select_wallet_number));
                            return;
                        }
                        ResubmitTheOrderQo resubmitTheOrderQo = new ResubmitTheOrderQo();
                        String orderNo = getIntent().getStringExtra("order_no");
                        resubmitTheOrderQo.setId(orderNo);
                        resubmitTheOrderQo.setChannelText(channelText);
                        resubmitTheOrderQo.setLoanAccount(loanAccount);
                        System.out.println("=====提交" + orderNo + "|||" + channelText + "|||" + loanAccount);
                        apiService.resubmitTheOrder(resubmitTheOrderQo).enqueue(new Callback<ResultData<Object>>() {
                            @Override
                            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                                if (Common.isValidReq(response)) {
                                    System.out.println("=====提交");
                                    loadingDialog.dismiss();
                                    finish();
                                } else {
                                    System.out.println("=====提交");
                                    MyToast.showCustom(BillDetails.this, getString(R.string.wallet_errors));
                                }
                            }
                            @Override
                            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                                loadingDialog.dismiss();
                            }
                        });
                        dialogs.dismiss();
                    });
                }
            }
        });

        binding.btnNextstep.setOnClickListener(view -> {
            if (ClickUtils.isFastClick(1000)) {
                return;
            }

            if (AppConfig.COUNTRY.equals("PK")) {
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
                    placeAnOrderQo.setPayType(type);
                    apiService.repayment(placeAnOrderQo).enqueue(new Callback<ResultData<PayResult<RepayData>>>() {
                        @Override
                        public void onResponse(Call<ResultData<PayResult<RepayData>>> call, Response<ResultData<PayResult<RepayData>>> response) {
                            loadingDialog.dismiss();
                            if (Common.isValidReq(response)) {
                                RepayData data = response.body().getData().getData();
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
            } else {
                PlaceAnOrderQo placeAnOrderQo = new PlaceAnOrderQo();
                String orderNo = getIntent().getStringExtra("order_no");
                placeAnOrderQo.setOrderNo(orderNo);
                placeAnOrderQo.setChannelText("gcash");
                placeAnOrderQo.setPayType(type);
                apiService.repayment(placeAnOrderQo).enqueue(new Callback<ResultData<PayResult<RepayData>>>() {
                    @Override
                    public void onResponse(Call<ResultData<PayResult<RepayData>>> call, Response<ResultData<PayResult<RepayData>>> response) {
                        loadingDialog.dismiss();
                        if (Common.isValidReq(response)) {
                            RepayData data = response.body().getData().getData();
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
            }
        });

        loadOrder();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        isDestroyed = true;
    }
    private void getInfo() {
        apiService.getInfo().enqueue(new Callback<ResultData<GetUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetUserInfoData>> call, Response<ResultData<GetUserInfoData>> response) {
                if (Common.isValidReq(response)) {
                    myInfo = response.body().getData();
//                    System.out.println("===myInfo" + new Gson().toJson(myInfo));
                } else {
                    MyToast.showCustom(BillDetails.this, response.body() != null ? response.body().getMsg() : getString(R.string.get_info_failed));
                }
            }

            @Override
            public void onFailure(Call<ResultData<GetUserInfoData>> call, Throwable t) {
                MyToast.showCustom(BillDetails.this, getString(R.string.network_connection_failed));
            }
        });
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
                if (isDestroyed || isFinishing()) {
                    Log.w("BillDetails", "Activity 已销毁，忽略回调");
                    return;
                }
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
                    if (detail.getStatus() == 0 || detail.getStatus() == 1) {
                        binding.loanPrompt.setText(getString(R.string.loan_prompt_wait));
                        binding.loanTitle.setText(getString(R.string.loan_title_placeholder));
                        binding.loanType.setText(getString(R.string.loan_status_lending));
                        binding.loanType.setTextColor(getResources().getColor(R.color.white));
                        binding.loanType.setBackgroundResource(R.drawable.bill_btn0);
                        binding.btnNextstep.setVisibility(View.GONE);
                    } else if (detail.getStatus() == 8) {
                        if (detail.getIsResubmit() == 0) {
                            binding.loanPrompt.setText(getString(R.string.loan_prompt_wait));
                            binding.loanTitle.setText(getString(R.string.loan_title_placeholder));
                            binding.loanType.setText(getString(R.string.loan_status_lending));
                            binding.loanType.setTextColor(getResources().getColor(R.color.white));
                            binding.loanType.setBackgroundResource(R.drawable.bill_btn0);
                            binding.btnNextstep.setVisibility(View.GONE);
                        } else {
                            binding.loanPrompt.setText(getString(R.string.please_resubmit));
                            binding.loanTitle.setText(getString(R.string.information_error));
                            binding.loanType.setText(getString(R.string.error));
                            binding.loanType.setTextColor(getResources().getColor(R.color.red));
                            binding.loanType.setBackgroundResource(R.drawable.bill_btn3);
                            binding.btnNextstep.setVisibility(View.GONE);
                            binding.rewardText.setVisibility(View.GONE);
                            findViewById(R.id.btn_resubmit).setVisibility(View.VISIBLE);
                        }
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
                        binding.loanWarning.setText(getString(R.string.overdue_lock_warning, 1100));
//                    binding.overdueLock.setText(getString(R.string.overdue_lock_warning, response.body().getData().getLockInFee()));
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

                    binding.tvInterest.setText(AppConfig.CURRENCY_SYMBOL + detail.getAudit());
                    binding.disbursement.setText(AppConfig.CURRENCY_SYMBOL + detail.getTax());
                    binding.audit.setText(AppConfig.CURRENCY_SYMBOL + detail.getInterest());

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

                    if (detail.getStatus() == 2 || detail.getStatus() == 7) {
                        binding.typeBox.setVisibility(View.VISIBLE);
                        binding.type1.setBackgroundResource(R.drawable.repayment_type1);
                        binding.type2.setBackgroundResource(R.drawable.repayment_type2);
                        binding.type1.setTextColor(Color.parseColor("#FF016839"));
                        binding.type2.setTextColor(Color.parseColor("#ffffff"));
                        binding.type1.setOnClickListener(view -> {
                            binding.type1.setBackgroundResource(R.drawable.repayment_type1);
                            binding.type2.setBackgroundResource(R.drawable.repayment_type2);
                            binding.type1.setTextColor(Color.parseColor("#FF016839"));
                            binding.type2.setTextColor(Color.parseColor("#ffffff"));
                            binding.loanPrompt.setText(getString(R.string.loan_prompt_repayment));
                            binding.loanTitle.setText(AppConfig.CURRENCY_SYMBOL + detail.getAmountDue());
                            binding.overdueTime.setText(detail.getRepayTime());
                            binding.btnNextstep.setText(R.string.pay_now_button);
                            type = 0;
                        });

                        binding.type2.setOnClickListener(view -> {
                            binding.type1.setBackgroundResource(R.drawable.repayment_type2);
                            binding.type2.setBackgroundResource(R.drawable.repayment_type1);
                            binding.type1.setTextColor(Color.parseColor("#ffffff"));
                            binding.type2.setTextColor(Color.parseColor("#FF016839"));
                            binding.loanPrompt.setText(getString(R.string.deferred_repayment));
                            binding.loanTitle.setText(String.valueOf(detail.getTax() + detail.getInterest() + detail.getAudit() + detail.getAmountDue() - detail.getSettlementAmount()));
                            String repayTimeStr = detail.getRepayTime();
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            Date repayTime = null;
                            try {
                                repayTime = sdf.parse(repayTimeStr);
                            } catch (ParseException e) {
                                e.printStackTrace();
                                // 如果解析失败，使用当前时间
                                repayTime = new Date();
                            }

                            // ✅ 如果获取的时间小于当前时间，使用当前时间
                            Date now = new Date();
                            if (repayTime.before(now)) {
                                repayTime = now;
                            }

                            Calendar calendar = Calendar.getInstance();
                            calendar.setTime(repayTime);
                            calendar.add(Calendar.DAY_OF_MONTH, 7);
                            Date newDate = calendar.getTime();
                            binding.overdueTime.setText(sdf.format(newDate));
                            type = 2;
                        });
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