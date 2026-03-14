package com.pakistan.loan.pages.home;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.FragmentHomeBinding;
import com.pakistan.loan.model.GetIsEditUserInfoData;
import com.pakistan.loan.model.VersionData;
import com.pakistan.loan.model.UserMoneyData;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.model.QuotaMoneyQo;

import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    FragmentHomeBinding binding;
    List<QuotaMoneyQo> list;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);

        getUserMoney();

        List<QuotaMoneyQo> list = Collections.emptyList();

        if (list == null || list.isEmpty()) {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.layoutData.setVisibility(View.GONE);
        } else {
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.layoutData.setVisibility(View.VISIBLE);
        }

        Common.transparentStatusBar(requireActivity());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            binding.scrollView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                @Override
                public void onScrollChange(View view, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    if (scrollY > 0) {
                        binding.topContent.setBackgroundResource(R.color.white);
                        binding.upStart.setTextColor(getResources().getColor(R.color.colorPrimary));
                        binding.zh.setTextColor(getResources().getColor(R.color.colorPrimary));
                    } else {
                        binding.topContent.setBackgroundResource(R.color.colorPrimary);
                        binding.upStart.setTextColor(getResources().getColor(R.color.white));
                        binding.zh.setTextColor(getResources().getColor(R.color.white));
                    }
                }
            });
        }

        int statusBarHeight = Common.getStatusBarHeight(requireContext());

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );

        binding.identity.setOnClickListener(v -> {
            getQuotaMoney();
        });

        /* 检查更新 */
        checkUpdates();

        binding.text.setOnClickListener(view -> {
            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            startActivity(intent);
        });


        return binding.getRoot();
    }

    private void getUserMoney() {
        apiService.userMoney().enqueue(new Callback<ResultData<UserMoneyData>>() {
            @Override
            public void onResponse(Call<ResultData<UserMoneyData>> call, Response<ResultData<UserMoneyData>> response) {
                System.out.println("请求失败----" + response.body());
                if(Common.isValidReq(response)){
                    binding.tvQuotaMoney.setText(String.valueOf(response.body().getData().getLimitAmount()));
                }
            }
            @Override
            public void onFailure(Call<ResultData<UserMoneyData>> call, Throwable t) {

            }
        });

    }
    private void getQuotaMoney() {
        apiService.getIsEditUserInfo().enqueue(new Callback<ResultData<GetIsEditUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetIsEditUserInfoData>> call, Response<ResultData<GetIsEditUserInfoData>> response) {
                if(Common.isValidReq(response)){
                    System.out.println("sqsqsqsqqq11" + response.body().getData());
                    if (response.body().getData().getStatus() == 1) {
                      Intent intent = new Intent(requireActivity(), NumberLoans.class);
                      startActivity(intent);
                    } else {
                        Intent intent = new Intent(requireActivity(), HomeIdentity.class);
                        startActivity(intent);
                    }
                } else {

                    MyToast.showCustom(requireContext(), response.body().getMsg());
                }
            }
            @Override
            public void onFailure(Call<ResultData<GetIsEditUserInfoData>> call, Throwable t) {
                MyToast.showCustom(requireContext(), "网络超时");
            }
        });

    }
    void checkUpdates() {
        int code = Common.getVersionCode(requireContext());
        apiService.checkUpdates(code, AppConfig.APP_ID)
                .enqueue(new Callback<ResultData<VersionData>>() {
                    @Override
                    public void onResponse(Call<ResultData<VersionData>> call,
                                           Response<ResultData<VersionData>> response) {
                        if (!isAdded()) return;
                        if (Common.isValidReq(response)) {
                            VersionData versionData = response.body().getData();
                            if (versionData == null || !versionData.getNeedUpdate()) {
                                return;
                            }
                            boolean forceUpdate = versionData.getForceUpdate();
                            String url = versionData.getDownloadUrl();
                            String note = versionData.getReleaseNote();

                            AlertDialog.Builder builder =
                                    new AlertDialog.Builder(requireContext());

                            builder.setTitle("发现新版本 " + versionData.getLatestVersionName());

                            if (note == null || note.isEmpty()) {
                                note = "发现新版本，请及时更新";
                            }

                            note = note.replace("\\n", "\n");
                            builder.setMessage(note);

                            builder.setPositiveButton("立即更新", (dialog, which) -> {
                                try {
                                    Intent intent = new Intent(Intent.ACTION_VIEW);
                                    intent.setData(Uri.parse(url));
                                    startActivity(intent);
                                } catch (Exception e) {
                                    MyToast.showCustom(requireContext(),"无法打开下载链接");
                                }
                            });

                            if (!forceUpdate) {
                                builder.setNegativeButton("暂不更新",
                                        (dialog, which) -> dialog.dismiss());
                            }

                            builder.setCancelable(!forceUpdate);

                            AlertDialog dialog = builder.create();

                            dialog.setOnKeyListener((d, keyCode, event) -> {

                                if (forceUpdate && keyCode == KeyEvent.KEYCODE_BACK) {
                                    return true;
                                }

                                return false;
                            });
                            dialog.show();
                            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                                    .setTextColor(ContextCompat.getColor(
                                            requireContext(), R.color.black));
                        }
                    }

                    @Override
                    public void onFailure(Call<ResultData<VersionData>> call, Throwable t) {

                    }
                });
    }
}