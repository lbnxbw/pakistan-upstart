package com.pakistan.loan;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.api.RetrofitClient;
import com.pakistan.loan.databinding.ActivityMainBinding;
import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.pages.order.BillDetails;
import com.pakistan.loan.pages.tabbar.TabBar;
import com.pakistan.loan.pages.my.Repayment;
import com.pakistan.loan.pages.order.OrderFragment;
import com.pakistan.loan.pages.login.RegisterActivity;
import com.pakistan.loan.pages.login.ForgotActivity;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.pages.order.BillDetails;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;

import java.io.IOException;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    // 视图绑定
    ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        RetrofitClient.createService(this);

//        startActivity(new Intent(this, BillDetails.class));
        startActivity(new Intent(this, TabBar.class));
//
//        // 绑定布局根节点
//        binding = ActivityMainBinding.inflate(getLayoutInflater());
//        setContentView(binding.getRoot());
//
//        binding.text.setOnClickListener(view -> {
//            apiService.login(LoginQo.builder().email("").password("").build()).enqueue(new Callback<ResultData<LoginToken>>() {
//                @Override
//                public void onResponse(Call<ResultData<LoginToken>> call, Response<ResultData<LoginToken>> response) {
//                    if(Common.isValidReq(response)){
//                        LoginToken loginToken = response.body().getData();
//                        System.out.println("请求成功: " + loginToken.getToken());
//                    } else {
//                        MyToast.showCustom(MainActivity.this, response.body().getMsg());
//                    }
//                }
//
//                @Override
//                public void onFailure(Call<ResultData<LoginToken>> call, Throwable t) {
//                    System.out.println("请求失败: " + t.getMessage());
//                }
//            });
//        });

    }

}