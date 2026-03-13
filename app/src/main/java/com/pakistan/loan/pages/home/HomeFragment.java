package com.pakistan.loan.pages.home;

import static androidx.core.app.ActivityCompat.finishAffinity;
import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.text.Html;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.FragmentHomeBinding;
import com.pakistan.loan.databinding.FragmentMyBinding;
import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.VersionData;
import com.pakistan.loan.model.userMoneyData;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.pages.login.ResetActivity;
import com.pakistan.loan.pages.my.RepaymentStatus;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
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
//        System.out.println("11112312312312312312");
        checkUpdates();

        binding.text.setOnClickListener(view -> {

            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            startActivity(intent);
//            if(ClickUtils.isFastClick(1000)) return;
//
//            LoginQo loginQo = LoginQo.builder().email("123123123").password("12313123").build();
//            apiService.login(loginQo).enqueue(new Callback<ResultData<LoginToken>>() {
//                @Override
//                public void onResponse(Call<ResultData<LoginToken>> call, Response<ResultData<LoginToken>> response) {
//
//                    if(Common.isValidReq(response)){
//                        LoginToken loginToken = response.body().getData();
//                    }else{
//                        MyToast.showCustom(requireContext(),response.body().getMsg());
//                    }
//                }
//
//                @Override
//                public void onFailure(Call<ResultData<LoginToken>> call, Throwable t) {
//                }
//            });

        });
        getUserMoney();
        return binding.getRoot();
    }

    private void getUserMoney() {
        apiService.userMoney().enqueue(new Callback<ResultData<userMoneyData>>() {
            @Override
            public void onResponse(Call<ResultData<userMoneyData>> call, Response<ResultData<userMoneyData>> response) {
                if(Common.isValidReq(response)){
                    System.out.println("sqsqsqsqqq" + response.body());
                    MyToast.showCustom(requireContext(), "登录成功");

                    binding.tvQuotaMoney.setText(String.valueOf(response.body().getData().getLimitAmount()));
                } else {
                    System.out.println("请求成功2" + response);
                }
            }
            @Override
            public void onFailure(Call<ResultData<userMoneyData>> call, Throwable t) {
                System.out.println("请求失败");
            }
        });

    }
    private void getQuotaMoney() {
        apiService.getQuotaMoney().enqueue(new Callback<ResultData<QuotaMoneyQo>>() {
            @Override
            public void onResponse(Call<ResultData<QuotaMoneyQo>> call, Response<ResultData<QuotaMoneyQo>> response) {
                if(Common.isValidReq(response)){
                    System.out.println("sqsqsqsqqq11" + response.body());
                    Intent intent = new Intent(requireActivity(), NumberLoans.class);
                    startActivity(intent);
                } else {
                    if (response.body().getCode() == 301) {
                        Intent intent = new Intent(requireActivity(), HomeIdentity.class);
                        startActivity(intent);
                    } else {
                        MyToast.showCustom(requireContext(), response.body().getMsg());
                    }
                    System.out.println("sqsqsqsqqq22" + response.body());
                }
            }
            @Override
            public void onFailure(Call<ResultData<QuotaMoneyQo>> call, Throwable t) {
                System.out.println("sqsqsqsqqq33");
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