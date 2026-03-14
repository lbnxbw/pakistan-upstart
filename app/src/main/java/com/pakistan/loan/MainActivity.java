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
        startActivity(new Intent(this, TabBar.class));
    }

}