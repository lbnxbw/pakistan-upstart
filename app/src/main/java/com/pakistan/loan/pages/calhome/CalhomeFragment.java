package com.pakistan.loan.pages.calhome;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import java.util.ArrayList;
import java.util.List;

import com.pakistan.loan.adapter.CalculatorAdapter;
import com.pakistan.loan.databinding.FragmentCalhomeBinding;
import com.pakistan.loan.model.CalculatorApp;
import com.pakistan.loan.model.CalculatorAppConfig;
import com.pakistan.loan.pages.tabbar.TabBar;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.PrefsUtil;

public class CalhomeFragment extends Fragment {
    private FragmentCalhomeBinding binding;
    private List<CalculatorApp> appList;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCalhomeBinding.inflate(inflater, container, false);
        int statusBarHeight = Common.getStatusBarHeight(requireContext());
        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );

        appList = CalculatorAppConfig.loadAppsFromAssets(getContext());
        if (appList == null) {
            appList = new ArrayList<>();
        } else if (appList.size() > 7) {
            appList = appList.subList(0, 7);
        }

        CalculatorApp newApp = new CalculatorApp();
        newApp.id = 0;
        newApp.name = "More";
        newApp.category = "Business";
        newApp.description = "Mobile financial services";
        newApp.iconUrl = "ic_rectangle";
        appList.add(newApp);

        CalculatorAdapter adapter = new CalculatorAdapter(appList);

        adapter.setOnItemClickListener(id -> {
            // 根据 id 处理不同逻辑
            if (id == 0) {
                // More 按钮点击
                Intent intent = new Intent(requireActivity(), CalListActivity.class);
                startActivity(intent);
                // 加载更多应用
            } else {
                // 其他应用点击
                PrefsUtil.saveSelectedAppId(requireContext(), id);
                if (getActivity() instanceof TabBar) {
                    ((TabBar) getActivity()).switchToResultFragment();
                }
                // 打开对应的应用
            }
        });


        binding.recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 4));
        binding.recyclerView.setAdapter(adapter);

        return binding.getRoot();
    }
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

}