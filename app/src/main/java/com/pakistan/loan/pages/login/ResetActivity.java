package com.pakistan.loan.pages.login;

import static androidx.core.content.ContentProviderCompat.requireContext;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityResetBinding;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.RegisterQo;
import com.pakistan.loan.model.retrievePasswordQo;
import com.pakistan.loan.pages.tabbar.TabBar;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.Validator;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetActivity extends AppCompatActivity {

    private ActivityResetBinding binding; // 你的 binding 类名

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityResetBinding.inflate(getLayoutInflater());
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
        binding.toolbar.setOnClickListener(view -> {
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
    private void goRegister() {
        Intent intent = getIntent();
        String email = intent.getStringExtra("email");
        String code = intent.getStringExtra("code");
        String password = binding.passInput.getText().toString().trim();
        String truepassword = binding.passtrueInput.getText().toString().trim();

        if (!Validator.isValidEmail(email)) {
            MyToast.showCustom(this, getString(R.string.error_email_format));
        } else if (!Validator.isValidPassword(password)) {
            MyToast.showCustom(this, getString(R.string.error_password_rule));
        } else if (!password.equals(truepassword)) {
            MyToast.showCustom(this, getString(R.string.error_password_mismatch));
        }  else if (code.isEmpty()) {
            MyToast.showCustom(this, getString(R.string.hint_enter_code));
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
                        MyToast.showCustom(ResetActivity.this,getString(R.string.msg_reset_success));

                        Intent intent = new Intent(ResetActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    } else {
                        MyToast.showCustom(ResetActivity.this, response.body().getMsg());
                    }
                }

                @Override
                public void onFailure(Call<ResultData<LoginToken>> call, Throwable t) {
                    MyToast.showCustom(ResetActivity.this,  getString(R.string.error_network_timeout));
                }
            });
        }
    }
}