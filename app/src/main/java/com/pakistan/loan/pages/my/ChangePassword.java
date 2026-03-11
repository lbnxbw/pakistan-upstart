package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityChangePasswordBinding;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.retrievePasswordQo;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.Validator;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChangePassword extends AppCompatActivity {

    private ActivityChangePasswordBinding binding; // 你的 binding 类名

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityChangePasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );

        binding.btnFinish.setOnClickListener(view -> {
            finish();
        });
        binding.btnConfirmed.setOnClickListener(view -> {
            goRegister();
        });
    }

    private void goRegister() {
        Intent intent = getIntent();
        String email = intent.getStringExtra("email");
        String code = intent.getStringExtra("code");
        String password = binding.passInput.getText().toString().trim();
        String truepassword = binding.passtrueInput.getText().toString().trim();

        if (!Validator.isValidEmail(email)) {
            MyToast.showCustom(this, "邮箱格式错误");
        } else if (!Validator.isValidPassword(password)) {
            MyToast.showCustom(this, "密码不符合规范");
        } else if (!password.equals(truepassword)) {
            MyToast.showCustom(this, "两次密码不一致");
        }  else if (code.isEmpty()) {
            MyToast.showCustom(this, "请输入验证码");
        } else {
            retrievePasswordQo data = retrievePasswordQo
                    .builder()
                    .email(email)
                    .password(password)
                    .passwordConfirm(truepassword)
                    .code(code)
                    .build();
            apiService.retrievePassword(data).enqueue(new Callback<ResultData<LoginToken>>() {
                @Override
                public void onResponse(Call<ResultData<LoginToken>> call, Response<ResultData<LoginToken>> response) {
                    if (Common.isValidReq(response)) {
                        MyToast.showCustom(ChangePassword.this,"重置成功");

                        Intent intent = new Intent(ChangePassword.this, MyFragment.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    } else {
                        MyToast.showCustom(ChangePassword.this, response.body().getMsg());
                    }
                }

                @Override
                public void onFailure(Call<ResultData<LoginToken>> call, Throwable t) {
                    MyToast.showCustom(ChangePassword.this, "网路超时");
                }
            });
        }
    }
}