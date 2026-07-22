package com.pakistan.loan.pages.home;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.pakistan.loan.R;
import com.pakistan.loan.adapter.ProgressAdapter;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityNumberLoansBinding;
import com.pakistan.loan.model.GenerateRecordQo;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.PAppEvent;
import com.pakistan.loan.model.PUserWallet;
import com.pakistan.loan.model.PlaceAnOrderQo;
import com.pakistan.loan.model.ProductListQo;
import com.pakistan.loan.model.ProductTermsQo;
import com.pakistan.loan.model.QuotaMoneyQo;
import com.pakistan.loan.model.RiskControlData;
import com.pakistan.loan.model.getDeviceInfoQo;
import com.pakistan.loan.model.payChannelData;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.tabbar.TabBar;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.skytech.devicelock.wrapper.DeviceActivateParams;
import com.skytech.devicelock.wrapper.SkyTechDeviceLockManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NumberLoans extends AppCompatActivity {

    private ActivityNumberLoansBinding binding;

    private int dayId = 0;
    private int progressId = 0;
    private int loanAmount;
    private List<ProductTermsQo> ProductTermsData;
    private List<ProductListQo> ProductListData;
    private List<payChannelData> payChannelList;
    private boolean shouldInterceptBack = true;
    private QuotaMoneyQo data;
    private int dataIndex = 0;
    private static final int REQUEST_PHONE = 1001;
    GetUserInfoData myInfo = new GetUserInfoData();
    Dialog dialogProgress;
    ProgressBar progressBar;
    DialogOrbitLoading loadingDialog;
    String id = "2030228130148392962";
    String text = "Easypaisa";
    boolean testStatus = false;
    private String easyText;
    private String jazzText;
    private String gcashText;
    Dialog loanDialogStatus;
    String orderNo;
    private RecyclerView recyclerView;
    private ProgressAdapter adapter;
    private Integer phoneAmount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityNumberLoansBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());

        binding.toolbar.setOnClickListener(v -> {
            Intent intent = new Intent(this, TabBar.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
//            finish();
        });

        Common.transparentStatusBar(this);

        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(binding.topContent.getPaddingLeft(), statusBarHeight, binding.topContent.getPaddingRight(), binding.topContent.getPaddingBottom());

        binding.PaymentInformation.setOnClickListener(view -> {

            if (ClickUtils.isFastClick(1000)) {
                return;
            }

            binding.contentScroll.scrollTo(0,99999);

            if (!binding.ivAgreement.isSelected()) {
                showUnfollowDialog();
                return;
            }

            verifyPaymentChannel();
        });

        binding.ivAgreement.setOnClickListener(v -> {
            // 切换选中状态，图片会自动改变
            binding.ivAgreement.setSelected(!binding.ivAgreement.isSelected());
        });

        loadingDialog = new DialogOrbitLoading(this);
        loanDialogStatus = new Dialog(this);

        binding.rbJazz.setOnClickListener(view -> {
            binding.userAccount.setText(jazzText);
        });

        binding.rbEasy.setOnClickListener(view -> {
            binding.userAccount.setText(easyText);
        });

        binding.loan.setOnClickListener(view -> {
            Intent intent = new Intent(NumberLoans.this, WebViewActivity.class);
            intent.putExtra("url", "https://download.upstart.fit/uloan.html");
            startActivity(intent);
        });

        // 初始化
        initLoading();
        getInfo();
        getPayChannel();
        getQuotaMoney();
    }
    private void initRecyclerView() {
        recyclerView = findViewById(R.id.recycler_view);

        // 设置水平布局
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyclerView.setLayoutManager(layoutManager);

        // 创建适配器
        adapter = new ProgressAdapter(this);
        recyclerView.setAdapter(adapter);

        // 设置点击事件
        adapter.setOnItemClickListener(new ProgressAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position, ProgressAdapter.ProgressItem item) {
                Toast.makeText(NumberLoans.this,
                        "点击了：" + item.getProgressText(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadData() {
        // 创建数据列表
        List<ProgressAdapter.ProgressItem> list = new ArrayList<>();
        Integer id = 0;
        for (int i = 0; i < ProductListData.toArray().length; i++) {
            Boolean show = loanAmount >= ProductListData.get(i).getLimitAmount();
            if (loanAmount == ProductListData.get(i).getLimitAmount()) {
                id = i + 3;
            }
            list.add(new ProgressAdapter.ProgressItem(String.valueOf(ProductListData.get(i).getLimitAmount()), show));
        }
        // 设置数据
        adapter.updateData(list);

        scrollToPosition(id);
    }
    // 滚动到指定位置
    private void scrollToPosition(int position) {
        if (recyclerView != null && adapter != null && adapter.getItemCount() > position) {
            // 方法1：平滑滚动
            recyclerView.smoothScrollToPosition(position);
            // 或者方法2：立即滚动（无动画）
            // recyclerView.scrollToPosition(position);
        }
    }
    private void getQuotaMoney() {
        String phoneModel = SkyTechDeviceLockManager.getDeviceModelPublic();
        System.out.println("===phoneModel" + phoneModel);
        apiService.getQuotaMoney(phoneModel).enqueue(new Callback<ResultData<QuotaMoneyQo>>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(Call<ResultData<QuotaMoneyQo>> call, Response<ResultData<QuotaMoneyQo>> response) {
                if (Common.isValidReq(response)) {
                    QuotaMoneyQo quotaData = response.body().getData();
                    System.out.println("=====quota" + new Gson().toJson(response.body().getData()));
                    if (quotaData == null) {
                        // 设置默认值
                        binding.currencyCode.setText(AppConfig.CURRENCY_CODE);
                        binding.loanAmount.setText("0");
                        return;
                    }
                    data = quotaData;

                    //符号
                    binding.currencyCode.setText(AppConfig.CURRENCY_CODE);
                    //贷款金额
                    loanAmount = data.getLimitAmount();
                    binding.loanAmount.setText(String.valueOf(loanAmount));
                    // 进度条
                    ProductListData = data.getProductList();
                    phoneAmount = data.getPhoneAmount();

                    System.out.println("========进度条" + data.getProductList());

                    binding.overdueLock.setText(getString(R.string.overdue_lock_warning, data.getLockInFee()));

                    initRecyclerView();
                    loadData();

                    // messageProgress();
                    // 贷款期限数据
                    ProductTermsData = data.getProductTerms();

                    if (AppConfig.COUNTRY.equals("PK")) {
                        binding.rbGcash.setVisibility(View.GONE);
                        // 收款账户
                        List<PUserWallet> elist = data.getEasypaisaArr();

                        if (elist != null && !elist.isEmpty()) {
                            easyText = elist.get(0).getAccount();
                        } else {
                            binding.rbEasy.setVisibility(View.GONE);
                            binding.rbJazz.setChecked(true);
                        }

                        List<PUserWallet> jlist = data.getJazzcashArr();

                        if (jlist != null && !jlist.isEmpty()) {
                            jazzText = jlist.get(0).getAccount();
                        } else {
                            binding.rbJazz.setVisibility(View.GONE);
                            binding.rbEasy.setChecked(true);
                        }
                        if (jazzText == null || jazzText.isEmpty()) {
                            binding.userAccount.setText(easyText);
                        } else {
                            binding.userAccount.setText(jazzText);
                        }
                    } else {
                        binding.rbEasy.setVisibility(View.GONE);
                        binding.rbJazz.setVisibility(View.GONE);
                        binding.rbGcash.setChecked(true);
                        List<PUserWallet> glist = data.getGcashArr();
                        gcashText = glist.get(0).getAccount();
                    }

                    messageDay();
                } else {
                    MyToast.showCustom(NumberLoans.this, response.body().getMsg());
                }
            }

            @Override
            public void onFailure(Call<ResultData<QuotaMoneyQo>> call, Throwable t) {
                MyToast.showCustom(NumberLoans.this, getString(R.string.error_network_timeout));
            }
        });
    }

//    private void messageDay() {
//        //审核费
//        double tax = ProductTermsData.get(dayId).getTax();
//        binding.interestText.setText(AppConfig.CURRENCY_SYMBOL + (int) (tax * loanAmount));
//        //服务费
//        double interest = ProductTermsData.get(dayId).getInterest();
//        binding.auditText.setText(AppConfig.CURRENCY_SYMBOL + (int) (interest * loanAmount));
//        // 总还款额
//        binding.totalRepayText.setText(AppConfig.CURRENCY_SYMBOL + (int) (loanAmount));
//        //利息
//        double audit = ProductTermsData.get(dayId).getAudit();
//        binding.taxText.setText(AppConfig.CURRENCY_SYMBOL + (int) (audit * loanAmount));
//        // 到期日
//        String expire = ProductTermsData.get(dayId).getExpire();
//        binding.createTimeText.setText(expire);
//    }
    private void messageDay() {
        // 1. 先检查 ProductTermsData 是否为空
        if (ProductTermsData == null || ProductTermsData.isEmpty()) {
            System.out.println("Repayment" + "ProductTermsData 为空或未初始化");
            setDefaultValues();
            return;
        }

        // 3. 安全获取数据List<ProductTermsQo>
        ProductTermsQo orderListQo = ProductTermsData.get(dayId);
        if (orderListQo == null) {
            System.out.println("Repayment" + "ProductTermsData.get(" + dayId + ") 返回 null");
            // 打印所有可用的 key 方便调试
            setDefaultValues();
            return;
        }

        // 4. 安全获取各个字段值
        try {
            // 审核费 (tax)
            Double tax = orderListQo.getTax();
            if (tax != null) {
                binding.interestText.setText(AppConfig.CURRENCY_SYMBOL + (int) (tax * loanAmount));
            } else {
                binding.interestText.setText(AppConfig.CURRENCY_SYMBOL + "0");
                System.out.println("Repayment" + "tax 为 null");
            }

            // 服务费 (interest)
            Double interest = orderListQo.getInterest();
            if (interest != null) {
                binding.auditText.setText(AppConfig.CURRENCY_SYMBOL + (int) (interest * loanAmount));
            } else {
                binding.auditText.setText(AppConfig.CURRENCY_SYMBOL + "0");
                System.out.println("Repayment" + "interest 为 null");
            }

            // 总还款额 (loanAmount)
            binding.totalRepayText.setText(AppConfig.CURRENCY_SYMBOL + (int) (loanAmount));

            // 利息 (audit)
            Double audit = orderListQo.getAudit();
            if (audit != null) {
                binding.taxText.setText(AppConfig.CURRENCY_SYMBOL + (int) (audit * loanAmount));
            } else {
                binding.taxText.setText(AppConfig.CURRENCY_SYMBOL + "0");
                System.out.println("Repayment" + "audit 为 null");
            }

            // 到期日 (expire)
            String expire = orderListQo.getExpire();
            if (expire != null && !expire.isEmpty()) {
                binding.createTimeText.setText(expire);
            } else {
                binding.createTimeText.setText("未设置");
                System.out.println("Repayment" + "expire 为 null 或空");
            }

        } catch (Exception e) {
            System.out.println("Repayment" + "设置数据异常: " + e.getMessage());
            setDefaultValues();
        }
    }
    // 设置默认值的方法
    private void setDefaultValues() {
        binding.interestText.setText(AppConfig.CURRENCY_SYMBOL + "0");
        binding.auditText.setText(AppConfig.CURRENCY_SYMBOL + "0");
        binding.totalRepayText.setText(AppConfig.CURRENCY_SYMBOL + "0");
        binding.taxText.setText(AppConfig.CURRENCY_SYMBOL + "0");
        binding.createTimeText.setText("--");
    }
    private void messageProgress() {
        for (int i = 0; i < ProductListData.size(); i++) {
            if (loanAmount == ProductListData.get(i).getLimitAmount()) {
                progressId = i;
            }
        }
        for (int i = 0; i < ProductListData.size(); i++) {
            int progressIds = getResources().getIdentifier("progress" + i, "id", getPackageName());
            int greenBarIds = getResources().getIdentifier("green_bar" + i, "id", getPackageName());
            int greenIconIds = getResources().getIdentifier("green_icon" + i, "id", getPackageName());
            TextView progressView = findViewById(progressIds);
            if (progressView instanceof TextView) {
                progressView.setText(ProductListData.get(i).getLimitAmount() + "");
            }
            View greenBarsView = findViewById(greenBarIds);
            ImageView greenIconView = findViewById(greenIconIds);
            if (i <= progressId) {
                greenBarsView.setVisibility(View.VISIBLE);
                greenIconView.setImageResource(R.drawable.ic_achieved);
            } else {
                greenBarsView.setVisibility(View.GONE);
                greenIconView.setImageResource(R.drawable.ic_barlock);
            }
        }
    }

    // 验证收款渠道
    private void verifyPaymentChannel() {
        System.out.println("=== paychannel 666");
        Dialog dialog = new Dialog(NumberLoans.this);
        dialog.setContentView(R.layout.activity_dialog_verify);
        dialog.setContentView(R.layout.activity_dialog_verify);
        TextView wallet = dialog.findViewById(R.id.wallet);

        int selectedId = binding.radioGroup.getCheckedRadioButtonId();

        if(payChannelList == null || payChannelList.isEmpty()){
            apiService.payChannel().enqueue(new Callback<ResultData<List<payChannelData>>>() {
                @SuppressLint("SetTextI18n")
                @Override
                public void onResponse(Call<ResultData<List<payChannelData>>> call, Response<ResultData<List<payChannelData>>> response) {
                    if (Common.isValidReq(response)) {
                        payChannelList = response.body().getData();
                        System.out.println("=== paychannel" + response.body().getData());
                        binding.rbEasy.setText(payChannelList.get(0).getName());
                        binding.rbJazz.setText(payChannelList.get(1).getName());
                        if (AppConfig.COUNTRY.equals("PK")) {
                            text = selectedId == R.id.rb_easy ? payChannelList.get(0).getName() : payChannelList.get(1).getName();
                            wallet.setText(text);
                        } else {
                            wallet.setText("GCash");
                        }
                    } else {
                        MyToast.showCustom(NumberLoans.this, response.body().getMsg());
                    }
                }

                @Override
                public void onFailure(Call<ResultData<List<payChannelData>>> call, Throwable t) {
                    MyToast.showCustom(NumberLoans.this, getString(R.string.error_network_timeout));
                }
            });
        } else {
            if (AppConfig.COUNTRY.equals("PK")) {
                text = selectedId == R.id.rb_easy ? payChannelList.get(0).getName() : payChannelList.get(1).getName();
                wallet.setText(text);
            } else {
                wallet.setText("GCash");
            }
        }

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
        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
        Button btnConfirm = dialog.findViewById(R.id.btn_confirm);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            EditText walletInput = dialog.findViewById(R.id.wallet_input);
            String newNumber = walletInput.getText().toString().trim();
            String walletNumber = binding.userAccount.getText().toString().trim();

            if(newNumber.equals(walletNumber)){
                dialog.dismiss();
                loanApply();
            } else {
                MyToast.showCustom(NumberLoans.this, getString(R.string.wallet_error));
            }
        });

        dialog.show();
    }

    //弹窗
    private void showUnfollowDialog() {
        Dialog dialog = new Dialog(NumberLoans.this);
        dialog.setContentView(R.layout.activity_dialog_unfollow);
        TextView textView = dialog.findViewById(R.id.text);
        textView.setText((R.string.dialog_agree_loan_agreement));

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
        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
        Button btnConfirm = dialog.findViewById(R.id.btn_confirm);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            binding.ivAgreement.setSelected(!binding.ivAgreement.isSelected());
            dialog.dismiss();
            verifyPaymentChannel();
        });

        dialog.show();
    }

    private void LoanProgressDialog() {
        Dialog dialogPop = new Dialog(NumberLoans.this);
        dialogPop.setContentView(R.layout.activity_dialog_audit); // 替换为你的布局文件名
        Button goReturn = dialogPop.findViewById(R.id.go_return);
        // 设置窗口属性（圆角背景需要）
        if (dialogPop.getWindow() != null) {
            dialogPop.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = dialogPop.getWindow().getAttributes();
            params.width = dpToPx(260);  // 固定宽度 300dp
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            dialogPop.getWindow().setAttributes(params);
        }
        // 设置点击外部是否可取消
        dialogPop.setCancelable(false); // 点击外部可以取消
        dialogPop.setCanceledOnTouchOutside(false); // 点击外部可以取消
        // 显示弹窗
        dialogPop.show();
        goReturn.setOnClickListener(v -> {
            dialogPop.dismiss();
            PrefsUtil.saveShow(NumberLoans.this, "bottom");
            Intent intent = new Intent(NumberLoans.this, TabBar.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            SkyTechDeviceLockManager.releaseSDK();
            finish();
        });
    }

    /**
     * 申请贷款按钮
     */
    public void loanApply() {
        apiService.getRiskControl().enqueue(new Callback<ResultData<RiskControlData>>() {
            @Override
            public void onResponse(Call<ResultData<RiskControlData>> call, Response<ResultData<RiskControlData>> response) {
                if (Common.isValidReq(response)) {
                    System.out.println("===getIsApply" + response.body().getData().getIsApply());
                    // isApply  Approve通过 Reject拒绝
                    if (response.body().getData().getIsApply().equals("Approve")) {
                        nextLoanApply();
                    } else {
                        showUnfollowDialogs();
                    }
                } else {
                    showUnfollowDialogs();
                }
            }

            @Override
            public void onFailure(Call<ResultData<RiskControlData>> call, Throwable t) {
                showUnfollowDialogs();
            }
        });
    }

    private void showUnfollowDialogs() {
        Dialog dialog = new Dialog(NumberLoans.this);
        dialog.setContentView(R.layout.activity_dialog_unfollow);
        TextView textView = dialog.findViewById(R.id.text);
        textView.setText((R.string.qualification_not_met));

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
        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
        Button btnConfirm = dialog.findViewById(R.id.btn_confirm);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            dialog.dismiss();
        });

        dialog.show();
    }
    public void nextLoanApply() {
        loadingDialog.show();

        //获取选择的钱包
        int selectedId = binding.radioGroup.getCheckedRadioButtonId();

        // 钱包类型
        text = selectedId == R.id.rb_easy ? payChannelList.get(0).getName() : payChannelList.get(1).getName();

        // 钱包ID
        id = selectedId == R.id.rb_easy ? payChannelList.get(0).getId() : payChannelList.get(1).getId();

        // 钱包号
        String walletNumber = binding.userAccount.getText().toString().trim();

        SkyTechDeviceLockManager.initAndGetDeviceTag(this, AppConfig.LOCK_APP_ID, AppConfig.LOCK_APP_SECRET, new SkyTechDeviceLockManager.InitDeviceCallback() {
            @Override
            public void onInitSuccess(String s) {
                installLog("", 0, "first-initAndGetDeviceTag-onInitSuccess", s);
                apiService.getDeviceInfo(s).enqueue(new Callback<ResultData<getDeviceInfoQo>>() {
                    @Override
                    public void onResponse(Call<ResultData<getDeviceInfoQo>> call, Response<ResultData<getDeviceInfoQo>> response) {
                        if (Common.isValidReq(response)) {
                            if (!response.body().getData().getIsControlled()) {

                                String model = SkyTechDeviceLockManager.getDeviceModelPublic();

                                orderNo = s + generateOrderNo();

                                String channelText = "";
                                if (AppConfig.COUNTRY.equals("PK")) {
                                    channelText = selectedId == R.id.rb_easy ? "Easypaisa" : "Jazzcash";
                                } else {
                                    channelText = "gcash";
                                }
                                System.out.println("==channelText" + channelText);

                                GenerateRecordQo datas = GenerateRecordQo.builder().phoneModel(model).phoneAmount(phoneAmount).limitAmount(loanAmount).channel(channelText).deviceNo(orderNo).device(s).build();

                                apiService.generateRecord(datas).enqueue(new Callback<ResultData<Object>>() {
                                    @Override
                                    public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                                        if (Common.isValidReq(response)) {
                                            System.out.println("====注单成功");
                                        }
                                    }

                                    @Override
                                    public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                                    }
                                });
                                // 本金
                                double amount = data.getLimitAmount();

                                // 总还款
                                double rePay = (data.getLimitAmount() + data.getProductTerms().get(dataIndex).getTotalRepay());

                                long time = addDays(new Date(), 6).getTime();
//                                long time = new Date().getTime() - 24 * 60 * 60 * 1000 + 5 * 60 * 1000;
                                DeviceActivateParams deviceActivateParams = new DeviceActivateParams(
                                        AppConfig.MERCHANT_SN,
                                        AppConfig.MERCHANT_SECRET,
                                        orderNo,
                                        AppConfig.SING,
                                        AppConfig.COUNTRY,
                                        myInfo.getRealName(),
                                        walletNumber,
                                        myInfo.getCnic(),
                                        amount,
                                        new Date().getTime(),
                                        rePay,
                                        time,
                                        myInfo.getPhone());

//                                installLog(new Gson().toJson(deviceActivateParams), 0, "second-enableSecurityAndSyncData-front", s);
                                installLog("deviceActivateParams: orderNo=" + orderNo + ", amount=" + amount + ", rePay=" + rePay + ", walletNumber=" + walletNumber, 0, "second-enableSecurityAndSyncData-front", s);

                                setLoanDialog(getString(R.string.submit_2));

                                // 激活！！！！！！！！！！！
                                SkyTechDeviceLockManager.enableSecurityAndSyncData(NumberLoans.this, deviceActivateParams, new SkyTechDeviceLockManager.EnableSyncCallback() {
                                    @Override
                                    public void onEnableSuccess(String time) {
//                                        installLog(new Gson().toJson(deviceActivateParams), 0, "second-enableSecurityAndSyncData-onEnableSuccess", s);
                                        installLog("onEnableSuccess: orderNo=" + orderNo + ", device=" + s, 0, "second-enableSecurityAndSyncData-onEnableSuccess", s);

                                        PlaceAnOrderQo data = PlaceAnOrderQo.builder().phoneModel(model).phoneAmount(phoneAmount).limitAmount(loanAmount).channelId(id).channelText(text).deviceNo(orderNo).device(s).appId(AppConfig.APP_ID).build();
                                        installLog(new Gson().toJson(data), 0, "second-enableSecurityAndSyncData-PlaceAnOrderQo", s);

                                        apiService.placeAnOrder(data).enqueue(new Callback<ResultData<Object>>() {
                                            @Override
                                            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                                                loanDialogStatus.dismiss();
                                                LoanProgressDialog();
//                                                installLog(new Gson().toJson(response.body()), 0, "second-enableSecurityAndSyncData-onResponse", s);
                                                if (response.body() != null) {
                                                    installLog("placeAnOrder onResponse: " + response.body().getMsg(), 0, "second-enableSecurityAndSyncData-onResponse", s);
                                                } else {
                                                    installLog("placeAnOrder onResponse: body is null", 0, "second-enableSecurityAndSyncData-onResponse", s);
                                                }
                                            }

                                            @Override
                                            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                                                loanDialogStatus.dismiss();
                                                LoanProgressDialog();
                                                installLog(t.toString(), 0, "second-enableSecurityAndSyncData-onFailure", s);
                                            }
                                        });
                                    }

                                    @Override
                                    public void onEnableFail(int i, String s) {
                                        installLog(s, i, "second-enableSecurityAndSyncData-onEnableFail", s);
                                        loanDialogStatus.dismiss();
                                        handleErrors(i, s);
                                    }

                                    @Override
                                    public void onEnableNeedPermission(String[] strings) {
                                        loanDialogStatus.dismiss();
                                        ActivityCompat.requestPermissions(NumberLoans.this, strings, REQUEST_PHONE);
                                    }

                                    @Override
                                    public void onEnableProgress(String s) {
                                        System.out.println("on---------onEnableProgress" + s);
                                    }
                                });
                            } else {
                                loanDialogStatus.dismiss();
                                Dialog dialog = new Dialog(NumberLoans.this);
                                Button goReturn;
                                TextView title;
                                dialog.setContentView(R.layout.activity_dialog_no_network); // 替换为你的布局文件名
                                goReturn = dialog.findViewById(R.id.go_return);
                                title = dialog.findViewById(R.id.title);
                                title.setText(getString(R.string.dialog_device_activated));
                                // 设置窗口属性（圆角背景需要）
                                if (dialog.getWindow() != null) {
                                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                                    WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
                                    params.width = dpToPx(260);  // 固定宽度 300dp
                                    params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                                    params.gravity = Gravity.CENTER;
                                    dialog.getWindow().setAttributes(params);
                                }
                                // 设置点击外部是否可取消
                                dialog.setCancelable(false); // 点击外部可以取消
                                dialog.setCanceledOnTouchOutside(false); // 点击外部可以取消
                                // 显示弹窗
                                dialog.show();
                                goReturn.setOnClickListener(v -> {
                                    dialog.dismiss();
                                    Intent intent = new Intent(NumberLoans.this, TabBar.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                                    startActivity(intent);
                                    SkyTechDeviceLockManager.releaseSDK();
                                    finish();
                                });
                            }
                        } else {
                            MyToast.showCustom(NumberLoans.this, getString(R.string.error_network_timeout));
                        }
                    }

                    @Override
                    public void onFailure(Call<ResultData<getDeviceInfoQo>> call, Throwable t) {
                        MyToast.showCustom(NumberLoans.this, getString(R.string.error_network_timeout));
                        loanDialogStatus.dismiss();
                        loadingDialog.dismiss();
                    }
                });
            }

            @Override
            public void onInitFail(int i, String s) {
                System.out.println("新逻辑-------------" + s);
                installLog(s, i, "first-initAndGetDeviceTag-onInitFail", "");
                loanDialogStatus.dismiss();
                loadingDialog.dismiss();
                handleErrors(i, s);
            }

            @Override
            public void onInitNeedPermission(String[] strings) {
                loanDialogStatus.dismiss();
                loadingDialog.dismiss();
                ActivityCompat.requestPermissions(NumberLoans.this, strings, REQUEST_PHONE);
            }

            @Override
            public void onInitProgress(String s) {
                if ("Update completed".equals(s)) {
                    if (dialogProgress != null && dialogProgress.isShowing()) {
                        dialogProgress.dismiss();
                    }
                    progressBar.setProgress(100);
                    setLoanDialog(getString(R.string.submit_1));
                    return;
                }
                int progress = Integer.parseInt(s);

                if (dialogProgress != null && !dialogProgress.isShowing() && Integer.parseInt(s) == 0) {
                    setLoading();
                    dialogProgress.show();
                }

                progressBar.setProgress(progress);

                if (progress == 100 && dialogProgress.isShowing()) {
                    dialogProgress.dismiss();
                    setLoanDialog(getString(R.string.submit_1));
                }

            }
        });
    }
    private void setLoanDialog(String title) {
        loanDialogStatus.dismiss();
        loadingDialog.dismiss();
        loanDialogStatus.setContentView(R.layout.activity_dialog_auditng);
        ImageView ivGif = loanDialogStatus.findViewById(R.id.iv_gif);
        TextView titleInfo = loanDialogStatus.findViewById(R.id.title);
        titleInfo.setText(title);
        Glide.with(this)
                .load(R.drawable.aduit_gif2)
                .into(ivGif);
        // 设置窗口属性（圆角背景需要）
        if (loanDialogStatus.getWindow() != null) {
            loanDialogStatus.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = loanDialogStatus.getWindow().getAttributes();
            params.width = dpToPx(260);  // 固定宽度 300dp
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            loanDialogStatus.getWindow().setAttributes(params);
        }
        // 设置点击外部是否可取消
        loanDialogStatus.setCancelable(false); // 点击外部可以取消
        loanDialogStatus.setCanceledOnTouchOutside(false); // 点击外部可以取消
        // 显示弹窗
        loanDialogStatus.show();
    }

    void installLog(String s, Integer i, String name, String deviceSdk) {
        String phoneModel = SkyTechDeviceLockManager.getDeviceModelPublic();
        apiService.insertEvent(PAppEvent.builder().email(myInfo.getEmail()).deviceSdk(deviceSdk).content(s).device(phoneModel).eventCode(i).eventName(name).build()).enqueue(new Callback<ResultData<getDeviceInfoQo>>() {
            @Override
            public void onResponse(Call<ResultData<getDeviceInfoQo>> call, Response<ResultData<getDeviceInfoQo>> response) {
                System.out.println("response------" + response);
            }

            @Override
            public void onFailure(Call<ResultData<getDeviceInfoQo>> call, Throwable t) {

            }
        });
    }

    void initLoading() {
        dialogProgress = new Dialog(NumberLoans.this);
        dialogProgress.setContentView(R.layout.activity_dialog_loading);
        progressBar = dialogProgress.findViewById(R.id.progressBar);
        // 设置窗口属性（圆角背景需要）
        if (dialogProgress.getWindow() != null) {
            dialogProgress.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = dialogProgress.getWindow().getAttributes();
            params.width = dpToPx(260);  // 固定宽度 300dp
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            dialogProgress.getWindow().setAttributes(params);
        }
        // 设置点击外部是否可取消
        dialogProgress.setCancelable(false); // 点击外部可以取消
        dialogProgress.setCanceledOnTouchOutside(false); // 点击外部可以取消
    }

    void setLoading() {
        TextView[] letters = {dialogProgress.findViewById(R.id.t1), dialogProgress.findViewById(R.id.t2), dialogProgress.findViewById(R.id.t3), dialogProgress.findViewById(R.id.t4), dialogProgress.findViewById(R.id.t5), dialogProgress.findViewById(R.id.t6), dialogProgress.findViewById(R.id.t7)};
        for (int i = 0; i < letters.length; i++) {
            ObjectAnimator jump = ObjectAnimator.ofFloat(letters[i], "translationY", 0f, -40f, 0f);
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(letters[i], "scaleX", 1f, 1.2f, 1f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(letters[i], "scaleY", 1f, 1.2f, 1f);
            AnimatorSet set = new AnimatorSet();
            set.playTogether(jump, scaleX, scaleY);
            set.setDuration(700);
            set.setStartDelay(i * 120);
            set.setInterpolator(new AccelerateDecelerateInterpolator());
            set.start();
        }
    }

    void handleErrors(int code, String msg) {
        Dialog dialog = new Dialog(this);
        Button goReturn;
        TextView title;
        switch (code) {
            case -3:
                dialog.setContentView(R.layout.activity_dialog_no_network);
                goReturn = dialog.findViewById(R.id.go_return);
                // 设置窗口属性（圆角背景需要）
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
                    params.width = dpToPx(260);  // 固定宽度 300dp
                    params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                    params.gravity = Gravity.CENTER;
                    dialog.getWindow().setAttributes(params);
                }
                // 设置点击外部是否可取消
                dialog.setCancelable(false); // 点击外部可以取消
                dialog.setCanceledOnTouchOutside(false); // 点击外部可以取消
                // 显示弹窗
                dialog.show();
                goReturn.setOnClickListener(v -> {
                    dialog.dismiss();
                    Intent intent = new Intent(NumberLoans.this, TabBar.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    SkyTechDeviceLockManager.releaseSDK();
                    finish();
                });
                break;
            case 60004:
                dialog.setContentView(R.layout.activity_dialog_no_network); // 替换为你的布局文件名
                goReturn = dialog.findViewById(R.id.go_return);
                title = dialog.findViewById(R.id.title);
                title.setText(getString(R.string.dialog_network_fluctuation));
                // 设置窗口属性（圆角背景需要）
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
                    params.width = dpToPx(260);  // 固定宽度 300dp
                    params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                    params.gravity = Gravity.CENTER;
                    dialog.getWindow().setAttributes(params);
                }
                // 设置点击外部是否可取消
                dialog.setCancelable(false); // 点击外部可以取消
                dialog.setCanceledOnTouchOutside(false); // 点击外部可以取消
                // 显示弹窗
                dialog.show();
                goReturn.setOnClickListener(v -> {
                    dialog.dismiss();
                    Intent intent = new Intent(NumberLoans.this, TabBar.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    SkyTechDeviceLockManager.releaseSDK();
                    finish();
                });
                break;
            case 30021:
            case 1001:
                dialog.setContentView(R.layout.activity_dialog_no_network); // 替换为你的布局文件名
                goReturn = dialog.findViewById(R.id.go_return);
                title = dialog.findViewById(R.id.title);
                title.setText(getString(R.string.dialog_device_activated));
                // 设置窗口属性（圆角背景需要）
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
                    params.width = dpToPx(260);  // 固定宽度 300dp
                    params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                    params.gravity = Gravity.CENTER;
                    dialog.getWindow().setAttributes(params);
                }
                // 设置点击外部是否可取消
                dialog.setCancelable(false); // 点击外部可以取消
                dialog.setCanceledOnTouchOutside(false); // 点击外部可以取消
                // 显示弹窗
                dialog.show();
                goReturn.setOnClickListener(v -> {
                    dialog.dismiss();
                    Intent intent = new Intent(NumberLoans.this, TabBar.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    SkyTechDeviceLockManager.releaseSDK();
                    finish();
                });
                break;
            case -101:
                dialog.setContentView(R.layout.activity_dialog_no_network); // 替换为你的布局文件名
                goReturn = dialog.findViewById(R.id.go_return);
                title = dialog.findViewById(R.id.title);
                title.setText(getString(R.string.dialog_system_error));
                // 设置窗口属性（圆角背景需要）
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
                    params.width = dpToPx(260);  // 固定宽度 300dp
                    params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                    params.gravity = Gravity.CENTER;
                    dialog.getWindow().setAttributes(params);
                }
                // 设置点击外部是否可取消
                dialog.setCancelable(false); // 点击外部可以取消
                dialog.setCanceledOnTouchOutside(false); // 点击外部可以取消
                // 显示弹窗
                dialog.show();
                goReturn.setOnClickListener(v -> {
                    dialog.dismiss();
                    Intent intent = new Intent(NumberLoans.this, TabBar.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    SkyTechDeviceLockManager.releaseSDK();
                    finish();
                });
                break;
            case -105:
            case -106:
            case -107:
            case -108:
            case 1002:
            case 999:
            case 60000:
            case 60001:
            case 60002:
            case 60003:
            case 60005:
            case 10044:
            case 10006:
            case 10007:
            case 10039:
                dialog.setContentView(R.layout.activity_dialog_no_network); // 替换为你的布局文件名
                goReturn = dialog.findViewById(R.id.go_return);
                title = dialog.findViewById(R.id.title);
                title.setText(getString(R.string.dialog_unknown_error));
                // 设置窗口属性（圆角背景需要）
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
                    params.width = dpToPx(260);  // 固定宽度 300dp
                    params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                    params.gravity = Gravity.CENTER;
                    dialog.getWindow().setAttributes(params);
                }
                // 设置点击外部是否可取消
                dialog.setCancelable(false); // 点击外部可以取消
                dialog.setCanceledOnTouchOutside(false); // 点击外部可以取消
                // 显示弹窗
                dialog.show();
                goReturn.setOnClickListener(v -> {
                    dialog.dismiss();
                    Intent intent = new Intent(NumberLoans.this, TabBar.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    SkyTechDeviceLockManager.releaseSDK();
                    finish();
                });
                break;
            case -26:
            case -27:
                dialog.setContentView(R.layout.activity_dialog_no_network); // 替换为你的布局文件名
                goReturn = dialog.findViewById(R.id.go_return);
                title = dialog.findViewById(R.id.title);
                title.setText(getString(R.string.dialog_version_too_low));
                // 设置窗口属性（圆角背景需要）
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
                    params.width = dpToPx(260);  // 固定宽度 300dp
                    params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                    params.gravity = Gravity.CENTER;
                    dialog.getWindow().setAttributes(params);
                }
                // 设置点击外部是否可取消
                dialog.setCancelable(false); // 点击外部可以取消
                dialog.setCanceledOnTouchOutside(false); // 点击外部可以取消
                // 显示弹窗
                dialog.show();
                goReturn.setOnClickListener(v -> {
                    dialog.dismiss();
                    SkyTechDeviceLockManager.releaseSDK();
                    finish();
                });
                break;
            case -7:
                dialog.setContentView(R.layout.activity_dialog_no_network); // 替换为你的布局文件名
                goReturn = dialog.findViewById(R.id.go_return);
                title = dialog.findViewById(R.id.title);
                title.setText(getString(R.string.dialog_no_permission));
                // 设置窗口属性（圆角背景需要）
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
                    params.width = dpToPx(260);  // 固定宽度 300dp
                    params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                    params.gravity = Gravity.CENTER;
                    dialog.getWindow().setAttributes(params);
                }
                // 设置点击外部是否可取消
                dialog.setCancelable(false); // 点击外部可以取消
                dialog.setCanceledOnTouchOutside(false); // 点击外部可以取消
                // 显示弹窗
                dialog.show();
                goReturn.setOnClickListener(v -> {
                    dialog.dismiss();
                    Intent intent = new Intent(NumberLoans.this, TabBar.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    SkyTechDeviceLockManager.releaseSDK();
                    finish();
                });
                break;
            case -16:
                MyToast.showCustom(this, getString(R.string.error_agreement_not_signed));
                break;
            case 1212:
                MyToast.showCustom(this, getString(R.string.error_network_abnormal));
                break;
            case -1:
            case -2:
            case -4:
            case -8:
            case -9:
            case -102:
            case 1003:
                // 重启手机
                dialog.setContentView(R.layout.activity_dialog_restart); // 替换为你的布局文件名
                goReturn = dialog.findViewById(R.id.go_return);
                // 设置窗口属性（圆角背景需要）
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
                    params.width = dpToPx(260);  // 固定宽度 300dp
                    params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                    params.gravity = Gravity.CENTER;
                    dialog.getWindow().setAttributes(params);
                }
                // 设置点击外部是否可取消
                dialog.setCancelable(false); // 点击外部可以取消
                dialog.setCanceledOnTouchOutside(false); // 点击外部可以取消
                // 显示弹窗
                dialog.show();
                goReturn.setOnClickListener(v -> {
                    dialog.dismiss();
                    Intent intent = new Intent(NumberLoans.this, TabBar.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    SkyTechDeviceLockManager.releaseSDK();
                    finish();
                });
                break;
            case -104:
            case -103:
                // 手机不支持
                dialog.setContentView(R.layout.activity_dialog_not_conform_to);
                goReturn = dialog.findViewById(R.id.go_return);
                // 设置窗口属性（圆角背景需要）
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
                    params.width = dpToPx(260);  // 固定宽度 300dp
                    params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                    params.gravity = Gravity.CENTER;
                    dialog.getWindow().setAttributes(params);
                }
                // 设置点击外部是否可取消
                dialog.setCancelable(false); // 点击外部可以取消
                dialog.setCanceledOnTouchOutside(false); // 点击外部可以取消
                // 显示弹窗
                dialog.show();
                goReturn.setOnClickListener(v -> {
                    dialog.dismiss();
                    Intent intent = new Intent(NumberLoans.this, TabBar.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    SkyTechDeviceLockManager.releaseSDK();
                    finish();
                });
                break;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_PHONE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loanApply();
            } else {
                if (!ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_PHONE_STATE)) {
                    showPermissionDialog();
                } else {
                    System.out.println("lock--------被拒绝");
                }
            }
        }
    }

    private void showPermissionDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.activity_dialog_unfollow);
        TextView textView = dialog.findViewById(R.id.text);
        textView.setText(getString(R.string.dialog_permission_phone_required));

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
        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
        Button btnConfirm = dialog.findViewById(R.id.btn_confirm);
        btnConfirm.setText(getString(R.string.button_grant_permission));
        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
        });
        btnConfirm.setOnClickListener(v -> {
            openAppSettings();
            dialog.dismiss();
        });
        dialog.show();
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);
    }

    private void getInfo() {
        apiService.getInfo().enqueue(new Callback<ResultData<GetUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetUserInfoData>> call, Response<ResultData<GetUserInfoData>> response) {
                if (Common.isValidReq(response)) {
                    myInfo = response.body().getData();
                }
            }

            @Override
            public void onFailure(Call<ResultData<GetUserInfoData>> call, Throwable t) {

            }
        });
    }

    private void getPayChannel() {
        apiService.payChannel().enqueue(new Callback<ResultData<List<payChannelData>>>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(Call<ResultData<List<payChannelData>>> call, Response<ResultData<List<payChannelData>>> response) {
                if (Common.isValidReq(response)) {
                    payChannelList = response.body().getData();
                    binding.rbEasy.setText(payChannelList.get(0).getName());
                    binding.rbJazz.setText(payChannelList.get(1).getName());
                } else {
                    MyToast.showCustom(NumberLoans.this, response.body().getMsg());
                }
            }

            @Override
            public void onFailure(Call<ResultData<List<payChannelData>>> call, Throwable t) {
                MyToast.showCustom(NumberLoans.this, getString(R.string.error_network_timeout));
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (shouldInterceptBack) {
            // 拦截返回键，执行自定义操作
            Intent intent = new Intent(this, TabBar.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            SkyTechDeviceLockManager.releaseSDK();
            finish();
        } else {
            // 其他情况交给系统处理
            super.onBackPressed();
        }
    }

    // dp 转 px 工具方法
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    public static Date addDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTime();
    }

    public static String generateOrderNo() {
        return "" + System.currentTimeMillis() + (int) (Math.random() * 9000 + 1000);
    }

}