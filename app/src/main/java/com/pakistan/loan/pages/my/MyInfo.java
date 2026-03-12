package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Context;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityForgotBinding;
import com.pakistan.loan.databinding.ActivityLoginBinding;
import com.pakistan.loan.databinding.ActivityMyInfoBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.utils.Base64RequestHandler;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.LoadingDialog;
import com.pakistan.loan.utils.MyToast;
import com.squareup.picasso.Picasso;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyInfo extends AppCompatActivity {

    private Picasso picasso;
    private ActivityMyInfoBinding binding;
    private static final int CAPTCHA_IMAGE_WIDTH = 109;
    private static final int CAPTCHA_IMAGE_HEIGHT = 109;
    private GetUserInfoData myInfo;
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        binding = ActivityMyInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
        initComponents();
        getInfo();
    }
    /**
     * 初始化组件
     */
    private void initComponents() {
        picasso = new Picasso.Builder(this)
                .addRequestHandler(new Base64RequestHandler())
                .build();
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
    private void getInfo() {
        apiService.getInfo().enqueue(new Callback<ResultData<GetUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetUserInfoData>> call, Response<ResultData<GetUserInfoData>> response) {
                if (Common.isValidReq(response)) {
                    myInfo = response.body().getData();
                    System.out.println("dwdwdwdwwdw" + myInfo);
                    picasso.load(myInfo.getAvatar())
                            .resize(CAPTCHA_IMAGE_WIDTH, CAPTCHA_IMAGE_HEIGHT)
                            .into(binding.memberImg);
                    if (myInfo != null && myInfo.getRealName() != null && !myInfo.getRealName().trim().isEmpty()) {
                        binding.memberName.setText(myInfo.getRealName().trim());
                    }
                    binding.memberEmail.setText(myInfo.getEmail());

                    if (myInfo != null && myInfo.getWalletAccount() != null && !myInfo.getWalletAccount().trim().isEmpty()) {
                        binding.memberBank.setText(myInfo.getWalletAccount());
                    }
                    if (myInfo != null && myInfo.getCnic() != null && !myInfo.getCnic().trim().isEmpty()) {
                        binding.memberCnic.setText(myInfo.getCnic());
                    }

                } else {
                    MyToast.showCustom(MyInfo.this, response.body().getMsg());
                }
            }
            @Override
            public void onFailure(Call<ResultData<GetUserInfoData>> call, Throwable t) {
//                MyToast.showCustom(getContext(), "网路超时");
            }
        });
    }
}