package com.pakistan.loan.pages.calresult;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import com.pakistan.loan.R;
import com.pakistan.loan.adapter.RepaymentAdapter;
import com.pakistan.loan.databinding.FragmentCalresultBinding;
import com.pakistan.loan.model.CalculatorApp;
import com.pakistan.loan.model.CalculatorAppConfig;
import com.pakistan.loan.model.RepaymentItem;
import com.pakistan.loan.pages.calhome.CalListActivity;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;

public class CalresultFragment extends Fragment {
    private FragmentCalresultBinding binding;
    private List<CalculatorApp> appList;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCalresultBinding.inflate(inflater, container, false);
        int statusBarHeight = Common.getStatusBarHeight(requireContext());
        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
        binding.ivName.setOnClickListener(view -> {
            Intent intent = new Intent(requireActivity(), CalListActivity.class);
            startActivity(intent);
        });
        binding.ivFh.setOnClickListener(view -> {
            Intent intent = new Intent(requireActivity(), CalListActivity.class);
            startActivity(intent);
        });
        binding.goComputing.setOnClickListener(view -> {
            goComputing();
        });
        binding.moneyInput.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(10), // 最大长度5位
                (source, start, end, dest, dstart, dend) -> {
                    String input = dest.toString() + source.toString();
                    if (input.isEmpty()) return null;
                    try {
                        int value = Integer.parseInt(input);
                        if (value > 1000000000) {
                            return ""; // 超过最大值，不允许输入
                        }
                    } catch (NumberFormatException e) {
                        return "";
                    }
                    return null;
                }
        });
        binding.numberInput.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(5),
                (source, start, end, dest, dstart, dend) -> {
                    String input = dest.toString() + source.toString();
                    if (input.isEmpty()) return null;
                    try {
                        int value = Integer.parseInt(input);
                        if (value > 36000) {
                            // ✅ 直接修改整个 EditText 内容
                            binding.numberInput.post(() -> {
                                binding.numberInput.setText("36000");
                                binding.numberInput.setSelection("36000".length());
                                MyToast.showCustom(getContext(), getString(R.string.max_value_exceeded));
                            });
                            // 返回空字符串，阻止本次输入
                            return "";
                        }
                    } catch (NumberFormatException e) {
                        return "";
                    }
                    return null;
                }
        });

        clearData();
        return binding.getRoot();
    }
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        clearData();
        if (!hidden) {
            // ✅ Fragment 被显示时调用
            getAppId();
        }
    }
    private void clearData() {
        binding.moneyInput.setText(null);
        binding.numberInput.setText(null);
        binding.boxOne.setVisibility(View.GONE);
        binding.yingAlso.setText(null);
        binding.boxTwo.setVisibility(View.GONE);
        binding.twoBenjin.setText(null);
        binding.twoLixi.setText(null);
        binding.twoZhk.setText(null);
        binding.boxThree.setVisibility(View.GONE);
        // 获取 Adapter
        RepaymentAdapter adapter = (RepaymentAdapter) binding.recyclerView.getAdapter();
        if (adapter != null) {
            adapter.clearData();  // 需要在 Adapter 中实现 clearData 方法
            adapter.notifyDataSetChanged();
        }
    }
    private void goComputing() {
        String menoy = binding.moneyInput.getText().toString().trim();
        String number = binding.numberInput.getText().toString().trim();

        if (TextUtils.isEmpty(menoy)) {
            MyToast.showCustom(getContext(), getString(R.string.enter_amount_r));
            return;
        }
        if (TextUtils.isEmpty(number)) {
            MyToast.showCustom(getContext(), getString(R.string.enter_days));
            return;
        }

        double amount = Double.parseDouble(menoy);

        int amountInt = Integer.parseInt(number);

        if (amount <= 0 || amountInt <= 0) {
            return;
        }
        // 块1
        binding.boxOne.setVisibility(View.VISIBLE);
        DecimalFormat df = new DecimalFormat("#,##0.00");
        int totalStr = amountInt > 30 ? 30 : amountInt;
        String a = df.format((amount / amountInt * totalStr) + amount * 0.001 * totalStr);
        binding.yingAlso.setText("Rs. " + a);
        // 块2
        binding.boxTwo.setVisibility(View.VISIBLE);
        binding.twoBenjin.setText("Rs. " + menoy);
        binding.twoLixi.setText("Rs. " + df.format(amount * 0.001 * amountInt));
        binding.twoZhk.setText("Rs. " + df.format(amount + (amount * 0.001 * amountInt)));
        // 块3
        binding.boxThree.setVisibility(View.VISIBLE);
        initRepaymentList(amount,amountInt);
    }
    private int getMonthCount(double amount) {
        if (amount <= 0) return 0;
        // 除以 30
        double result = amount / 30;
        // 否则四舍五入取整
        return (int) Math.ceil(result);
    }
    private void getAppId() {
        appList = CalculatorAppConfig.loadAppsFromAssets(getContext());
        System.out.println("====idid" + appList);
        // ivIcon
        int id = PrefsUtil.getSelectedAppId(requireContext());
        System.out.println("====idid" + id);
        // ✅ 根据 id 查找对应的应用数据
        CalculatorApp selectedApp = null;
        if (appList != null && id != -1) {
            for (CalculatorApp app : appList) {
                if (app.getId() == id) {
                    selectedApp = app;
                    break;
                }
            }
        }

        // 使用查找到的数据
        if (selectedApp != null) {
            // 更新 UI
             binding.ivIcon.setImageResource(getResources().getIdentifier(
                 selectedApp.getIconUrl(), "drawable", requireContext().getPackageName()));
             binding.ivName.setText(selectedApp.getName());
        } else {
            System.out.println("=== 选中的应用图标，id=" + id);
        }
    }

    private List<RepaymentItem> getRepaymentData(double amount,int month) {

        // 计算月数（天数 / 30
        int months = (int) Math.ceil(month / 30.0);

        List<RepaymentItem> list = new ArrayList<>();
        DecimalFormat df = new DecimalFormat("#,##0.00");
        df.setRoundingMode(RoundingMode.DOWN);

        double remainNum = 0;
        for (int i = 1; i <= months; i++) {
            // 本期天天数（超过三十天按三十天算）
            int totalStr = month - ((i - 1) * 30) > 30 ? 30 : month - ((i - 1) * 30);
            // 平均明天换多少
            double pjNum = amount / month * totalStr;
            // 每月利息
            double lxNum = amount * 0.001 * totalStr;
            // 全部利息
            double lxSum = amount * 0.001 * month;
            // 本期还款金额 ============================================
            String a = df.format(pjNum + lxNum);
            // 已还完多少
            remainNum = remainNum + pjNum + lxNum;
            // 本期利息 ============================================
            String b = df.format(lxNum);
            // 剩余未还
            String c = df.format(amount + lxSum - remainNum);



            if (i == months) {
                c = "0.00";
            }

            list.add(new RepaymentItem(i, "Rs. " + a, "Rs. " + b, "Rs. " + c));
        }
        return list;
    }
    // 2. 设置 RecyclerView
    private void initRepaymentList(double amount,int month) {
        RecyclerView recyclerView = binding.recyclerView; // 使用 viewBinding
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(layoutManager);

        // 从接口获取数据
        List<RepaymentItem> list = getRepaymentData(amount,month);
        RepaymentAdapter adapter = new RepaymentAdapter(list);
        recyclerView.setAdapter(adapter);
    }
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}