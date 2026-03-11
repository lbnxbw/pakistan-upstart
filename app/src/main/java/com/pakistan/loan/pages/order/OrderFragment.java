package com.pakistan.loan.pages.order;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.pakistan.loan.R;
import com.pakistan.loan.databinding.FragmentMyBinding;
import com.pakistan.loan.databinding.FragmentOrderBinding;
import com.pakistan.loan.utils.Common;


public class OrderFragment extends Fragment {

    FragmentOrderBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }
    private void selectTab(int index){

        binding.tvPending.setTextColor(getResources().getColor(R.color.gray));
        binding.tvProcessing.setTextColor(getResources().getColor(R.color.gray));
        binding.tvFinish.setTextColor(getResources().getColor(R.color.gray));

        binding.linePending.setVisibility(View.INVISIBLE);
        binding.lineProcessing.setVisibility(View.INVISIBLE);
        binding.lineFinish.setVisibility(View.INVISIBLE);

        binding.layoutPending.setVisibility(View.GONE);
        binding.layoutProcessing.setVisibility(View.GONE);
        binding.layoutFinish.setVisibility(View.GONE);

        if(index == 0){
            binding.tvPending.setTextColor(getResources().getColor(R.color.green));
            binding.linePending.setVisibility(View.VISIBLE);
            binding.layoutPending.setVisibility(View.VISIBLE);
        }

        if(index == 1){
            binding.tvProcessing.setTextColor(getResources().getColor(R.color.green));
            binding.lineProcessing.setVisibility(View.VISIBLE);
            binding.layoutProcessing.setVisibility(View.VISIBLE);
        }

        if(index == 2){
            binding.tvFinish.setTextColor(getResources().getColor(R.color.green));
            binding.lineFinish.setVisibility(View.VISIBLE);
            binding.layoutFinish.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentOrderBinding.inflate(inflater, container, false);
        binding.tabPending.setOnClickListener(v -> selectTab(0));
        binding.tabProcessing.setOnClickListener(v -> selectTab(1));
        binding.tabFinish.setOnClickListener(v -> selectTab(2));
        selectTab(0); // 默认选中第一个
        return binding.getRoot();
    }
}