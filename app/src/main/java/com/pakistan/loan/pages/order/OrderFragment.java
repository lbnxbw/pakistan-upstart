package com.pakistan.loan.pages.order;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.pakistan.loan.databinding.FragmentOrderBinding;
import com.pakistan.loan.model.QuotaMoneyQo;
import com.pakistan.loan.pages.my.FeedbackSuggestions;
import com.pakistan.loan.utils.Common;

public class OrderFragment extends Fragment {

    private FragmentOrderBinding binding;
    List<QuotaMoneyQo>list;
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

        List<QuotaMoneyQo> list = Collections.emptyList();

        if (list == null || list.isEmpty()) {

            // 没有数据
            binding.NoOrders.setVisibility(View.VISIBLE);
            binding.thereOrder.setVisibility(View.GONE);

        } else {

            // 有数据
            binding.NoOrders.setVisibility(View.GONE);
            binding.thereOrder.setVisibility(View.VISIBLE);
        }



//        RecyclerView recyclerView = binding.recyclerOrder;
//
//        List<String> list = new ArrayList<>();
//        list.add("1");
//        list.add("2");
//        list.add("3");
//
//        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
//
//        OrderAdapter adapter = new OrderAdapter(getContext(), list);
//
//        recyclerView.setAdapter(adapter);
//        binding.repaymentDetails.setOnClickListener(view -> {
//            Intent intent = new Intent(requireActivity(), BillDetails.class);
//            startActivity(intent);
//        });
        return binding.getRoot();
    }
}