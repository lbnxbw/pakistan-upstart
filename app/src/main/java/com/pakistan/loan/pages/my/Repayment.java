package com.pakistan.loan.pages.my;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pakistan.loan.R;
import com.pakistan.loan.databinding.ActivityMyRepaymentBinding;
import com.pakistan.loan.model.QuotaMoneyQo;
import com.pakistan.loan.utils.Common;
import java.util.Collections;
import java.util.List;

public class Repayment extends AppCompatActivity {

    private ActivityMyRepaymentBinding binding;
    List<QuotaMoneyQo>list;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMyRepaymentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        List<QuotaMoneyQo> list = Collections.emptyList();

        if (list == null || list.isEmpty()) {

            // 没有数据
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.layoutRepayment.setVisibility(View.GONE);

        } else {

            // 有数据
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.layoutRepayment.setVisibility(View.VISIBLE);
        }
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
    }


}