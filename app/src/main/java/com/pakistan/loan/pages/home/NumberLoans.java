package com.pakistan.loan.pages.home;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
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
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.gson.Gson;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityNumberLoansBinding;
import com.pakistan.loan.model.OrderResult;
import com.pakistan.loan.model.PlaceAnOrderQo;
import com.pakistan.loan.model.ProductListQo;
import com.pakistan.loan.model.ProductTermsQo;
import com.pakistan.loan.model.QuotaMoneyQo;
import com.pakistan.loan.model.payChannelData;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.skytech.devicelock.wrapper.DeviceActivateParams;
import com.skytech.devicelock.wrapper.SkyTechDeviceLockManager;

import java.math.RoundingMode;
import java.util.Arrays;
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
    private static final int REQUEST_PHONE = 1001;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityNumberLoansBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());

        binding.toolbar.setOnClickListener(v -> {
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
            goApply();
        });

        binding.ivAgreement.setOnClickListener(v -> {
            // 切换选中状态，图片会自动改变
            binding.ivAgreement.setSelected(!binding.ivAgreement.isSelected());
        });

        binding.toolbar.setOnClickListener(view -> {
            finish();
        });

        // 初始化
        getpayChannel();
        getQuotaMoney();
    }

    private void getQuotaMoney() {
        apiService.getQuotaMoney().enqueue(new Callback<ResultData<QuotaMoneyQo>>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(Call<ResultData<QuotaMoneyQo>> call, Response<ResultData<QuotaMoneyQo>> response) {
                if (Common.isValidReq(response)) {
                    QuotaMoneyQo data = response.body().getData();
                    //贷款金额
                    loanAmount = data.getLimitAmount();
                    binding.loanAmount.setText(String.valueOf(loanAmount));
                    // 进度条
                    ProductListData = data.getProductList();
                    messageProgress();
                    //贷款期限数据
                    ProductTermsData = data.getProductTerms();
                    messageDay();
                } else {
                    MyToast.showCustom(NumberLoans.this, response.body().getMsg());
                }
            }

            @Override
            public void onFailure(Call<ResultData<QuotaMoneyQo>> call, Throwable t) {
                MyToast.showCustom(NumberLoans.this, "网络超时");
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
                progressView.setText("RS." + ProductListData.get(i).getLimitAmount());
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
        textView.setText("是否同意《贷款协议》");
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
            goApply();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void LoanProgressDialog() {
        // 创建 Dialog
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.activity_dialog_audit); // 替换为你的布局文件名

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
        Button goReturn = dialog.findViewById(R.id.go_return);
        goReturn.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });
    }

    private void goApply() {
        int selectedId = binding.radioGroup.getCheckedRadioButtonId();
        String id;
        String text;

        if (selectedId == R.id.rb_easy) {
            id = payChannelList.get(0).getId();
            text = payChannelList.get(0).getName();
        } else if (selectedId == R.id.rb_jazz) {
            id = payChannelList.get(1).getId();
            text = payChannelList.get(1).getName();
        } else {
            id = "2030228130148392962";
            text = "Easypaisa";
        }

        if (!binding.ivAgreement.isSelected()) {
            showUnfollowDialog();
            return;
        }

        SkyTechDeviceLockManager.initAndGetDeviceTag(
                this, AppConfig.LOCK_APP_ID, AppConfig.LOCK_APP_SECRET, new SkyTechDeviceLockManager.InitDeviceCallback() {
                    @Override
                    public void onInitSuccess(String s) {
                        SkyTechDeviceLockManager.initAndGetDeviceTag(
                                NumberLoans.this, AppConfig.LOCK_APP_ID, AppConfig.LOCK_APP_SECRET, new SkyTechDeviceLockManager.InitDeviceCallback() {
                                    @Override
                                    public void onInitSuccess(String s) {

//                                        double amount = Double.parseDouble(orderResult.getLoanAmount()
//                                                .setScale(2, RoundingMode.HALF_UP)
//                                                .toString());
//
//                                        double rePay = Double.parseDouble(orderResult.getSettlementAmount()
//                                                .setScale(2, RoundingMode.HALF_UP)
//                                                .toString());
//
//                                        DeviceActivateParams deviceActivateParams = new DeviceActivateParams(
//                                                AppConfig.MERCHANT_SN,
//                                                AppConfig.MERCHANT_SECRET,
//                                                orderResult.getId(),
//                                                new Date().getTime(),
//                                                AppConfig.SING,
//                                                AppConfig.COUNTRY,
//                                                orderResult.getName(),
//                                                orderResult.getLoanAccount(),
//                                                orderResult.getIdCardNumber(),
//                                                amount,
//                                                new Date().getTime(),
//                                                rePay,
//                                                orderResult.getOverdueTime().getTime()
//                                        );
//
//                                        System.out.println("on----------------" + new Gson().toJson(deviceActivateParams));
//
//                                        SkyTechDeviceLockManager.enableSecurityAndSyncData(NumberLoans.this, deviceActivateParams, new SkyTechDeviceLockManager.EnableSyncCallback() {
//                                            @Override
//                                            public void onEnableSuccess(String s) {
//                                                System.out.println("on---------onEnableSuccess" + s);
//                                            }
//
//                                            @Override
//                                            public void onEnableFail(int i, String s) {
//                                                System.out.println("on---------onEnableFail" + s);
//                                                System.out.println("on---------onEnableFail" + i);
//                                            }
//
//                                            @Override
//                                            public void onEnableNeedPermission(String[] strings) {
//                                                System.out.println("on---------onEnableNeedPermission" + Arrays.toString(strings));
//                                            }
//
//                                            @Override
//                                            public void onEnableProgress(String s) {
//                                                System.out.println("on---------onEnableProgress" + s);
//                                            }
//                                        });

                                    }

                                    @Override
                                    public void onInitFail(int i, String s) {

                                    }

                                    @Override
                                    public void onInitNeedPermission(String[] strings) {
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

                        if(i == 1003){
                            // 重启手机

                        }

                        if(i == 103){
                            // 手机不支持

                        }

                        System.out.println("on---------onInitFail" + s);
                        System.out.println("on---------onInitFail" + i);
                    }

                    @Override
                    public void onInitNeedPermission(String[] strings) {
                        ActivityCompat.requestPermissions(NumberLoans.this, strings, REQUEST_PHONE);
                    }

                    @Override
                    public void onInitProgress(String s) {
                        System.out.println("on---------onInitProgress" + s);
                    }

                }
        );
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
        textView.setText("需要电话权限，请前往设置开启权限，否则部分功能无法使用?");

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
        btnConfirm.setText("去授权");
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
                MyToast.showCustom(NumberLoans.this, "网络超时");
            }
        });
    }

    // dp 转 px 工具方法
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}