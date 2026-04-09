package com.pakistan.loan.pages.my;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pakistan.loan.R;
import com.pakistan.loan.databinding.ActivityFeedListBinding;
import com.pakistan.loan.databinding.ActivityInviteFriendBinding;
import com.pakistan.loan.utils.Common;

public class InviteFriend extends AppCompatActivity {

    private ActivityInviteFriendBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInviteFriendBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 设置工具栏返回按钮
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        // 设置状态栏
        setupStatusBar();
    }


    private void setupStatusBar() {
        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);
        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
    }
}