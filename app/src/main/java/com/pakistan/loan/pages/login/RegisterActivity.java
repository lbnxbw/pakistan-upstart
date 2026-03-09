package com.pakistan.loan.pages.login;

import static androidx.core.content.ContentProviderCompat.requireContext;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityLoginBinding;
import com.pakistan.loan.databinding.ActivityRegisterBinding;
import com.pakistan.loan.model.CaptchaData;
import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.RegisterQo;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.DeviceAppUtils;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.utils.Validator;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding; // 你的 binding 类名
    private CountDownTimer countDownTimer;
    private String captcha;
    private  String uuid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        //获取数字验证码
        getcaptcha();

        binding.ivAgreement.setOnClickListener(v -> {
            // 切换选中状态，图片会自动改变
            binding.ivAgreement.setSelected(!binding.ivAgreement.isSelected());
        });
        //发送验证码
        binding.btnSendCode.setOnClickListener(v -> {
            captcha = binding.numcodeInput.getText().toString().trim();
            // 开始60秒倒计时
            if (captcha.isEmpty()) {
                Toast.makeText(this, "邮箱格式错误", Toast.LENGTH_SHORT).show();
            } else {
                getSendEmail();
            }

        });
        // 绑定布局根节点
        binding.register.setOnClickListener(view -> {
            goRegister();
        });
    }
    //弹窗
    private void showUnfollowDialog() {
        // 直接使用 Dialog，而不是 AlertDialog.Builder
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.activity_dialog_unfollow);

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
            goRegister();
            dialog.dismiss();
        });

        dialog.show();
    }
    //注册
    private void goRegister() {
        String account = binding.textInput.getText().toString().trim();
        String bankid = binding.bankInput.getText().toString().trim();
        String password = binding.passInput.getText().toString().trim();
        String truepassword = binding.passtrueInput.getText().toString().trim();
        String code = binding.codeInput.getText().toString().trim();

        DeviceAppUtils utils = new DeviceAppUtils(this);
        String phoneModel = utils.getPhoneModel();
        Integer appId = AppConfig.APP_ID;

        if (binding.ivAgreement.isSelected()) {
            showUnfollowDialog();
            return;
        }
        System.out.println("jdiwdjiwdj" + password);
        if (!Validator.isValidEmail(account)) {
            Toast.makeText(this, "邮箱格式错误", Toast.LENGTH_SHORT).show();
        } else if (!Validator.isValidPassword(password)) {
            Toast.makeText(this, "密码不符合规范", Toast.LENGTH_SHORT).show();
        } else if (!password.equals(truepassword)) {
            Toast.makeText(this, "两次密码不一致", Toast.LENGTH_SHORT).show();
        } else if (code.isEmpty()) {
            Toast.makeText(this, "请输入验证码", Toast.LENGTH_SHORT).show();
        } else if (bankid.isEmpty()) {
            Toast.makeText(this, "请输入银行账户", Toast.LENGTH_SHORT).show();
        } else {
            RegisterQo data = RegisterQo
                    .builder()
                    .email(account)
                    .password(password)
                    .newPassword(truepassword)
                    .phoneModel(phoneModel)
                    .appId(appId)
                    .code(code)
                    .build();
            apiService.register(data).enqueue(new Callback<ResultData<Object>>() {
                @Override
                public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                    if (Common.isValidReq(response)) {
                        startCountDown();
                        System.out.println("nihao566666" + response);
                    } else {
                        System.out.println("请求失败33333: " + response.code() + ", message: " + response.message());
                    }
                }

                @Override
                public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                    System.out.println("请求失败22222: " + t.getMessage());
                }
            });
        }
    }
    // dp 转 px 工具方法
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
    private void startCountDown() {
        // 倒计时中：变灰
        binding.btnSendCode.setEnabled(false);
        binding.btnSendCode.setAlpha(0.3f); // 半透明效果，自然变灰
        boolean show = true;
        countDownTimer = new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int seconds = (int) (millisUntilFinished / 1000);
                binding.btnSendCode.setText(String.format("%02d秒后重试", seconds));
            }

            @Override
            public void onFinish() {
                // 恢复原样
                binding.btnSendCode.setEnabled(true);
                binding.btnSendCode.setAlpha(1.0f);
                binding.btnSendCode.setText("发送验证码");
            }
        }.start();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
    // 获取数字验证码
    protected void getcaptcha() {
        apiService.captcha().enqueue(new Callback<ResultData<CaptchaData>>() {
            @Override
            public void onResponse(Call<ResultData<CaptchaData>> call, Response<ResultData<CaptchaData>> response) {
                if (Common.isValidReq(response)) {
                    uuid = response.body().getData().getUuid();
                    String img = response.body().getData().getImg();
                    Glide.with(RegisterActivity.this)
                            .load(img)  // Glide 直接支持 base64
                            .into(binding.btnSendNumcode);

                } else {
                    System.out.println("请求失败33333: " + response.code() + ", message: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ResultData<CaptchaData>> call, Throwable t) {
                System.out.println("请求失败22222: " + t.getMessage());
            }
        });
    }
    // 获取邮箱验证码
    protected void getSendEmail() {
        String account = binding.textInput.getText().toString().trim();
        apiService.sendEmail(uuid,captcha,account).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    startCountDown();
                    System.out.println("nihao566666" + response);
                } else {
                    System.out.println("请求失败33333: " + response.code() + ", message: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                System.out.println("请求失败22222: " + t.getMessage());
            }
        });
    }
}