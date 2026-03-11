package com.pakistan.loan.pages.my;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.databinding.ActivityFeedbackSuggestionsBinding;
import com.pakistan.loan.utils.Common;

public class FeedbackSuggestions extends AppCompatActivity {
    private ActivityFeedbackSuggestionsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        binding = ActivityFeedbackSuggestionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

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