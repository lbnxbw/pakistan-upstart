package com.pakistan.loan.pages.login;

import static androidx.core.content.ContentProviderCompat.requireContext;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityForgotBinding;
import com.pakistan.loan.databinding.ActivityLoginBinding;
import com.pakistan.loan.databinding.ActivityRegisterBinding;
import com.pakistan.loan.model.CaptchaData;
import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.RegisterQo;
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

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotActivity extends AppCompatActivity {

    private ActivityForgotBinding binding; // 你的 binding 类名
    private CountDownTimer countDownTimer;
    private String captcha;
    private  String uuid;
    private LoadingDialog loadingDialog;

    Picasso picasso;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityForgotBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        //注册loading
        loadingDialog = new LoadingDialog(this, "");

        picasso = new Picasso.Builder(this)
                .addRequestHandler(new Base64RequestHandler())
                .build();        //获取数字验证码
        //获取数字验证码
        getcaptcha();

        //发送验证码
        binding.btnSendCode.setOnClickListener(v -> {
            captcha = binding.numcodeInput.getText().toString().trim();
            // 开始60秒倒计时
            if (captcha.isEmpty()) {
                MyToast.showCustom(this, "请输入验证码");
            } else {
                if (!ClickUtils.isFastClick(1000)) {
                    getSendEmail();
                }
            }

        });

        // 发送验证码
        binding.btnSendNumcode.setOnClickListener(view -> {
            if (!ClickUtils.isFastClick(1000)) {
                getcaptcha();
            }
        });
        // 下一步
        binding.btnNextstep.setOnClickListener(view -> {
            if (!ClickUtils.isFastClick(1000)) {
                goRegister();
            }
        });
    }
    //下一步
    private void goRegister() {
        String account = binding.textInput.getText().toString().trim();
        String code = binding.codeInput.getText().toString().trim();
        if (!Validator.isValidEmail(account)) {
            MyToast.showCustom(this, "邮箱格式错误");
        } else if (code.isEmpty()) {
            MyToast.showCustom(this, "请输入验证码");
        } else {
            Intent intent = new Intent(binding.btnNextstep.getContext(), ResetActivity.class);
            intent.putExtra("email", account);
            intent.putExtra("code", code);
            startActivity(intent);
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
                    System.out.println("55555555555555555555555555555");
                    uuid = response.body().getData().getUuid();
                    String img = response.body().getData().getImg();
//                    Glide.with(RegisterActivity.this)
//                            .load(img)  // Glide 直接支持 base64
//                            .skipMemoryCache(true)  // 跳过内存缓存（因为每次验证码都不同）
//                            .diskCacheStrategy(DiskCacheStrategy.NONE)  // 不缓存到磁盘
//                            .override(99, 33)  // 直接指定目标大小，减少解码时间
//                            .into(binding.btnSendNumcode);
                    picasso.load(img)
                            .resize(99, 33)
                            .into(binding.btnSendNumcode);

                } else {
                    MyToast.showCustom(ForgotActivity.this, response.body().getMsg());
                }
            }

            @Override
            public void onFailure(Call<ResultData<CaptchaData>> call, Throwable t) {
                MyToast.showCustom(ForgotActivity.this, "网路超时");
            }
        });
    }
    // 获取邮箱验证码
    protected void getSendEmail() {
        String account = binding.textInput.getText().toString().trim();
        System.out.println("uuidssss" + uuid + captcha + account);
        apiService.sendEmail(uuid,captcha,account).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    startCountDown();
                } else {
                    MyToast.showCustom(ForgotActivity.this, response.body().getMsg());
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                MyToast.showCustom(ForgotActivity.this, "网路超市");
            }
        });
    }

}