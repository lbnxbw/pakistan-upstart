package com.pakistan.loan.pages.login;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.support.annotation.NonNull;
import android.telephony.TelephonyManager;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;

import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.common.GooglePlayServicesNotAvailableException;
import com.google.android.gms.common.GooglePlayServicesRepairableException;
import com.google.gson.Gson;
import com.pakistan.loan.base.BaseActivity;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.model.OpeninStallQo;
import com.pakistan.loan.model.PAppEvent;
import com.pakistan.loan.model.getDeviceInfoQo;
import com.pakistan.loan.model.phoneLoginQo;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.home.HomeFragment;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityLoginBinding;
import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.pages.home.WebViewActivity;
import com.pakistan.loan.pages.tabbar.TabBar;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.utils.Validator;
import com.skytech.devicelock.wrapper.SkyTechDeviceLockManager;

import java.util.Date;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    ActivityLoginBinding binding;
    private Fragment homeFragment;
    DialogOrbitLoading loadingDialog;
    private CountDownTimer countDownTimer;
    private static final long COUNT_DOWN_TOTAL = 60000; // 60秒
    private static final long COUNT_DOWN_INTERVAL = 1000; // 1秒间隔
    private Boolean type = true;
    private String cachedId;
    private String debugText = "无问题";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );



        homeFragment = new HomeFragment();
        //去注册
//        binding.btnRegister.setOnClickListener(view -> {
//            Intent intent = new Intent(binding.btnRegister.getContext(), RegisterActivity.class);
//            startActivity(intent);
//        });
//
//        //忘记密码
//        binding.btnForgot.setOnClickListener(view -> {
//            Intent intent = new Intent(binding.btnForgot.getContext(), ForgotActivity.class);
//            startActivity(intent);
//        });;

        binding.server.setOnClickListener(view -> {
            Intent intent = new Intent(this, WebViewActivity.class);

            if (PrefsUtil.getCachedId(this) != null) {
                cachedId = PrefsUtil.getCachedId(this);
            } else {
                cachedId = PrefsUtil.generateAndSaveId(this);
            }

            intent.putExtra("url", "https://service.upstart.fit/h5/#/pages/chat/chat-box?email=" + "up" + cachedId + "&code=Aa11111&chatIdx=0&time=" + new Date().getTime());
            startActivity(intent);
        });
        binding.phoneInput.setVisibility(View.VISIBLE);
        binding.codeBox.setVisibility(View.VISIBLE);
        binding.emailInput.setVisibility(View.GONE);
        binding.emailPassword.setVisibility(View.GONE);

        binding.switchText.setOnClickListener(v -> {
            if (type) {
                type = false;
                binding.switchText.setText(getString(R.string.phone_code_login));
                binding.emailInput.setVisibility(View.VISIBLE);
                binding.emailPassword.setVisibility(View.VISIBLE);
                binding.phoneInput.setVisibility(View.GONE);
                binding.codeBox.setVisibility(View.GONE);
            } else {
                type = true;
                binding.switchText.setText(getString(R.string.email_password_login));
                binding.emailInput.setVisibility(View.GONE);
                binding.emailPassword.setVisibility(View.GONE);
                binding.phoneInput.setVisibility(View.VISIBLE);
                binding.codeBox.setVisibility(View.VISIBLE);
            }
        });
        // 用户协议
        binding.ivAgreement.setOnClickListener(v -> {
            // 切换选中状态，图片会自动改变
            binding.ivAgreement.setSelected(!binding.ivAgreement.isSelected());
        });

        binding.loadEyesBox.setOnClickListener(v -> {
            // 切换选中状态，图片会自动改变
            binding.loadEyes.setSelected(!binding.loadEyes.isSelected());
            if (binding.loadEyes.isSelected()) {
                binding.passInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            } else {
                binding.passInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
        });

        binding.toolbar.setOnClickListener(view -> {
            finish();
        });

        // 绑定布局根节点
        binding.login.setOnClickListener(view -> {
            if (ClickUtils.isFastClick(1000)) {
                return;
            }
            goLogin();
        });

        // 发送邮箱验证码
        binding.btnSendCode.setOnClickListener(v -> {
            sendEmailCode();
        });

        loadingDialog = new DialogOrbitLoading(this);
        setupAgreementText();

        binding.moneyText.setText(AppConfig.CURRENCY_SYMBOL + AppConfig.COUNTRY_MONEY);
    }
    /**
     * 发送邮箱验证码
     */
    private void sendEmailCode() {
        String phone = binding.phoneInput.getText().toString().trim();

        if (phone.isEmpty()) {
            MyToast.showCustom(this, getString(R.string.please_enter_phone_number));
            return;
        }

        // 补0
        if (phone.charAt(0) != '0') {
            phone = "0" + phone;
        }

        if (!Validator.isValidPhone(phone)) {
            MyToast.showCustom(this, getString(R.string.invalid_phone_format));
            return;
        }

        phone = AppConfig.COUNTRY_PHONE + phone;

        String channel = AppConfig.CHANNEL;
//        String channel = BuildConfig.CHANNEL;
        Integer appid = AppConfig.APP_ID;

        System.out.println("===channel" + phone + "||" + channel + "||" + appid);
        loadingDialog.show();
        apiService.sendEmail("","",phone,channel,appid).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                System.out.println("==out" + new Gson().toJson(response.body()));
                if (Common.isValidReq(response)) {
                    loadingDialog.dismiss();
                    startCountDown();
                    MyToast.showCustom(LoginActivity.this, getString(R.string.msg_code_sent));
                } else {
                    loadingDialog.dismiss();
                    String errorMsg = response.body() != null ?
                            response.body().getMsg() : getString(R.string.msg_send_failed);
                    MyToast.showCustom(LoginActivity.this, errorMsg);
                }
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                loadingDialog.dismiss();
                MyToast.showCustom(LoginActivity.this, getString(R.string.error_network_retry));
            }
        });
    }
    /**
     * 开始60秒倒计时
     */
    private void startCountDown() {
        binding.btnSendCode.setEnabled(false);
        countDownTimer = new CountDownTimer(COUNT_DOWN_TOTAL, COUNT_DOWN_INTERVAL) {
            @Override
            public void onTick(long millisUntilFinished) {
                int seconds = (int) (millisUntilFinished / 1000);
                binding.btnSendCode.setText(String.format(getString(R.string.countdown_retry_format), seconds));
            }

            @Override
            public void onFinish() {
                resetCountDownButton();
            }
        }.start();
    }

    /**
     * 重置倒计时按钮
     */
    private void resetCountDownButton() {
        binding.btnSendCode.setEnabled(true);
        binding.btnSendCode.setText(getString(R.string.send_code));
    }
    private void setupAgreementText() {
        String text = getString(R.string.agreement_prefix) + getString(R.string.agreement_user) + " " +getString(R.string.agreement_and) + " " + getString(R.string.agreement_privacy);
        SpannableString spannableString = new SpannableString(text);

        // 设置所有文字为灰色
        spannableString.setSpan(new ForegroundColorSpan(Color.parseColor("#666666")),
                0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // 设置《用户协议》为绿色
        int userStart = text.indexOf(getString(R.string.agreement_user));
        int userEnd = userStart + getString(R.string.agreement_user).length();
        spannableString.setSpan(new ForegroundColorSpan(Color.parseColor("#016839")),
                userStart, userEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // 设置《隐私政策》为绿色
        int privacyStart = text.indexOf(getString(R.string.agreement_privacy));
        int privacyEnd = privacyStart + getString(R.string.agreement_privacy).length();
        spannableString.setSpan(new ForegroundColorSpan(Color.parseColor("#016839")),
                privacyStart, privacyEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // 设置点击事件
        ClickableSpan userClickSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                Intent intent = new Intent(LoginActivity.this, WebViewActivity.class);
                intent.putExtra("url", "https://download.upstart.fit/uuser.html");
                startActivity(intent);
            }
            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                ds.setUnderlineText(false);
            }
        };
        spannableString.setSpan(userClickSpan, userStart, userEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        ClickableSpan privacyClickSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                Intent intent = new Intent(LoginActivity.this, WebViewActivity.class);
                intent.putExtra("url", "https://download.upstart.fit/uysxy.html");
                startActivity(intent);
            }
            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                ds.setUnderlineText(false);
            }
        };
        spannableString.setSpan(privacyClickSpan, privacyStart, privacyEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        binding.tvAgreement.setText(spannableString);
        binding.tvAgreement.setMovementMethod(LinkMovementMethod.getInstance());
    }
    //弹窗
    private void showUnfollowDialog() {
        // 直接使用 Dialog，而不是 AlertDialog.Builder
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.activity_dialog_unfollow);
        TextView textView = dialog.findViewById(R.id.text);
        textView.setText(getString(R.string.dialog_agree_user_privacy));

        // 设置窗口属性
        if (dialog.getWindow() != null) {
            // 关键：设置背景透明
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            // 设置宽度
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.width = Common.dp2px(this,260);  // 固定宽度 300dp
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
            goLogin();
            dialog.dismiss();
        });

        dialog.show();
    }
    private String getAdIdSync() {
        try {
            // 需要在子线程调用，不能在主线程
            AdvertisingIdClient.Info adInfo = AdvertisingIdClient.getAdvertisingIdInfo(LoginActivity.this);
            return adInfo.getId();
        } catch (Exception e) {
            e.printStackTrace();
            if (e instanceof GooglePlayServicesNotAvailableException) {
                System.out.println("adid错误: Google Play 服务不可用");
                debugText = "adid错误: Google Play 服务不可用";
            } else if (e instanceof GooglePlayServicesRepairableException) {
                System.out.println("adid错误: Google Play 服务需要更新");
                debugText = "adid错误: Google Play 服务需要更新";
            } else if (e instanceof IllegalStateException) {
                System.out.println("adid错误: 必须在子线程调用");
                debugText = "adid错误: 必须在子线程调用";
            } else {
                debugText = e.getClass().getSimpleName() + "===" + e.getMessage();
            }
            return null;
        }
    }
    private boolean isGooglePlayServicesAvailable() {
        try {
            GoogleApiAvailability apiAvailability = GoogleApiAvailability.getInstance();
            int resultCode = apiAvailability.isGooglePlayServicesAvailable(this);
            return resultCode == ConnectionResult.SUCCESS;
        } catch (Exception e) {
            return false;
        }
    }
    void installLog(String s, Integer i, String name, String deviceSdk, String phone) {
        String phoneModel = SkyTechDeviceLockManager.getDeviceModelPublic();
        apiService.insertEvent(PAppEvent.builder().email(phone).deviceSdk(deviceSdk).content(s).device(phoneModel).eventCode(i).eventName(name).build()).enqueue(new Callback<ResultData<getDeviceInfoQo>>() {
            @Override
            public void onResponse(Call<ResultData<getDeviceInfoQo>> call, Response<ResultData<getDeviceInfoQo>> response) {
                System.out.println("response------" + response);
            }

            @Override
            public void onFailure(Call<ResultData<getDeviceInfoQo>> call, Throwable t) {

            }
        });
    }
    //登录
    private void goLogin() {
        if (type) {
            new Thread(() -> {
                String phone = binding.phoneInput.getText().toString().trim();
                String code = binding.codeInput.getText().toString().trim();

                if (phone.isEmpty()|| code.isEmpty()) {
                    return;
                }

                // 补0
                if (phone.charAt(0) != '0') {
                    phone = "0" + phone;
                }

                // 验证手机号
                if (!Validator.isValidPhone(phone)) {
                    MyToast.showCustom(this, getString(R.string.invalid_phone_format));
                    return;
                }
//            DeviceAppUtils deviceUtils = new DeviceAppUtils(this);
//            String phoneModel = deviceUtils.getPhoneModel();
                String phoneModel = SkyTechDeviceLockManager.getDeviceModelPublic();
                OpeninStallQo qo = PrefsUtil.getOpenInstallInfo(LoginActivity.this);
                String adId = "";
                String getSessionId = "";
                if (qo != null) {
                    adId = qo.getFbclid();
                    getSessionId = qo.getSessionId();
                }

                TelephonyManager tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
                String networkCountry = "";
                if (tm.getNetworkCountryIso() != null) {
                    networkCountry = tm.getNetworkCountryIso();
                }
                // android id
                String adIds = null;
                if (isGooglePlayServicesAvailable()) {
                    adIds = getAdIdSync();
                } else {
                    System.out.println("Google Play 服务不可用");
                    debugText = "Google Play 服务不可用";
                }
                String appsflyerId = PrefsUtil.getAppsFlyerId(this);
                System.out.println("adid===" +  adIds);
                phoneLoginQo data = phoneLoginQo.builder().phone(phone).appsflyerId(appsflyerId).code(code).appId(AppConfig.APP_ID).phoneModel(phoneModel).channel(AppConfig.CHANNEL).adId(adIds).sessionId(getSessionId).country(networkCountry).build();
                apiService.phoneLogin(data).enqueue(new Callback<ResultData<LoginToken>>() {
                    @Override
                    public void onResponse(Call<ResultData<LoginToken>> call, Response<ResultData<LoginToken>> response) {
                        if(Common.isValidReq(response)){
                            LoginToken loginToken = response.body().getData();
                            PrefsUtil.saveLoginInfo(LoginActivity.this,loginToken.getToken());
                            MyToast.showCustom(LoginActivity.this, getString(R.string.msg_login_success));

                            String phones = binding.phoneInput.getText().toString().trim();
                            installLog(debugText,613,"ADID","", phones);

                            Intent intent = new Intent(LoginActivity.this, TabBar.class);
                            intent.putExtra("selected_tab", R.id.tab_home);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();

                            runOnUiThread(BaseActivity::getATicker);
                            runOnUiThread(BaseActivity::startTimer);
                        } else {
                            MyToast.showCustom(getBaseContext(), response.body().getMsg());
                        }
                    }
                    @Override
                    public void onFailure(Call<ResultData<LoginToken>> call, Throwable t) {
                        MyToast.showCustom(getBaseContext(), getString(R.string.error_network_timeout));
                    }
                });
            }).start();
        } else {
            String account = binding.emailInput.getText().toString().trim();
            String password = binding.passInput.getText().toString().trim();

            if (binding.ivAgreement.isSelected()) {
                showUnfollowDialog();
                return;
            }
            if (!Validator.isValidEmail(account) && !Validator.isValidPhone(account)) {
                MyToast.showCustom(this, getString(R.string.incorrect_account));
            } else if (!Validator.isValidPassword(password)) {
                MyToast.showCustom(this, getString(R.string.error_password_invalid));
            } else {
//                String model = DeviceInfoHelper.getModel();
                String model = SkyTechDeviceLockManager.getDeviceModelPublic();
                LoginQo data = LoginQo.builder().email(account).password(password).appId(AppConfig.APP_ID).phoneModel(model).build();
                apiService.login(data).enqueue(new Callback<ResultData<LoginToken>>() {
                    @Override
                    public void onResponse(Call<ResultData<LoginToken>> call, Response<ResultData<LoginToken>> response) {
                        if(Common.isValidReq(response)){
                            LoginToken loginToken = response.body().getData();
                            PrefsUtil.saveLoginInfo(LoginActivity.this,loginToken.getToken());
                            MyToast.showCustom(LoginActivity.this, getString(R.string.msg_login_success));
                            Intent intent = new Intent(LoginActivity.this, TabBar.class);
                            intent.putExtra("selected_tab", R.id.tab_home);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            MyToast.showCustom(getBaseContext(), response.body().getMsg());
                        }
                    }
                    @Override
                    public void onFailure(Call<ResultData<LoginToken>> call, Throwable t) {
                        MyToast.showCustom(getBaseContext(), getString(R.string.error_network_timeout));
                    }
                });
            }
        }
    }
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (v != null && (v instanceof EditText)) {
                int[] location = new int[2];
                v.getLocationOnScreen(location);
                int x = location[0], y = location[1];
                // 判断点击位置是否在 EditText 外部
                if (!(ev.getRawX() > x && ev.getRawX() < x + v.getWidth()
                        && ev.getRawY() > y && ev.getRawY() < y + v.getHeight())) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    v.clearFocus();
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }
}