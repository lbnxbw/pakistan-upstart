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
import com.pakistan.loan.databinding.ActivityForgotBinding;
import com.pakistan.loan.utils.Common;

public class ForgotActivity extends AppCompatActivity {

    private ActivityForgotBinding binding; // 你的 binding 类名

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityForgotBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 获取状态栏高度并设置 padding
        int statusBarHeight = Common.getStatusBarHeight(this); // 注意：这里直接用 this，不需要 requireContext()

//        binding.textInput.setPadding(
//                binding.textInput.getPaddingLeft(),
//                statusBarHeight,
//                binding.textInput.getPaddingRight(),
//                binding.textInput.getPaddingBottom()
//        );


        binding.btnNextstep.setOnClickListener(view -> {
            Intent intent = new Intent(binding.btnNextstep.getContext(), ResetActivity.class);
            startActivity(intent);
        });

        binding.btnFinish.setOnClickListener(view -> {
            finish();
        });
    }
}