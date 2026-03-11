package com.pakistan.loan.pages.home;

import android.os.Bundle;
import android.content.Intent;
import android.widget.ImageView;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.R;
import com.pakistan.loan.databinding.ActivityHomeIdentityBinding;
import com.pakistan.loan.databinding.FragmentHomeBinding;
import com.pakistan.loan.utils.Common;

public class HomeIdentity extends AppCompatActivity {

    ActivityHomeIdentityBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHomeIdentityBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());

        Common.transparentStatusBar(this);

        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );

        binding.toolbar.setOnClickListener(v -> {
            finish();
        });

        // 跳转页面
        binding.information.setOnClickListener(v -> {
            Intent intent = new Intent(HomeIdentity.this, Information.class);
            startActivity(intent);
        });

    }
}