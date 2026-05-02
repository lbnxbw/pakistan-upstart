package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityChangePasswordBinding;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.UpdatePasswordQo;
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
        // 设置工具栏返回按钮
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.btnFinish.setOnClickListener(view -> {
            finish();
        });
        binding.btnConfirmed.setOnClickListener(view -> {
            goChangePassword();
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
                    binding.tvPasswordError1.setText(getString(R.string.error_password_rule));
                    binding.tvPasswordError1.setVisibility(View.VISIBLE);
                }
                if (password != null && !password.isEmpty() && Validator.isValidPassword(password)) {
                    binding.tvPasswordError1.setVisibility(View.GONE);
                }

                if (password != null && binding.passtrueInput.getText().toString().trim() != null && !password.isEmpty() && password.equals(binding.passtrueInput.getText().toString().trim())) {
                    binding.tvPasswordError2.setVisibility(View.GONE);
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
                    binding.tvPasswordError2.setText(getString(R.string.error_password_mismatch));
                    binding.tvPasswordError2.setVisibility(View.VISIBLE);
                }
                if (password != null && !password.isEmpty() && password.equals(binding.passInput.getText().toString().trim())) {
                    binding.tvPasswordError2.setVisibility(View.GONE);
                }
            }
        });
        binding.loadEyesBox.setOnClickListener(v -> {
            // 切换选中状态，图片会自动改变
            binding.loadEyes.setSelected(!binding.loadEyes.isSelected());
            if (binding.loadEyes.isSelected()) {
                binding.oldpassInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            } else {
                binding.oldpassInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
        });
        // 密码小眼睛
        binding.loadEyesBox1.setOnClickListener(v -> {
            // 切换选中状态，图片会自动改变
            binding.loadEyes1.setSelected(!binding.loadEyes1.isSelected());
            if (binding.loadEyes1.isSelected()) {
                binding.passInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            } else {
                binding.passInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
        });
        // 重复密码小眼睛
        binding.loadEyesBox2.setOnClickListener(v -> {
            // 切换选中状态，图片会自动改变
            binding.loadEyes2.setSelected(!binding.loadEyes2.isSelected());
            if (binding.loadEyes2.isSelected()) {
                binding.passtrueInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            } else {
                binding.passtrueInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
        });
        setupStatusBar();
    }
    private void setupStatusBar() {
        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);
        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
    }
    private void goChangePassword() {
        String oldppassword = binding.oldpassInput.getText().toString().trim();
        String password = binding.passInput.getText().toString().trim();
        String truepassword = binding.passtrueInput.getText().toString().trim();
        System.out.println("==修改密码" + password);
        System.out.println("==修改密码" + truepassword);
        System.out.println("==修改密码" + !password.equals(truepassword));

        if (!Validator.isValidPassword(password)) {
            MyToast.showCustom(this, getString(R.string.error_password_invalid));
            System.out.println("==修改密码44444444" + password);
        } else if (!password.equals(truepassword)) {
            MyToast.showCustom(this, getString(R.string.error_password_mismatch));
            System.out.println("==修改密码55555555" + password);
        }  else if (password.equals(oldppassword)) {
            MyToast.showCustom(this, getString(R.string.error_password_no_change));
            System.out.println("==修改密码66666666" + password);
        } else {
            UpdatePasswordQo data = UpdatePasswordQo
                    .builder()
                    .password(oldppassword)
                    .newPassword(password)
                    .passwordConfirm(truepassword)
                    .build();
            apiService.updatePassword(data).enqueue(new Callback<ResultData<LoginToken>>() {
                @Override
                public void onResponse(Call<ResultData<LoginToken>> call, Response<ResultData<LoginToken>> response) {
                    if (Common.isValidReq(response)) {
                        MyToast.showCustom(ChangePassword.this,getString(R.string.msg_change_password_success));
                        finish();
                    } else {
                        System.out.println("==修改密码" + 55555);
                        MyToast.showCustom(ChangePassword.this, response.body().getMsg());
                    }
                }

                @Override
                public void onFailure(Call<ResultData<LoginToken>> call, Throwable t) {
                    MyToast.showCustom(ChangePassword.this, getString(R.string.error_network_timeout));
                }
            });
        }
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