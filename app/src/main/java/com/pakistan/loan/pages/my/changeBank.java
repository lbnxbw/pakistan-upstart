package com.pakistan.loan.pages.my;


import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityChangeBankBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.PUserWallet;
import com.pakistan.loan.model.payChannelData;
import com.pakistan.loan.model.UpdateGiaoGiaoQo;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.utils.Validator;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class changeBank extends AppCompatActivity {
    private GetUserInfoData myInfo = null;
    private ActivityChangeBankBinding binding;
    private List<PUserWallet> easyList = new ArrayList<>();
    private List<PUserWallet> jazzList = new ArrayList<>();
    private List<payChannelData> payChannelList;

    private DialogOrbitLoading loadingDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChangeBankBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loadingDialog = new DialogOrbitLoading(this);

        getInfo();
        setupClickListeners();

        binding.toolbar.setOnClickListener(view -> {
            finish();
        });

        // 保存按钮
        binding.btnSave.setOnClickListener(v -> {
            if (ClickUtils.isFastClick(1000)) {
                return;
            }
            updateInfo();
        });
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

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (v != null && (v instanceof EditText)) {
                int[] location = new int[2];
                v.getLocationOnScreen(location);
                int x = location[0], y = location[1];
                if (!(ev.getRawX() > x && ev.getRawX() < x + v.getWidth()
                        && ev.getRawY() > y && ev.getRawY() < y + v.getHeight())) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    v.clearFocus();
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }
    private void setupClickListeners() {
        // ========== Easypaisa 添加 ==========
        binding.easyAdd.setOnClickListener(view -> {
            String input1 = binding.easyInput1.getText().toString().trim();
            String input2 = binding.easyInput2.getText().toString().trim();
            String input3 = binding.easyInput3.getText().toString().trim();

            if (TextUtils.isEmpty(input1)) {
                MyToast.showCustom(this, getString(R.string.hint_fill_first_account));
                return;
            }
            if (TextUtils.isEmpty(input2)) {
                binding.easy2.setVisibility(View.VISIBLE);
            } else if (TextUtils.isEmpty(input3)) {
                binding.easy3.setVisibility(View.VISIBLE);
            } else {
                MyToast.showCustom(this, getString(R.string.hint_max_accounts));
            }
        });

        // Easypaisa 删除第二个账户
        binding.easyBtn1.setOnClickListener(view -> {
            binding.easy2.setVisibility(View.GONE);
            binding.easyInput2.setText("");
            // 从列表中删除第二个账户（索引1）
            if (easyList.size() > 1) {
                easyList.remove(1);
            }
        });

        // Easypaisa 删除第三个账户
        binding.easyBtn2.setOnClickListener(view -> {
            binding.easy3.setVisibility(View.GONE);
            binding.easyInput3.setText("");
            // 从列表中删除第三个账户（索引2）
            if (easyList.size() > 2) {
                easyList.remove(2);
            }
        });

        // ========== Jazzcash 添加 ==========
        binding.jazzAdd.setOnClickListener(view -> {
            String input1 = binding.jazzInput1.getText().toString().trim();
            String input2 = binding.jazzInput2.getText().toString().trim();
            String input3 = binding.jazzInput3.getText().toString().trim();

            if (TextUtils.isEmpty(input1)) {
                MyToast.showCustom(this, getString(R.string.hint_fill_first_account));
                return;
            }
            if (TextUtils.isEmpty(input2)) {
                binding.jazz2.setVisibility(View.VISIBLE);
            } else if (TextUtils.isEmpty(input3)) {
                binding.jazz3.setVisibility(View.VISIBLE);
            } else {
                MyToast.showCustom(this, getString(R.string.hint_max_accounts));
            }
        });
        // Jazzcash 删除第二个账户
        binding.jazzBtn1.setOnClickListener(view -> {
            binding.jazz2.setVisibility(View.GONE);
            binding.jazzInput2.setText("");
            // 从列表中删除第二个账户（索引1）
            if (jazzList.size() > 1) {
                jazzList.remove(1);
            }
        });

        // Jazzcash 删除第三个账户
        binding.jazzBtn2.setOnClickListener(view -> {
            binding.jazz3.setVisibility(View.GONE);
            binding.jazzInput3.setText("");
            // 从列表中删除第三个账户（索引2）
            if (jazzList.size() > 2) {
                jazzList.remove(2);
            }
        });
    }

    private void getInfo() {
        apiService.getInfo().enqueue(new Callback<ResultData<GetUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetUserInfoData>> call, Response<ResultData<GetUserInfoData>> response) {
                if (Common.isValidReq(response)) {
                    myInfo = response.body().getData();

                    if (myInfo != null) {
                        // 处理 Easypaisa
                        easyList.clear();
                        if (myInfo.getEasypaisaArr() != null && !myInfo.getEasypaisaArr().isEmpty()) {
                            easyList.addAll(myInfo.getEasypaisaArr());
                            // 显示UI
                            for (int i = 0; i < easyList.size() && i < 3; i++) {
                                String account = easyList.get(i).getAccount();
                                if (i == 0) {
                                    binding.easyInput1.setText(account);
                                }
                                if (i == 1) {
                                    binding.easyInput2.setText(account);
                                    binding.easy2.setVisibility(View.VISIBLE);
                                }
                                if (i == 2) {
                                    binding.easyInput3.setText(account);
                                    binding.easy3.setVisibility(View.VISIBLE);
                                }
                            }
                        }

                        // 处理 Jazzcash
                        jazzList.clear();
                        if (myInfo.getJazzcashArr() != null && !myInfo.getJazzcashArr().isEmpty()) {
                            jazzList.addAll(myInfo.getJazzcashArr());
                            // 显示UI
                            for (int i = 0; i < jazzList.size() && i < 3; i++) {
                                String account = jazzList.get(i).getAccount();
                                if (i == 0) {
                                    binding.jazzInput1.setText(account);
                                }
                                if (i == 1) {
                                    binding.jazzInput2.setText(account);
                                    binding.jazz2.setVisibility(View.VISIBLE);
                                }
                                if (i == 2) {
                                    binding.jazzInput3.setText(account);
                                    binding.jazz3.setVisibility(View.VISIBLE);
                                }
                            }
                        }
                    }
                } else {
                    MyToast.showCustom(changeBank.this, response.body() != null ? response.body().getMsg() : getString(R.string.error_get_info_failed));
                }
            }

            @Override
            public void onFailure(Call<ResultData<GetUserInfoData>> call, Throwable t) {
                MyToast.showCustom(changeBank.this, getString(R.string.error_network_connection));
            }
        });
    }

    private void updateInfo() {
        // 获取输入框的值
        String easyInput1 = binding.easyInput1.getText().toString().trim();
        String easyInput2 = binding.easyInput2.getText().toString().trim();
        String easyInput3 = binding.easyInput3.getText().toString().trim();
        String jazzInput1 = binding.jazzInput1.getText().toString().trim();
        String jazzInput2 = binding.jazzInput2.getText().toString().trim();
        String jazzInput3 = binding.jazzInput3.getText().toString().trim();

        // 检查是否至少有一个账户
        if (TextUtils.isEmpty(easyInput1) && TextUtils.isEmpty(easyInput2) && TextUtils.isEmpty(easyInput3) &&
                TextUtils.isEmpty(jazzInput1) && TextUtils.isEmpty(jazzInput2) && TextUtils.isEmpty(jazzInput3)) {
            MyToast.showCustom(this, getString(R.string.error_wallet_required));
            return;
        }

        // 重新构建 Easypaisa 列表（根据输入框的值）
        List<PUserWallet> newEasyList = buildWalletList(
                new String[]{easyInput1, easyInput2, easyInput3},
                "Easypaisa"
        );

        // 重新构建 Jazzcash 列表（根据输入框的值）
        List<PUserWallet> newJazzList = buildWalletList(
                new String[]{jazzInput1, jazzInput2, jazzInput3},
                "Jazzcash"
        );

        // 验证账户格式
        if (!validateWalletList(newEasyList, "Easypaisa")) return;
        if (!validateWalletList(newJazzList, "Jazzcash")) return;

        // 构建请求数据
        UpdateGiaoGiaoQo data = UpdateGiaoGiaoQo.builder()
                .easypaisaArr(newEasyList)
                .jazzcashArr(newJazzList)
                .build();

        System.out.println("===提交的数据: " + data);
        String ip = getLocalIpAddress();
        System.out.println("本机IP: " + ip);
        // 提交更新
        loadingDialog.show();
        System.out.println("datadatadata" + data);
        apiService.updateGiaoGiao(data).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                loadingDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    MyToast.showCustom(changeBank.this, response.body().getMsg());
                    // 更新本地缓存
                    if (myInfo != null) {
                        myInfo.setEasypaisaArr(newEasyList);
                        myInfo.setJazzcashArr(newJazzList);
                        PrefsUtil.saveUserInfo(changeBank.this, myInfo);
                    }
                    finish();
                } else {
                    MyToast.showCustom(changeBank.this, getString(R.string.error_update_failed));
                }
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                loadingDialog.dismiss();
                MyToast.showCustom(changeBank.this, getString(R.string.error_network_request));
            }
        });
    }
    public static String getLocalIpAddress() {
        try {
            List<NetworkInterface> interfaces = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface networkInterface : interfaces) {
                List<InetAddress> addresses = Collections.list(networkInterface.getInetAddresses());
                for (InetAddress address : addresses) {
                    if (!address.isLoopbackAddress() && address.isSiteLocalAddress()) {
                        return address.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "0.0.0.0";
    }

    /**
     * 根据输入框的值构建钱包列表
     */
    private List<PUserWallet> buildWalletList(String[] inputs, String type) {
        List<PUserWallet> list = new ArrayList<>();
        List<String> existingAccounts = new ArrayList<>();  // 用于去重

        for (String input : inputs) {
            if (!TextUtils.isEmpty(input)) {
                String text = input;
                // 补0
                if (text.charAt(0) != '0') {
                    text = "0" + text;
                }
                if (!existingAccounts.contains(text)) {
                    existingAccounts.add(text);
                    PUserWallet wallet = new PUserWallet();
                    wallet.setType(type);
                    wallet.setAccount(text);
                    list.add(wallet);
                }
            }
        }
        return list;
    }

    /**
     * 验证钱包列表格式
     */
    private boolean validateWalletList(List<PUserWallet> list, String type) {
        for (PUserWallet wallet : list) {
            String account = wallet.getAccount();
            if (account != null && !account.isEmpty()) {
                // 验证手机号
                if (!Validator.isValidPhone(account)) {
                    String errorMsg = getString(R.string.error_account_format, type, account);
                    MyToast.showCustom(this, errorMsg);
                    return false;
                }
            }
        }
        return true;
    }
}