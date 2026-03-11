package com.pakistan.loan.pages.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.databinding.ActivityNumberLoansBinding;
import com.pakistan.loan.utils.Common;

public class NumberLoans extends AppCompatActivity {

    private ActivityNumberLoansBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityNumberLoansBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setOnClickListener(v -> {
            finish();
        });
//        int statusBarHeight = Common.getStatusBarHeight(this);
//
//        binding.topContent.setPadding(
//                binding.topContent.getPaddingLeft(),
//                statusBarHeight,
//                binding.topContent.getPaddingRight(),
//                binding.topContent.getPaddingBottom()
//        );
//        binding.PaymentInformation.setOnClickListener(v -> {
//            Intent intent = new Intent(NumberLoans.this, PaymentInformation.class);
//            startActivity(intent);
//        });
    }

}