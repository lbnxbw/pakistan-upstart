package com.pakistan.loan.pages.login;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pakistan.loan.MainActivity;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityLoginBinding;
import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.utils.Validator;

import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnRegister.setOnClickListener(view -> {
            Intent intent = new Intent(binding.btnRegister.getContext(), RegisterActivity.class);
            startActivity(intent);
        });

        binding.btnForgot.setOnClickListener(view -> {
            Intent intent = new Intent(binding.btnForgot.getContext(), ForgotActivity.class);
            startActivity(intent);
        });
        binding.ivLoginIcon.setOnClickListener(v -> {
            // 切换选中状态，图片会自动改变
            binding.ivLoginIcon.setSelected(!binding.ivLoginIcon.isSelected());
        });
        // 绑定布局根节点
        binding.login.setOnClickListener(view -> {

            String account = binding.textInput.getText().toString().trim();
            String password = binding.passInput.getText().toString().trim();

            if (!binding.ivLoginIcon.isSelected()) {
                Toast.makeText(this, "请点击用户协议", Toast.LENGTH_SHORT).show();
            }

            if (Validator.isValidEmail(account)) {
                Toast.makeText(this, "邮箱格式错误", Toast.LENGTH_SHORT).show();
            } else if (Validator.isValidEmail(password)) {
                Toast.makeText(this, "密码错误", Toast.LENGTH_SHORT).show();
            } else {
                LoginQo data = LoginQo.builder().email("nl17633195905@163.com").password("Aa123456").build();
                apiService.login(data).enqueue(new Callback<ResultData<LoginToken>>() {
                    @Override
                    public void onResponse(Call<ResultData<LoginToken>> call, Response<ResultData<LoginToken>> response) {
                        if(Common.isValidReq(response)){
                            LoginToken loginToken = response.body().getData();
                            PrefsUtil.saveLoginInfo(LoginActivity.this,loginToken.getToken());
                        } else {
                            System.out.println("请求成功2" + response);
                        }
                    }

                    @Override
                    public void onFailure(Call<ResultData<LoginToken>> call, Throwable t) {
                        System.out.println("请求失败");
                    }
                });
            }
        });
    }
}