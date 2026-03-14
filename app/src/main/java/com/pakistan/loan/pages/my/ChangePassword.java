package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityChangePasswordBinding;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.updatePasswordQo;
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
            goChangePassword();
        });
        binding.toolbar.setOnClickListener(view -> {
            finish();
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
    }

    private void goChangePassword() {
        String oldppassword = binding.oldpassInput.getText().toString().trim();
        String password = binding.passInput.getText().toString().trim();
        String truepassword = binding.passtrueInput.getText().toString().trim();
        if (!Validator.isValidPassword(password)) {
            MyToast.showCustom(this, "密码不符合规范");
        } else if (!password.equals(truepassword)) {
            MyToast.showCustom(this, "两次密码不一致");
        } else {
            updatePasswordQo data = updatePasswordQo
                    .builder()
                    .password(oldppassword)
                    .newPassword(password)
                    .passwordConfirm(truepassword)
                    .build();
            apiService.updatePassword(data).enqueue(new Callback<ResultData<LoginToken>>() {
                @Override
                public void onResponse(Call<ResultData<LoginToken>> call, Response<ResultData<LoginToken>> response) {
                    if (Common.isValidReq(response)) {
                        MyToast.showCustom(ChangePassword.this,"修改成功");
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