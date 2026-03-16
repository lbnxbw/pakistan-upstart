package com.pakistan.loan.pages.home;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityHomeInformationBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.RegisterQo;
import com.pakistan.loan.model.saveIDCardInfoQo;
import com.pakistan.loan.pages.login.RegisterActivity;
import com.pakistan.loan.pages.my.MyInfo;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.DeviceAppUtils;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.utils.Validator;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Information extends AppCompatActivity {

    private ActivityHomeInformationBinding binding;
    private String frontUrl;
    private String backUrl;
    private String handheldUrl;
    private GetUserInfoData myInfo = null;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHomeInformationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
        binding.toolbar.setOnClickListener(v -> {
            finish();
        });
        Intent intent = getIntent();

        // 接收基本类型
        frontUrl = intent.getStringExtra("front_image_url");
        backUrl = intent.getStringExtra("back_image_url");
        handheldUrl = intent.getStringExtra("handheld_image_url");

        binding.GoLoan.setOnClickListener(v -> {
            callRegisterApi();
        });
    }

    private void callRegisterApi() {
        String nameInput = binding.nameInput.getText().toString().trim();
        String cnicInput = binding.cnicInput.getText().toString().trim();
        String passInput = binding.passInput.getText().toString().trim();
        String passtrueInput = binding.passtrueInput.getText().toString().trim();
        if (nameInput.isEmpty()) {
            MyToast.showCustom(this, "请输入名称");
            return;
        }
        if (cnicInput.isEmpty()) {
            MyToast.showCustom(this, "请输入CNIC");
            return;
        }
        if (cnicInput.length() != 13) {
            MyToast.showCustom(this, "CNIC格式错误");
            return;
        }
        if (passInput.isEmpty()) {
            MyToast.showCustom(this, "请输入钱包账户");
            return;
        }
        if (passInput.charAt(0) != '0') {
            passInput = "0" + passInput;
        }
        if (!Validator.isValidPhone(passInput)) {
            MyToast.showCustom(this, "钱包账户格式错误");
            return;
        }
        if (!passInput.equals(passtrueInput)) {
            MyToast.showCustom(this, "两次钱包账户不一致");
            return;
        }

        saveIDCardInfoQo CardInfo = saveIDCardInfoQo.builder()
                .realName(nameInput)
                .idCardFront(frontUrl)
                .idCardReverse(backUrl)
                .idCardHandheld(handheldUrl)
                .cnic(cnicInput)
                .walletAccount(passInput)
                .build();

        apiService.saveIDCardInfo(CardInfo).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response) && response.body() != null) {
                    Intent intents = new Intent(Information.this, NumberLoans.class);
                    MyToast.showCustom(Information.this, "提交成功");
                        // 修改字段值
//                    闪退
//                    myInfo.setRealName(nameInput);
//                    myInfo.setIdCardFront(frontUrl);
//                    myInfo.setIdCardReverse(backUrl);
//                    myInfo.setIdCardHandheld(handheldUrl);
//                    myInfo.setCnic(cnicInput);
//                    myInfo.setWalletAccount(passtrueInput);
//                    // 修改完成后，重新保存回 SharedPreferences
//                    PrefsUtil.saveUserInfo(Information.this, myInfo);
//                    startActivity(intents);

                } else {
                    String errorMsg = response.body() != null ? response.body().getMsg() : "注册失败";
                    MyToast.showCustom(Information.this, errorMsg);
                }
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                MyToast.showCustom(Information.this, "网络超时，请检查网络连接");
            }
        });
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
}