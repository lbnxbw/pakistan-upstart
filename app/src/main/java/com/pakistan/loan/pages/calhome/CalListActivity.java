package com.pakistan.loan.pages.calhome;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.pakistan.loan.adapter.CalculatorAdapter;
import com.pakistan.loan.databinding.ActivityCalListBinding;
import com.pakistan.loan.model.CalculatorApp;
import com.pakistan.loan.model.CalculatorAppConfig;
import com.pakistan.loan.pages.tabbar.TabBar;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.PrefsUtil;

import java.util.List;

public class CalListActivity extends AppCompatActivity {

    private ActivityCalListBinding binding;
    private List<CalculatorApp> appList;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityCalListBinding.inflate(getLayoutInflater());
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

        appList = CalculatorAppConfig.loadAppsFromAssets(CalListActivity.this);
        CalculatorAdapter adapter = new CalculatorAdapter(appList);

        binding.recyclerView.setLayoutManager(new GridLayoutManager(CalListActivity.this, 4));
        binding.recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(id -> {
            // 根据 id 处理不同逻辑
            PrefsUtil.saveSelectedAppId(this, id);

            // 跳转到 TabBar，并传入 type=1（计算器模式）和 showResult=true
            Intent intent = new Intent(this, TabBar.class);
            intent.putExtra("show_result", true);  // 添加标记，表示直接显示结果页
            startActivity(intent);
            finish();
        });
    }
}