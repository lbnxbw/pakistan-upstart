package com.pakistan.loan.pages.login;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ApiService;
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
import com.pakistan.loan.utils.LoadingDialog;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.utils.Validator;
import com.squareup.picasso.Picasso;

import java.util.Random;
import java.util.UUID;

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
            intent.putExtra("url", "https://service.upstart.fit/h5/#/pages/chat/chat-box?email=" + cachedId + "&code=Aa11111&chatIdx=0");
            startActivity(intent);
        });
        binding.toolbar.setOnClickListener(view -> {
            finish();
        });
        initComponents();
        initListeners();
        fetchCaptchaImage();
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
//        loadingDialog = new LoadingDialog(this, "");
        picasso = new Picasso.Builder(this)
                .addRequestHandler(new Base64RequestHandler())
                .build();
//        loadingDialog.show();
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
                MyToast.showCustom(this, "请输入图形验证码");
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
                    binding.tvPasswordError.setText("密码必须包含大小写字母和数字，长度6-20位");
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
                    binding.tvPasswordError1.setText("两次密码不一致!");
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
        String code = binding.codeInput.getText().toString().trim();

        // 表单验证
        if (!Validator.isValidEmail(email)) {
            MyToast.showCustom(this, "邮箱格式错误");
            return;
        }

        if (!Validator.isValidPassword(password)) {
            MyToast.showCustom(this, "密码必须包含大小写字母和数字，长度6-20位");
            return;
        }

        if (!password.equals(confirmPassword)) {
            MyToast.showCustom(this, "两次密码不一致");
            return;
        }

        if (code.isEmpty()) {
            MyToast.showCustom(this, "请输入验证码");
            return;
        }
        // 检查用户协议是否勾选
        if (binding.ivAgreement.isSelected()) {
            showAgreementDialog();
            return;
        }

        // 执行注册API调用
        callRegisterApi(email, password, confirmPassword, code);
    }

    /**
     * 调用注册接口
     */
    private void callRegisterApi(String email, String password,
                                 String confirmPassword, String code) {
        DeviceAppUtils deviceUtils = new DeviceAppUtils(this);
        String phoneModel = deviceUtils.getPhoneModel();
        Integer appId = AppConfig.APP_ID;

        RegisterQo registerData = RegisterQo.builder()
                .email(email)
                .password(password)
                .passwordConfirm(confirmPassword)
                .phoneModel(phoneModel)
                .appId(appId)
                .code(code)
                .build();
        apiService.register(registerData).enqueue(new Callback<ResultData<LoginToken>>() {
            @Override
            public void onResponse(Call<ResultData<LoginToken>> call, Response<ResultData<LoginToken>> response) {
                if (Common.isValidReq(response) && response.body() != null) {
                    LoginToken loginToken = response.body().getData();
                    PrefsUtil.saveLoginInfo(RegisterActivity.this,loginToken.getToken());
                    handleRegisterSuccess();
                } else {
                    String errorMsg = response.body() != null ?
                            response.body().getMsg() : "注册失败";
                    MyToast.showCustom(RegisterActivity.this, errorMsg);
                }
            }

            @Override
            public void onFailure(Call<ResultData<LoginToken>> call, Throwable t) {
                MyToast.showCustom(RegisterActivity.this, "网络超时，请检查网络连接");
            }
        });
    }

    /**
     * 处理注册成功
     */
    private void handleRegisterSuccess() {
        MyToast.showCustom(this, "注册成功");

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
            text.setText("请先阅读并同意《用户协议》和《隐私政策》");
        }

        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
        Button btnConfirm = dialog.findViewById(R.id.btn_confirm);

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            binding.ivAgreement.setSelected(true);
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
        binding.btnSendCode.setAlpha(0.3f);

        countDownTimer = new CountDownTimer(COUNT_DOWN_TOTAL, COUNT_DOWN_INTERVAL) {
            @Override
            public void onTick(long millisUntilFinished) {
                int seconds = (int) (millisUntilFinished / 1000);
                binding.btnSendCode.setText(String.format("%02d秒后重试", seconds));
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
        binding.btnSendCode.setAlpha(1.0f);
        binding.btnSendCode.setText("发送验证码");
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
                            response.body().getMsg() : "验证码获取失败";
                    MyToast.showCustom(RegisterActivity.this, errorMsg);
                }
            }

            @Override
            public void onFailure(Call<ResultData<CaptchaData>> call, Throwable t) {
                MyToast.showCustom(RegisterActivity.this, "网络超时，请检查网络连接");
            }
        });
    }

    /**
     * 发送邮箱验证码
     */
    private void sendEmailCode() {
        String email = binding.textInput.getText().toString().trim();

        if (email.isEmpty()) {
            MyToast.showCustom(this, "请输入邮箱");
            return;
        }

        if (!Validator.isValidEmail(email)) {
            MyToast.showCustom(this, "邮箱格式不正确");
            return;
        }
        loadingDialog.show();
        apiService.sendEmail(captchaUuid, captchaCode, email).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                loadingDialog.dismiss();
                if (Common.isValidReq(response)) {
                    startCountDown();
                    MyToast.showCustom(RegisterActivity.this, "验证码已发送");
                } else {
                    String errorMsg = response.body() != null ?
                            response.body().getMsg() : "发送失败";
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
                MyToast.showCustom(RegisterActivity.this, "网络超时，请稍后重试");
            }
        });
    }

    /**
     * 判断是否为验证码错误
     */
    private boolean isCaptchaError(String errorMsg) {
        return "验证码错误".equals(errorMsg) ||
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