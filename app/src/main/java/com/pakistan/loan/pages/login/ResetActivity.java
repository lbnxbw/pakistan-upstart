package com.pakistan.loan.pages.login;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pakistan.loan.R;
import com.pakistan.loan.databinding.ActivityResetBinding;
import com.pakistan.loan.utils.Common;

public class ResetActivity extends AppCompatActivity {

    private ActivityResetBinding binding; // 你的 binding 类名

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityResetBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 获取状态栏高度并设置 padding
        int statusBarHeight = Common.getStatusBarHeight(this); // 注意：这里直接用 this，不需要 requireContext()

//        binding.passInput.setPadding(
//                binding.passInput.getPaddingLeft(),
//                statusBarHeight,
//                binding.passInput.getPaddingRight(),
//                binding.passInput.getPaddingBottom()
//        );

        binding.btnFinish.setOnClickListener(view -> {
            finish();
        });
    }
}