package com.pakistan.loan.pages.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.databinding.ActivityNumberLoansBinding;
import com.pakistan.loan.databinding.ActivityHomeInformationBinding;
import com.pakistan.loan.utils.Common;

public class Information extends AppCompatActivity {

    private ActivityHomeInformationBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHomeInformationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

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
        binding.GoLoan.setOnClickListener(v -> {
            Intent intent = new Intent(Information.this, NumberLoans.class);
            startActivity(intent);
        });
    }
}