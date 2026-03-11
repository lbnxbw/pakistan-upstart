package com.pakistan.loan.pages.my;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.pakistan.loan.databinding.FragmentMyBinding;
import com.pakistan.loan.utils.Common;

public class MyFragment extends Fragment {

    FragmentMyBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentMyBinding.inflate(inflater, container, false);


        Common.transparentStatusBar(requireActivity());

        int statusBarHeight = Common.getStatusBarHeight(requireContext());

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
        binding.myInfo.setOnClickListener(view -> {
            Intent intent = new Intent(requireActivity(), MyInfo.class);
            startActivity(intent);
        });
        binding.feedbackSuggestions.setOnClickListener(view -> {
            Intent intent = new Intent(requireActivity(), FeedbackSuggestions.class);
            startActivity(intent);
        });
        binding.feedAq.setOnClickListener(view -> {
            Intent intent = new Intent(requireActivity(), FeedAQ.class);
            startActivity(intent);
        });
        binding.myRepayment.setOnClickListener(view -> {
            Intent intent = new Intent(requireActivity(), MyRepayment.class);
            startActivity(intent);
        });
        binding.changePassword.setOnClickListener(view -> {
            Intent intent = new Intent(requireActivity(), ChangePassword.class);
            startActivity(intent);
        });
        return binding.getRoot();
    }
}