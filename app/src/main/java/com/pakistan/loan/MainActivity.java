package com.pakistan.loan;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.api.RetrofitClient;
import com.pakistan.loan.databinding.ActivityMainBinding;
import com.pakistan.loan.pages.tabbar.TabBar;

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