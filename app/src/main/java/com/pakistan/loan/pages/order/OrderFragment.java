package com.pakistan.loan.pages.order;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.FragmentOrderBinding;
import com.pakistan.loan.model.OrderListQo;
import com.pakistan.loan.utils.Common;


import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderFragment extends Fragment {

    private FragmentOrderBinding binding;

    private OrderAdapter adapter;

    private List<OrderListQo> orderList = new ArrayList<>();


    private void initRecycler() {

        binding.list.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new OrderAdapter(requireContext(), orderList);

        binding.list.setAdapter(adapter);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentOrderBinding.inflate(inflater, container, false);

        int statusBarHeight = Common.getStatusBarHeight(requireContext());

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );

        initRecycler();

        getOrderList();

        Log.d("OrderFragment", "onCreateView");

        return binding.getRoot();
    }


    private void getOrderList() {

    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}