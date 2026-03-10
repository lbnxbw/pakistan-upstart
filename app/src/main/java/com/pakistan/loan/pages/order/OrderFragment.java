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

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentOrderBinding.inflate(inflater, container, false);

        return binding.getRoot();
    }
}