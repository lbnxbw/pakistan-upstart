package com.pakistan.loan.pages.home;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityNumberLoansBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.OrderResult;
import com.pakistan.loan.model.PAppEvent;
import com.pakistan.loan.model.PUserWallet;
import com.pakistan.loan.model.PlaceAnOrderQo;
import com.pakistan.loan.model.ProductListQo;
import com.pakistan.loan.model.ProductTermsQo;
import com.pakistan.loan.model.QuotaMoneyQo;
import com.pakistan.loan.model.getDeviceInfoQo;
import com.pakistan.loan.model.payChannelData;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.login.RegisterActivity;
import com.pakistan.loan.pages.my.MyFragment;
import com.pakistan.loan.pages.tabbar.TabBar;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.DeviceAppUtils;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.skytech.devicelock.wrapper.DeviceActivateParams;
import com.skytech.devicelock.wrapper.SkyTechDeviceLockManager;

import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityNumberLoansBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());

        binding.toolbar.setOnClickListener(v -> {
            Intent intent = new Intent(this, TabBar.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        Common.transparentStatusBar(this);

        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );

        binding.PaymentInformation.setOnClickListener(view -> {
            if (ClickUtils.isFastClick(1000)) {
                return;
            }
            goApply();
        });

        binding.ivAgreement.setOnClickListener(v -> {
            // 切换选中状态，图片会自动改变
            binding.ivAgreement.setSelected(!binding.ivAgreement.isSelected());
        });

        loadingDialog = new DialogOrbitLoading(this);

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
        getpayChannel();
        getQuotaMoney();
    }

    private void getQuotaMoney() {
        apiService.getQuotaMoney().enqueue(new Callback<ResultData<QuotaMoneyQo>>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(Call<ResultData<QuotaMoneyQo>> call, Response<ResultData<QuotaMoneyQo>> response) {
                if (Common.isValidReq(response)) {
                    data = response.body().getData();
                    //贷款金额
                    loanAmount = data.getLimitAmount();
                    binding.loanAmount.setText(String.valueOf(loanAmount));
                    // 进度条
                    ProductListData = data.getProductList();
                    messageProgress();
                    //贷款期限数据
                    ProductTermsData = data.getProductTerms();
                    // 收款账户
                    List<PUserWallet> elist = data.getEasypaisaArr();
                    if (elist != null && !elist.isEmpty()) {
                        easyText= elist.get(0).getAccount();
                    } else {
                        binding.rbEasy.setVisibility(View.GONE);
                        binding.rbJazz.setChecked(true);
                    }
                    List<PUserWallet> jlist = data.getJazzcashArr();
                    if (jlist != null && !jlist.isEmpty()) {
                        jazzText= jlist.get(0).getAccount();
                    } else {
                        binding.rbJazz.setVisibility(View.GONE);
                        binding.rbEasy.setChecked(true);
                    }
                    binding.userAccount.setText(easyText);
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

    private void messageDay() {
        double tax = ProductTermsData.get(dayId).getTax();
        binding.taxText.setText((int) (tax * 100) + "%");
        double interest = ProductTermsData.get(dayId).getInterest();
        binding.interestText.setText((int) (interest * 100) + "%");
        double totalRepay = ProductTermsData.get(dayId).getTotalRepay();
        binding.totalRepayText.setText("RS." + (int) (totalRepay + loanAmount));
        String expire = ProductTermsData.get(dayId).getExpire();
        binding.createTimeText.setText(expire);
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

    //弹窗
    private void showUnfollowDialog() {
        Dialog dialog = new Dialog(this);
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
            loadingDialog.show();
            new Handler(Looper.getMainLooper()).postDelayed(this::goApply, 500);
        });

        dialog.show();
    }

    private void LoanProgressDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.activity_dialog_audit); // 替换为你的布局文件名
        Button goReturn = dialog.findViewById(R.id.go_return);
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
            PrefsUtil.saveShow(this,"bottom");
            Intent intent = new Intent(this, TabBar.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void goApply() {

        int selectedId = binding.radioGroup.getCheckedRadioButtonId();

        if(selectedId == R.id.rb_easy){
            id = payChannelList.get(0).getId();
            text = payChannelList.get(0).getName();
        }

        if(selectedId == R.id.rb_jazz){
            id = payChannelList.get(1).getId();
            text = payChannelList.get(1).getName();
        }

        loadingDialog.show();

        if (!binding.ivAgreement.isSelected()) {
            showUnfollowDialog();
            loadingDialog.dismiss();
            return;
        }

        SkyTechDeviceLockManager.initAndGetDeviceTag(
                this, AppConfig.LOCK_APP_ID, AppConfig.LOCK_APP_SECRET, new SkyTechDeviceLockManager.InitDeviceCallback() {
                    @Override
                    public void onInitSuccess(String s) {
                        System.out.println("on---------成功");
                        SkyTechDeviceLockManager.initAndGetDeviceTag(
                                NumberLoans.this, AppConfig.LOCK_APP_ID, AppConfig.LOCK_APP_SECRET, new SkyTechDeviceLockManager.InitDeviceCallback() {
                                    @Override
                                    public void onInitSuccess(String device) {
                                        System.out.println("on---------" + device);
                                        apiService.getDeviceInfo(device).enqueue(new Callback<ResultData<getDeviceInfoQo>>() {
                                            @Override
                                            public void onResponse(Call<ResultData<getDeviceInfoQo>> call, Response<ResultData<getDeviceInfoQo>> response) {
                                                if (Common.isValidReq(response)) {
                                                    System.out.println( "on---------responseresponse" + response.body());
                                                    if (!response.body().getData().getIsControlled()) {
                                                        // 本金
                                                        double amount = data.getLimitAmount();

                                                        // 总还款
                                                        double rePay = (data.getLimitAmount() + data.getProductTerms().get(dataIndex).getTotalRepay());

                                                        String orderNo = device + generateOrderNo();

                                                        long time = addDays(new Date(), data.getProductTerms().get(dataIndex).getDay()).getTime();
//                                                        long time = new Date().getTime() - 24 * 60 * 60 * 1000 + 10 * 60 * 1000;

                                                        DeviceActivateParams deviceActivateParams = new DeviceActivateParams(
                                                                AppConfig.MERCHANT_SN,
                                                                AppConfig.MERCHANT_SECRET,
                                                                orderNo,
                                                                new Date().getTime(),
                                                                AppConfig.SING,
                                                                AppConfig.COUNTRY,
                                                                myInfo.getEmail(),
                                                                binding.userAccount.getText().toString().trim(),
                                                                myInfo.getCnic(),
                                                                amount,
                                                                new Date().getTime(),
                                                                rePay,
                                                                time
                                                        );

                                                        System.out.println("on----------------" + new Gson().toJson(deviceActivateParams));

                                                        if(testStatus){
                                                            PlaceAnOrderQo data = PlaceAnOrderQo.builder()
                                                                    .productId(ProductListData.get(progressId).getId())
                                                                    .channelId(id)
                                                                    .channelText(text)
                                                                    .deviceNo(orderNo)
                                                                    .device(device)
                                                                    .build();

                                                            apiService.placeAnOrder(data).enqueue(new Callback<ResultData<Object>>() {
                                                                @Override
                                                                public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                                                                    loadingDialog.dismiss();
                                                                    LoanProgressDialog();
                                                                }

                                                                @Override
                                                                public void onFailure(Call<ResultData<Object>> call, Throwable t) {

                                                                }
                                                            });
                                                        } else {
                                                            SkyTechDeviceLockManager.enableSecurityAndSyncData(NumberLoans.this, deviceActivateParams, new SkyTechDeviceLockManager.EnableSyncCallback() {
                                                                @Override
                                                                public void onEnableSuccess(String s) {
                                                                    PlaceAnOrderQo data = PlaceAnOrderQo.builder()
                                                                            .productId(ProductListData.get(progressId).getId())
                                                                            .channelId(id)
                                                                            .channelText(text)
                                                                            .deviceNo(orderNo)
                                                                            .device(device)
                                                                            .build();

                                                                    apiService.placeAnOrder(data).enqueue(new Callback<ResultData<Object>>() {
                                                                        @Override
                                                                        public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                                                                            loadingDialog.dismiss();
                                                                            LoanProgressDialog();
                                                                        }

                                                                        @Override
                                                                        public void onFailure(Call<ResultData<Object>> call, Throwable t) {

                                                                        }
                                                                    });
                                                                }

                                                                @Override
                                                                public void onEnableFail(int i, String s) {
                                                                    loadingDialog.dismiss();
                                                                    installLog(s,i,"initAndGetDeviceTag", "");
                                                                    handleErrors(i,s);
                                                                }

                                                                @Override
                                                                public void onEnableNeedPermission(String[] strings) {
                                                                    loadingDialog.dismiss();
                                                                    ActivityCompat.requestPermissions(NumberLoans.this, strings, REQUEST_PHONE);
                                                                }

                                                                @Override
                                                                public void onEnableProgress(String s) {
                                                                    System.out.println("on---------onEnableProgress" + s);
                                                                }
                                                            });
                                                        }
                                                    } else {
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
                                                            finish();
                                                        });
                                                    }
                                                }
                                            }
                                            @Override
                                            public void onFailure(Call<ResultData<getDeviceInfoQo>> call, Throwable t) {
                                                MyToast.showCustom(NumberLoans.this, getString(R.string.error_network_timeout));
                                            }
                                        });

                                    }

                                    @Override
                                    public void onInitFail(int i, String s) {
                                        loadingDialog.dismiss();
                                        installLog(s,i,"initAndGetDeviceTag", "");
                                        handleErrors(i,s);
                                    }

                                    @Override
                                    public void onInitNeedPermission(String[] strings) {
                                        loadingDialog.dismiss();
                                        ActivityCompat.requestPermissions(NumberLoans.this, strings, REQUEST_PHONE);
                                    }

                                    @Override
                                    public void onInitProgress(String s) {

                                    }
                                }
                        );
                    }

                    @Override
                    public void onInitFail(int i, String s) {
                        System.out.println("on---------initAndGetDeviceTag" + i);
                        System.out.println("on---------initAndGetDeviceTag" + s);
                        installLog(s,i,"initAndGetDeviceTag", "");
                        loadingDialog.dismiss();
                        handleErrors(i,s);
                    }

                    @Override
                    public void onInitNeedPermission(String[] strings) {
                        System.out.println("on---------" + Arrays.toString(strings));
                        loadingDialog.dismiss();
                        ActivityCompat.requestPermissions(NumberLoans.this, strings, REQUEST_PHONE);
                    }

                    @Override
                    public void onInitProgress(String s) {

                        if (dialogProgress != null && !dialogProgress.isShowing() && Integer.parseInt(s) == 0) {
                            setLoading();
                            dialogProgress.show();
                            loadingDialog.dismiss();
                        }

                        progressBar.setProgress(Integer.parseInt(s));

                        if(Integer.parseInt(s) == 100 && dialogProgress.isShowing()){
                            dialogProgress.dismiss();
                            goApply();
                        }

                    }
                }
        );
    }

    void installLog(String s,Integer i,String name,String deviceSdk){
        DeviceAppUtils deviceUtils = new DeviceAppUtils(NumberLoans.this);
        String phoneModel = deviceUtils.getPhoneModel();
        apiService.insertEvent(PAppEvent
                .builder()
                .email(myInfo.getEmail())
                .deviceSdk(deviceSdk)
                .content(s)
                .device(phoneModel)
                .eventCode(i)
                .eventName(name)
                .build()).enqueue(new Callback<ResultData<getDeviceInfoQo>>() {
            @Override
            public void onResponse(Call<ResultData<getDeviceInfoQo>> call, Response<ResultData<getDeviceInfoQo>> response) {
                System.out.println("response------" + response);
            }

            @Override
            public void onFailure(Call<ResultData<getDeviceInfoQo>> call, Throwable t) {

            }
        });
    }

    void initLoading(){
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

    void setLoading(){
        TextView[] letters = {
                dialogProgress.findViewById(R.id.t1),
                dialogProgress.findViewById(R.id.t2),
                dialogProgress.findViewById(R.id.t3),
                dialogProgress.findViewById(R.id.t4),
                dialogProgress.findViewById(R.id.t5),
                dialogProgress.findViewById(R.id.t6),
                dialogProgress.findViewById(R.id.t7)
        };
        for (int i = 0; i < letters.length; i++) {
            ObjectAnimator jump =
                    ObjectAnimator.ofFloat(letters[i], "translationY", 0f, -40f, 0f);
            ObjectAnimator scaleX =
                    ObjectAnimator.ofFloat(letters[i], "scaleX", 1f, 1.2f, 1f);
            ObjectAnimator scaleY =
                    ObjectAnimator.ofFloat(letters[i], "scaleY", 1f, 1.2f, 1f);
            AnimatorSet set = new AnimatorSet();
            set.playTogether(jump, scaleX, scaleY);
            set.setDuration(700);
            set.setStartDelay(i * 120);
            set.setInterpolator(new AccelerateDecelerateInterpolator());
            set.start();
        }
    }

    void handleErrors(int code,String msg){
        Dialog dialog = new Dialog(this);
        Button goReturn;
        TextView title;
        switch (code){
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
                    finish();
                });
                break;
            case -100:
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
                    finish();
                });
                break;
            case -104:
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
            case 30021:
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
                    finish();
                });
                break;
            case -16:
                MyToast.showCustom(this,getString(R.string.error_agreement_not_signed));
                break;
            case 1212:
                MyToast.showCustom(this,getString(R.string.error_network_abnormal));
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
                    finish();
                });
                break;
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
                    finish();
                });
                break;
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_PHONE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                goApply();
            } else {
                if (!ActivityCompat.shouldShowRequestPermissionRationale(
                        this, Manifest.permission.READ_PHONE_STATE)) {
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

    private void getpayChannel() {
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
        return "" + System.currentTimeMillis() + (int)(Math.random() * 9000 + 1000);
    }

}