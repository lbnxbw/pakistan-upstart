package com.pakistan.loan.utils;

import android.content.Context;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.model.CaptchaData;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.Validator;
import com.squareup.picasso.Picasso;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import java.util.Objects;

public class DialogPhoneHelper {

    private Context context;
    private View view;

    // 控件
    private EditText etCaptchaCode;
    private EditText etEmailCode;
    private EditText textInput;
    private ImageView ivCaptchaImage;
    private TextView btnSendCode;
    private Button btnNext;

    // 数据
//    private String captchaUuid;
//    private String captchaCode;
    private CountDownTimer countDownTimer;
//    private Picasso picasso;

    private static final long COUNT_DOWN_TOTAL = 60000;
    private static final long COUNT_DOWN_INTERVAL = 1000;
    DialogOrbitLoading loadingDialog;
    private OnNextListener onNextListener;

    public interface OnNextListener {
        void onNext(String code,String iphone);
    }

    public DialogPhoneHelper(Context context, View view) {
        this.context = context;
        this.view = view;
        initViews();
//        initPicasso();
//        fetchCaptchaImage();
//        setupListeners();
                // 发送邮箱验证码
        btnSendCode.setOnClickListener(v -> {
            String phone = textInput.getText().toString().trim();
            sendEmailCode(phone);
        });
        // 下一步按钮
        btnNext.setOnClickListener(v -> {
            String phone = textInput.getText().toString().trim();
            String code = etEmailCode.getText().toString().trim();

            if (onNextListener != null) {
                onNextListener.onNext(code, phone);
            }
        });
    }

    private void initViews() {
        textInput = view.findViewById(R.id.text_input);
//        etCaptchaCode = view.findViewById(R.id.numcode_input);
        etEmailCode = view.findViewById(R.id.code_input);
//        ivCaptchaImage = view.findViewById(R.id.btn_send_numcode);
        btnSendCode = view.findViewById(R.id.btn_send_code);
        btnNext = view.findViewById(R.id.btn_nextstep);
    }

//    private void initPicasso() {
//        picasso = new Picasso.Builder(context)
//                .addRequestHandler(new Base64RequestHandler())
//                .build();
//    }

//    private void fetchCaptchaImage() {
//        apiService.captcha().enqueue(new Callback<ResultData<CaptchaData>>() {
//            @Override
//            public void onResponse(Call<ResultData<CaptchaData>> call, Response<ResultData<CaptchaData>> response) {
//                if (Common.isValidReq(response) && response.body() != null) {
//                    CaptchaData data = response.body().getData();
//                    captchaUuid = data.getUuid();
//                    String base64Image = data.getImg();
//                    picasso.load(base64Image)
//                            .resize(99, 33)
//                            .into(ivCaptchaImage);
//                } else {
//                    String errorMsg = response.body() != null ? response.body().getMsg() : context.getString(R.string.msg_captcha_fetch_failed);
//                    MyToast.showCustom(context, errorMsg);
//                }
//            }
//
//            @Override
//            public void onFailure(Call<ResultData<CaptchaData>> call, Throwable t) {
//                MyToast.showCustom(context, context.getString(R.string.error_network_check));
//            }
//        });
//    }

//    private void setupListeners() {
//        // 刷新图形验证码
//        ivCaptchaImage.setOnClickListener(v -> fetchCaptchaImage());
//
//        // 发送邮箱验证码
//        btnSendCode.setOnClickListener(v -> {
//            captchaCode = etCaptchaCode.getText().toString().trim();
//
//            if (captchaCode.isEmpty()) {
//                MyToast.showCustom(context, context.getString(R.string.hint_enter_captcha));
//            } else {
//                String phone = textInput.getText().toString().trim();
//                sendEmailCode(phone);
//            }
//        });
//
//        // 下一步按钮
//        btnNext.setOnClickListener(v -> {
//            String code = etEmailCode.getText().toString().trim();
//            String phone = textInput.getText().toString().trim();
//
//            if (onNextListener != null) {
//                onNextListener.onNext(code, phone);
//            }
//        });
//    }

    private void sendEmailCode(String phone) {
        if (phone.isEmpty()) {
            MyToast.showCustom(context, context.getString(R.string.please_enter_phone_number));
            return;
        }

        // 补0
        if (phone.charAt(0) != '0') {
            phone = "0" + phone;
        }

        if (!Validator.isValidPhone(phone)) {
            MyToast.showCustom(context, context.getString(R.string.invalid_phone_format));
            return;
        }

        phone = AppConfig.COUNTRY_PHONE + phone;

        loadingDialog = new DialogOrbitLoading(context);
        btnSendCode.setEnabled(false);
//        btnSendCode.setBackgroundResource(R.drawable.code_but_p);
        loadingDialog.show();
//        captchaUuid + "||" + captchaCode +
        System.out.println("===验证码数据" +  "||" + phone);

        String channel = AppConfig.CHANNEL;
        Integer appid = AppConfig.APP_ID;

        apiService.sendEmail("", "", phone, channel, appid).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    startCountDown();
                    loadingDialog.dismiss();
                    MyToast.showCustom(context, context.getString(R.string.msg_code_sent));
                } else {
                    btnSendCode.setEnabled(true);
//                    btnSendCode.setBackgroundResource(R.drawable.code_but);
                    String errorMsg = response.body() != null ? response.body().getMsg() : context.getString(R.string.msg_send_failed);
                    MyToast.showCustom(context, errorMsg);
                    loadingDialog.dismiss();
//                    if (context.getString(R.string.error_captcha_wrong).equals(errorMsg) || "captcha error".equalsIgnoreCase(errorMsg)) {
//                        fetchCaptchaImage();
//                    }
                }
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                btnSendCode.setEnabled(true);
//                btnSendCode.setBackgroundResource(R.drawable.code_but);
                loadingDialog.dismiss();
                MyToast.showCustom(context, context.getString(R.string.network_timeout_retry));
            }
        });
    }
    private void startCountDown() {
        countDownTimer = new CountDownTimer(COUNT_DOWN_TOTAL, COUNT_DOWN_INTERVAL) {
            @Override
            public void onTick(long millisUntilFinished) {
                int seconds = (int) (millisUntilFinished / 1000);
//                btnSendCode.setText(String.format("%02d秒后重试", seconds));
                btnSendCode.setText(String.format(context.getString(R.string.countdown_retry_format), seconds));
            }

            @Override
            public void onFinish() {
                resetCountDownButton();
            }
        }.start();
    }

    private void resetCountDownButton() {
        btnSendCode.setEnabled(true);
//        btnSendCode.setBackgroundResource(R.drawable.code_but);
        btnSendCode.setText(context.getString(R.string.send_code));
    }

    public void setOnNextListener(OnNextListener listener) {
        this.onNextListener = listener;
    }

    public void destroy() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    public String getEmailCode() {
        return etEmailCode.getText().toString().trim();
    }
}