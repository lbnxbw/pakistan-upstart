package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.pakistan.loan.base.BaseActivity;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityContactUsBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.getContactUsQo;
import com.pakistan.loan.pages.home.WebViewActivity;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;

import java.util.Date;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ContactUs extends BaseActivity {
    private ActivityContactUsBinding binding;
    String token = null;
    GetUserInfoData myInfo = new GetUserInfoData();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityContactUsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );

        myInfo = PrefsUtil.getUserInfo(this);
        System.out.println("==客服" + PrefsUtil.getUserInfo(this));
        binding.goCustmer.setOnClickListener(view -> {
            System.out.println("==客服1");
            token = PrefsUtil.getToken(this);
            if (token == null || token.isEmpty()) {
                Intent intent = new Intent(ContactUs.this, LoginActivity.class);
                startActivity(intent);
                return;
            }
            if (myInfo == null) {
                return;
            }
            System.out.println("==客服2");
            if((myInfo.getEmail() == null || myInfo.getEmail().isEmpty()) && (myInfo.getPhone() == null || myInfo.getPhone().isEmpty())) return;
            Intent intent = new Intent(ContactUs.this, WebViewActivity.class);
            System.out.println("==客服3");
            String emails = "";
            if (myInfo.getPhone() == null) {
                emails = myInfo.getEmail();
            } else {
                emails = myInfo.getPhone();
            }
            intent.putExtra("url", "https://service.upstart.fit/h5/#/pages/chat/chat-box?email=" + emails + "&code=Aa11111&chatIdx=0&time="  + new Date().getTime());
            startActivity(intent);
        });

        binding.copy.setOnClickListener(view -> {
            gocopy(binding.emailText.getText());
        });
        binding.copys.setOnClickListener(view -> {
            gocopy(binding.whatText.getText());
        });

        binding.toolbar.setOnClickListener(view -> {
            finish();
        });

        getContactUs();
    }

    private void gocopy(CharSequence text) {
        // 获取剪贴板管理器
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);

        // 创建剪贴板数据
        ClipData clip = ClipData.newPlainText("label", text);

        // 设置到剪贴板
        clipboard.setPrimaryClip(clip);

        // 提示用户
        MyToast.showCustom(ContactUs.this, "复制成功");
    }

    private void getContactUs() {
        apiService.getContactUs().enqueue(new Callback<ResultData<getContactUsQo>>() {
            @Override
            public void onResponse(Call<ResultData<getContactUsQo>> call, Response<ResultData<getContactUsQo>> response) {
                if (Common.isValidReq(response)) {
                    getContactUsQo data = response.body().getData();
                    binding.emailText.setText(data.getEmail());
                    binding.whatText.setText(data.getWhatsApp());
                }
            }

            @Override
            public void onFailure(Call<ResultData<getContactUsQo>> call, Throwable t) {

            }
        });
    }
}