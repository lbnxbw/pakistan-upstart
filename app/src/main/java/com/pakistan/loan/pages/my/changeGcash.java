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
import com.pakistan.loan.databinding.ActivityChangeGcashBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.PUserWallet;
import com.pakistan.loan.model.UpdateGiaoGiaoQo;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.utils.Validator;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class changeGcash extends AppCompatActivity {
    private GetUserInfoData myInfo = null;
    private ActivityChangeGcashBinding binding;
    private List<PUserWallet> gcashList = new ArrayList<>();
    private DialogOrbitLoading loadingDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChangeGcashBinding.inflate(getLayoutInflater());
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
        // ========== GCash 添加 ==========
        binding.gcashAdd.setOnClickListener(view -> {
            String input1 = binding.gcashInput1.getText().toString().trim();
            String input2 = binding.gcashInput2.getText().toString().trim();
            String input3 = binding.gcashInput3.getText().toString().trim();

            if (TextUtils.isEmpty(input1)) {
                MyToast.showCustom(this, getString(R.string.hint_fill_first_account));
                return;
            }
            if (TextUtils.isEmpty(input2)) {
                binding.gcash2.setVisibility(View.VISIBLE);
            } else if (TextUtils.isEmpty(input3)) {
                binding.gcash3.setVisibility(View.VISIBLE);
            } else {
                MyToast.showCustom(this, getString(R.string.hint_max_accounts));
            }
        });

        // GCash 删除第二个账户
        binding.gcashBtn1.setOnClickListener(view -> {
            binding.gcash2.setVisibility(View.GONE);
            binding.gcashInput2.setText("");
            if (gcashList.size() > 1) {
                gcashList.remove(1);
            }
        });

        // GCash 删除第三个账户
        binding.gcashBtn2.setOnClickListener(view -> {
            binding.gcash3.setVisibility(View.GONE);
            binding.gcashInput3.setText("");
            if (gcashList.size() > 2) {
                gcashList.remove(2);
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
                        // 处理 GCash
                        gcashList.clear();
                        if (myInfo.getGcashArr() != null && !myInfo.getGcashArr().isEmpty()) {
                            gcashList.addAll(myInfo.getGcashArr());
                            // 显示UI
                            for (int i = 0; i < gcashList.size() && i < 3; i++) {
                                String account = gcashList.get(i).getAccount();
                                if (i == 0) {
                                    binding.gcashInput1.setText(account);
                                }
                                if (i == 1) {
                                    binding.gcashInput2.setText(account);
                                    binding.gcash2.setVisibility(View.VISIBLE);
                                }
                                if (i == 2) {
                                    binding.gcashInput3.setText(account);
                                    binding.gcash3.setVisibility(View.VISIBLE);
                                }
                            }
                        }
                    }
                } else {
                    MyToast.showCustom(changeGcash.this, response.body() != null ? response.body().getMsg() : getString(R.string.error_get_info_failed));
                }
            }

            @Override
            public void onFailure(Call<ResultData<GetUserInfoData>> call, Throwable t) {
                MyToast.showCustom(changeGcash.this, getString(R.string.error_network_connection));
            }
        });
    }

    private void updateInfo() {
        // 获取输入框的值
        String gcashInput1 = binding.gcashInput1.getText().toString().trim();
        String gcashInput2 = binding.gcashInput2.getText().toString().trim();
        String gcashInput3 = binding.gcashInput3.getText().toString().trim();

        // 检查是否至少有一个账户
        if (TextUtils.isEmpty(gcashInput1) && TextUtils.isEmpty(gcashInput2) && TextUtils.isEmpty(gcashInput3)) {
            MyToast.showCustom(this, getString(R.string.error_wallet_required));
            return;
        }

        // 重新构建 GCash 列表
        List<PUserWallet> newGcashList = buildWalletList(
                new String[]{gcashInput1, gcashInput2, gcashInput3},
                "GCash"
        );

        // 验证账户格式
        if (!validateWalletList(newGcashList, "GCash")) return;

        // 构建请求数据
        UpdateGiaoGiaoQo data = UpdateGiaoGiaoQo.builder()
                .gcashArr(newGcashList)
                .build();

        System.out.println("提交的数据: " + data);

        loadingDialog.show();
        apiService.updateGiaoGiao(data).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                loadingDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    MyToast.showCustom(changeGcash.this, response.body().getMsg());
                    // 更新本地缓存
                    if (myInfo != null) {
                        myInfo.setGcashArr(newGcashList);
                        PrefsUtil.saveUserInfo(changeGcash.this, myInfo);
                    }
                    finish();
                } else {
                    MyToast.showCustom(changeGcash.this, getString(R.string.error_update_failed));
                }
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                loadingDialog.dismiss();
                MyToast.showCustom(changeGcash.this, getString(R.string.error_network_request));
            }
        });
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
     * 验证钱包列表格式（GCash 手机号格式）
     * 菲律宾手机号格式：+63 或 09 开头，共11-13位
     */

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