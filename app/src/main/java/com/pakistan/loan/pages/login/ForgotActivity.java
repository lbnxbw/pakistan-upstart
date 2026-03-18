package com.pakistan.loan.pages.login;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityForgotBinding;
import com.pakistan.loan.model.CaptchaData;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.utils.Base64RequestHandler;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.LoadingDialog;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.Validator;
import com.squareup.picasso.Picasso;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static com.pakistan.loan.api.RetrofitClient.apiService;

public class ForgotActivity extends AppCompatActivity {

    private ActivityForgotBinding binding;
    private CountDownTimer countDownTimer;
    private String captchaCode;  // 验证码输入值
    private String captchaUuid;   // 验证码UUID
    private DialogOrbitLoading loadingDialog;
    private Picasso picasso;

    private static final long COUNT_DOWN_TOTAL = 60000; // 60秒
    private static final long COUNT_DOWN_INTERVAL = 1000; // 1秒间隔

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Common.transparentStatusBar(this);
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
        initLoadingDialog();
        initPicasso();
        // 获取图形验证码
        fetchCaptchaImage();
        initListeners();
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
     * 初始化加载对话框
     */
    private void initLoadingDialog() {
//        loadingDialog = new LoadingDialog(this, "");
        loadingDialog = new DialogOrbitLoading(this);
    }

    /**
     * 初始化Picasso（用于加载Base64图片）
     */
    private void initPicasso() {
        picasso = new Picasso.Builder(this)
                .addRequestHandler(new Base64RequestHandler())
                .build();
    }

    /**
     * 初始化点击监听器
     */
    private void initListeners() {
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

        // 下一步按钮
        binding.btnNextstep.setOnClickListener(v -> {
            if (!ClickUtils.isFastClick(1000)) {
                goToResetPassword();
            }
        });
    }

    /**
     * 跳转到重置密码页面
     */
    private void goToResetPassword() {
        String email = binding.textInput.getText().toString().trim();
        String code = binding.codeInput.getText().toString().trim();

        if (!Validator.isValidEmail(email)) {
            MyToast.showCustom(this, "邮箱格式错误");
        } else if (code.isEmpty()) {
            MyToast.showCustom(this, "请输入验证码");
        } else {
            Intent intent = new Intent(this, ResetActivity.class);
            intent.putExtra("email", email);
            intent.putExtra("code", code);
            startActivity(intent);
        }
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

                    // 使用Picasso加载Base64图片
                    picasso.load(base64Image)
                            .resize(99, 33)
                            .into(binding.btnSendNumcode);

                    // 或者使用Glide（注释掉的代码）
                    //                    Glide.with(RegisterActivity.this)
//                            .load(img)  // Glide 直接支持 base64
//                            .skipMemoryCache(true)  // 跳过内存缓存（因为每次验证码都不同）
//                            .diskCacheStrategy(DiskCacheStrategy.NONE)  // 不缓存到磁盘
//                            .override(99, 33)  // 直接指定目标大小，减少解码时间
//                            .into(binding.btnSendNumcode);
                } else {
                    String errorMsg = response.body() != null ? response.body().getMsg() : "验证码获取失败";
                    MyToast.showCustom(ForgotActivity.this, errorMsg);
                }
            }

            @Override
            public void onFailure(Call<ResultData<CaptchaData>> call, Throwable t) {
                MyToast.showCustom(ForgotActivity.this, "网络超时，请检查网络连接");
            }
        });
    }

    /**
     * 使用Glide加载验证码（备选方案）
     */
    private void loadCaptchaWithGlide(String base64Image) {
        Glide.with(this)
                .load(base64Image)
                .skipMemoryCache(true)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .override(99, 33)
                .into(binding.btnSendNumcode);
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
        System.out.println("emailemail" + email);
        apiService.sendEmail(captchaUuid, captchaCode, email).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                loadingDialog.dismiss();
                if (Common.isValidReq(response)) {
                    startCountDown();
                    MyToast.showCustom(ForgotActivity.this, "验证码已发送");
                } else {
                    String errorMsg = response.body() != null ? response.body().getMsg() : "发送失败";
                    MyToast.showCustom(ForgotActivity.this, errorMsg);

                    // 验证码错误时刷新图形验证码
                    if ("验证码错误".equals(errorMsg) || "captcha error".equalsIgnoreCase(errorMsg)) {
                        fetchCaptchaImage();
                    }
                }
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                loadingDialog.dismiss();
                MyToast.showCustom(ForgotActivity.this, "网络超时，请稍后重试");
            }
        });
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