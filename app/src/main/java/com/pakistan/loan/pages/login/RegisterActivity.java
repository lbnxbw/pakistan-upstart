package com.pakistan.loan.pages.login;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.facebook.appevents.AppEventsLogger;
import com.pakistan.loan.BuildConfig;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityRegisterBinding;
import com.pakistan.loan.model.CaptchaData;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.RegisterQo;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.home.WebViewActivity;
import com.pakistan.loan.pages.tabbar.TabBar;
import com.pakistan.loan.utils.Base64RequestHandler;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.DeviceAppUtils;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.utils.Validator;
import com.skytech.devicelock.wrapper.SkyTechDeviceLockManager;
import com.squareup.picasso.Picasso;

import android.Manifest;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private CountDownTimer countDownTimer;
    private String captchaCode;      // 图形验证码输入值
    private String captchaUuid;      // 图形验证码UUID
    DialogOrbitLoading loadingDialog;
    private Picasso picasso;

    private static final long COUNT_DOWN_TOTAL = 60000; // 60秒
    private static final long COUNT_DOWN_INTERVAL = 1000; // 1秒间隔
    private static final int CAPTCHA_IMAGE_WIDTH = 99;
    private static final int CAPTCHA_IMAGE_HEIGHT = 33;
    private String cachedId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
        binding.server.setOnClickListener(view -> {
            Intent intent = new Intent(this, WebViewActivity.class);

            if (PrefsUtil.getCachedId(this) != null) {
                cachedId = PrefsUtil.getCachedId(this);
            } else {
                cachedId = PrefsUtil.generateAndSaveId(this);
            }

            intent.putExtra("url", "https://service.upstart.fit/h5/#/pages/chat/chat-box?email=" + "up" +  cachedId + "&code=Aa11111&chatIdx=0&time=" + new Date().getTime());
            startActivity(intent);
        });
        binding.toolbar.setOnClickListener(view -> {
            finish();
        });
        initComponents();
        initListeners();
        fetchCaptchaImage();
        setupAgreementText();
    }
    private void setupAgreementText() {
        String text = getString(R.string.agreement_prefix) + getString(R.string.agreement_user) + " " + getString(R.string.agreement_and) + " " + getString(R.string.agreement_privacy);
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
                Intent intent = new Intent(RegisterActivity.this, WebViewActivity.class);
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
                Intent intent = new Intent(RegisterActivity.this, WebViewActivity.class);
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

    public static String generateRandomString(int length) {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder result = new StringBuilder(length);
        Random random = new Random();

        for (int i = 0; i < length; i++) {
            int index = random.nextInt(characters.length());
            result.append(characters.charAt(index));
        }

        return result.toString();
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

    /**
     * 初始化组件
     */
    private void initComponents() {
        loadingDialog = new DialogOrbitLoading(this);
        picasso = new Picasso.Builder(this)
                .addRequestHandler(new Base64RequestHandler())
                .build();
    }

    /**
     * 初始化点击监听器
     */
    private void initListeners() {
        // 用户协议勾选框
        binding.ivAgreement.setOnClickListener(v ->
                binding.ivAgreement.setSelected(!binding.ivAgreement.isSelected())
        );
        // 发送邮箱验证码
        binding.btnSendCode.setOnClickListener(v -> {
            captchaCode = binding.numcodeInput.getText().toString().trim();
            if (captchaCode.isEmpty()) {
                MyToast.showCustom(this, getString(R.string.hint_enter_captcha));
            } else if (!ClickUtils.isFastClick(1000)) {
                sendEmailCode();
            }
        });

        // 刷新图形验证码
        binding.btnSendNumcode.setOnClickListener(v -> {
            if (!ClickUtils.isFastClick(1000)) {
                fetchCaptchaImage();
            }
        });

        // 注册按钮
        binding.register.setOnClickListener(v -> {
            if (!ClickUtils.isFastClick(1000)) {
                performRegistration();
            }
        });
        // 返回登录
        binding.btnRegister.setOnClickListener(view -> {
            finish();
        });
        //密码框输入事件
        binding.passInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // 输入前
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // 输入中
            }

            @Override
            public void afterTextChanged(Editable s) {
                // 输入完成后实时验证
                String password = s.toString().trim();
                if (password != null && !password.isEmpty() && !Validator.isValidPassword(password)) {
                    binding.tvPasswordError.setText(getString(R.string.error_password_rule));
                    binding.tvPasswordError.setVisibility(View.VISIBLE);
                }
                if (password != null && !password.isEmpty() && Validator.isValidPassword(password)) {
                    binding.tvPasswordError.setVisibility(View.GONE);
                }
            }
        });
        //密码框输入事件
        binding.passtrueInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // 输入前
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // 输入中
            }

            @Override
            public void afterTextChanged(Editable s) {
                // 输入完成后实时验证
                String password = s.toString().trim();
                if (password != null && !password.isEmpty() && !password.equals(binding.passInput.getText().toString().trim())) {
                    binding.tvPasswordError1.setText(getString(R.string.error_password_mismatch));
                    binding.tvPasswordError1.setVisibility(View.VISIBLE);
                }
                if (password != null && !password.isEmpty() && password.equals(binding.passInput.getText().toString().trim())) {
                    binding.tvPasswordError1.setVisibility(View.GONE);
                }
            }
        });
        // 密码小眼睛
        binding.loadEyesBox.setOnClickListener(v -> {
            // 切换选中状态，图片会自动改变
            binding.loadEyes.setSelected(!binding.loadEyes.isSelected());
            if (binding.loadEyes.isSelected()) {
                binding.passInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            } else {
                binding.passInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
        });
        // 重复密码小眼睛
        binding.loadEyesBox1.setOnClickListener(v -> {
            // 切换选中状态，图片会自动改变
            binding.loadEyes1.setSelected(!binding.loadEyes1.isSelected());
            if (binding.loadEyes1.isSelected()) {
                binding.passtrueInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            } else {
                binding.passtrueInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
        });
    }

    /**
     * 执行注册操作
     */
    private void performRegistration() {
        String email = binding.textInput.getText().toString().trim();
        String password = binding.passInput.getText().toString().trim();
        String confirmPassword = binding.passtrueInput.getText().toString().trim();
        String code = binding.codeInput.getText().toString().trim();;
        String phone = binding.phoneInput.getText().toString().trim();

        // 表单验证
        if (!Validator.isValidEmail(email)) {
            MyToast.showCustom(this, getString(R.string.error_email_format));
            return;
        }

        if (!Validator.isValidPhone(phone)) {
            MyToast.showCustom(this, getString(R.string.invalid_phone_format));
            return;
        }

        if (!Validator.isValidPassword(password)) {
            MyToast.showCustom(this, getString(R.string.error_password_rule));
            return;
        }

        if (!password.equals(confirmPassword)) {
            MyToast.showCustom(this, getString(R.string.error_password_mismatch));
            return;
        }

        if (code.isEmpty()) {
            MyToast.showCustom(this, getString(R.string.hint_enter_verification_code));
            return;
        }

        // 检查用户协议是否勾选
        if (binding.ivAgreement.isSelected()) {
            showAgreementDialog();
        }
        callRegisterApi(email,password,confirmPassword,code,phone);
    }

    /**
     * 调用注册接口
     */
    private void callRegisterApi(String email, String password,
                                 String confirmPassword, String code,String phone) {
        // 显示加载弹窗
        if (loadingDialog != null && !loadingDialog.isShowing()) {
            loadingDialog.show();
        }

//        DeviceAppUtils deviceUtils = new DeviceAppUtils(this);
//        String phoneModel = deviceUtils.getPhoneModel();
        String phoneModel = SkyTechDeviceLockManager.getDeviceModelPublic();

        Integer appId = AppConfig.APP_ID;
        String channel = "";
//        String channel = AppConfig.CHANNEL;

        System.out.println("phonephonephonephone"  + phone);
        RegisterQo registerData = RegisterQo.builder()
                .phone(phone)
                .email(email)
                .password(password)
                .passwordConfirm(confirmPassword)
                .phoneModel(phoneModel)
                .appId(appId)
                .code(code)
                .channel(channel)
                .build();
        apiService.register(registerData).enqueue(new Callback<ResultData<LoginToken>>() {
            @Override
            public void onResponse(Call<ResultData<LoginToken>> call, Response<ResultData<LoginToken>> response) {
                if (loadingDialog != null && loadingDialog.isShowing()) {
                    loadingDialog.dismiss();
                }
                if (Common.isValidReq(response) && response.body() != null) {
                    LoginToken loginToken = response.body().getData();
                    PrefsUtil.saveLoginInfo(RegisterActivity.this, loginToken.getToken());
                    handleRegisterSuccess();
                } else {
                    String errorMsg = response.body() != null ?
                            response.body().getMsg() : getString(R.string.msg_register_failed);
                    MyToast.showCustom(RegisterActivity.this, errorMsg);
                }
            }

            @Override
            public void onFailure(Call<ResultData<LoginToken>> call, Throwable t) {
                if (loadingDialog != null && loadingDialog.isShowing()) {
                    loadingDialog.dismiss();
                }
                MyToast.showCustom(RegisterActivity.this, getString(R.string.error_network_check));
            }
        });
    }

    /**
     * 处理注册成功
     */
    private void handleRegisterSuccess() {
        MyToast.showCustom(this, getString(R.string.msg_register_success));
        Intent intent = new Intent(this, TabBar.class);
        intent.putExtra("selected_tab", R.id.tab_home);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * 显示用户协议对话框
     */
    private void showAgreementDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.activity_dialog_unfollow);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.width = dpToPx(260);
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            dialog.getWindow().setAttributes(params);

            TextView text = dialog.findViewById(R.id.text);
            text.setText(getString(R.string.dialog_agree_terms));
        }

        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
        Button btnConfirm = dialog.findViewById(R.id.btn_confirm);

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            binding.ivAgreement.setSelected(false);
            dialog.dismiss();
            performRegistration(); // 重新执行注册（现在已勾选协议）
        });

        dialog.show();
    }

    /**
     * 开始60秒倒计时
     */
    private void startCountDown() {
        binding.btnSendCode.setEnabled(false);
        binding.btnSendCode.setBackgroundResource(R.drawable.code_but_p);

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
        binding.btnSendCode.setBackgroundResource(R.drawable.code_but);
        binding.btnSendCode.setText(getString(R.string.send_code));
    }

    /**
     * 获取图形验证码
     */
    private void fetchCaptchaImage() {
        apiService.captcha().enqueue(new Callback<ResultData<CaptchaData>>() {
            @Override
            public void onResponse(Call<ResultData<CaptchaData>> call, Response<ResultData<CaptchaData>> response) {
                if (Common.isValidReq(response) && response.body() != null) {
                    CaptchaData data = response.body().getData();
                    captchaUuid = data.getUuid();
                    String base64Image = data.getImg();

                    picasso.load(base64Image)
                            .resize(CAPTCHA_IMAGE_WIDTH, CAPTCHA_IMAGE_HEIGHT)
                            .into(binding.btnSendNumcode);
                } else {
                    String errorMsg = response.body() != null ?
                            response.body().getMsg() : getString(R.string.msg_captcha_fetch_failed);
                    MyToast.showCustom(RegisterActivity.this, errorMsg);
                }
            }

            @Override
            public void onFailure(Call<ResultData<CaptchaData>> call, Throwable t) {
                MyToast.showCustom(RegisterActivity.this, getString(R.string.error_network_check));
            }
        });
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

        if (!Validator.isValidPhone(phone)) {
            MyToast.showCustom(this, getString(R.string.invalid_phone_format));
            return;
        }
        loadingDialog.show();
        System.out.println("===验证码数据" + captchaUuid + captchaCode + phone);
        String channel = AppConfig.CHANNEL;
        Integer appid = AppConfig.APP_ID;
        apiService.sendEmail(captchaUuid, captchaCode, phone, channel, appid).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                loadingDialog.dismiss();
                if (Common.isValidReq(response)) {
                    startCountDown();
                    MyToast.showCustom(RegisterActivity.this, getString(R.string.msg_code_sent));
                } else {
                    String errorMsg = response.body() != null ?
                            response.body().getMsg() : getString(R.string.msg_send_failed);
                    MyToast.showCustom(RegisterActivity.this, errorMsg);
                    // 验证码错误时刷新图形验证码
                    if (isCaptchaError(errorMsg)) {
                        fetchCaptchaImage();
                    }
                }
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                loadingDialog.dismiss();
                MyToast.showCustom(RegisterActivity.this, getString(R.string.error_network_retry));
            }
        });
    }

    /**
     * 判断是否为验证码错误
     */
    private boolean isCaptchaError(String errorMsg) {
        return getString(R.string.error_captcha_wrong).equals(errorMsg) ||
                "captcha error".equalsIgnoreCase(errorMsg) ||
                (errorMsg != null && errorMsg.contains("captcha"));
    }

    /**
     * dp 转 px
     */
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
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