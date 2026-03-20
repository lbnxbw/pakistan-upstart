package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.os.Looper;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.google.gson.Gson;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.FragmentMyBinding;
import com.pakistan.loan.model.GetIsEditUserInfoData;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.pages.home.HomeIdentity;
import com.pakistan.loan.pages.home.NumberLoans;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyFragment extends Fragment {

    FragmentMyBinding binding;

    String token = null;

    GetUserInfoData myInfo = null;

    @Override
    public void onResume() {
        super.onResume();
        token = PrefsUtil.getToken(requireContext());
        if(token != null && !token.isEmpty()){
            getInfo();
        }
        onload();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    public void onload() {
        token = PrefsUtil.getToken(requireContext());
        if(token == null || token.isEmpty()){
            binding.loginOut.setText("登录");
        } else {
            getInfo();
            binding.loginOut.setText("退出登录");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentMyBinding.inflate(inflater, container, false);

        Common.transparentStatusBar(requireActivity());

        int statusBarHeight = Common.getStatusBarHeight(requireContext());

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );

        binding.myInfo.setOnClickListener(view -> {
            getIsEditUserInfo();
        });

        binding.feedbackSuggestions.setOnClickListener(view -> {
            if(token == null || token.isEmpty()){
                goLogin();
                return;
            }
            Intent intent = new Intent(requireActivity(), FeedbackSuggestions.class);
            startActivity(intent);
        });

        binding.feedAq.setOnClickListener(view -> {
            Intent intent = new Intent(requireActivity(), FeedAQ.class);
            startActivity(intent);
        });

        binding.myRepayment.setOnClickListener(view -> {
            if(token == null || token.isEmpty()){
                goLogin();
                return;
            }
            Intent intent = new Intent(requireActivity(), Repayment.class);
            startActivity(intent);
        });
        binding.changeAccount.setOnClickListener(view -> {
            if(token == null || token.isEmpty()){
                goLogin();
                return;
            }
            openEmail();
        });
        binding.changePassword.setOnClickListener(view -> {
            if(token == null || token.isEmpty()){
                goLogin();
                return;
            }
            Intent intent = new Intent(requireActivity(), ChangePassword.class);
            startActivity(intent);
        });

        binding.loginOut.setOnClickListener(view -> {
            if(token != null && !token.isEmpty()){
                PrefsUtil.clearLoginInfo(requireContext());
                Handler handler = new Handler(Looper.getMainLooper());
                handler.postDelayed(() -> {
                    // 延时执行的代码
                    binding.memberImg.setImageResource(R.drawable.ic_default_photo);
                    binding.memberName.setText("UpStart");
                    binding.memberEmail.setText("");
                }, 1000);
                MyToast.showCustom(requireContext(),"退出成功");
            }
            goLogin();
        });
        getInfo();
        return binding.getRoot();
    }

    void goLogin(){
        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        startActivity(intent);
    }
    private void  openEmail() {

    }
    private void getInfo() {
        myInfo = PrefsUtil.getUserInfo(requireContext());
        apiService.getInfo().enqueue(new Callback<ResultData<GetUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetUserInfoData>> call, Response<ResultData<GetUserInfoData>> response) {
                if (Common.isValidReq(response)) {
                    GetUserInfoData myInfos = response.body().getData();
                    Glide.with(MyFragment.this)
                            .load(myInfos.getAvatar())
                            .placeholder(R.drawable.ic_default_photo)
//                            .listener(new RequestListener<Drawable>() {
//                                @Override
//                                public boolean onLoadFailed(@Nullable GlideException e, Object model,
//                                                            Target<Drawable> target, boolean isFirstResource) {
//                                    Log.e("Glide", "图片加载失败", e);
//                                    if (e != null) {
//                                        for (Throwable t : e.getRootCauses()) {
//                                            Log.e("Glide", "原因: " + t.getMessage());
//                                        }
//                                    }
//                                    return false;
//                                }
//
//                                @Override
//                                public boolean onResourceReady(Drawable resource, Object model,
//                                                               Target<Drawable> target, DataSource dataSource,
//                                                               boolean isFirstResource) {
//                                    Log.d("Glide", "图片加载成功");
//                                    return false;
//                                }
//                            })
                            .into(binding.memberImg);
                    binding.memberName.setText(myInfos.getRealName() != null ? myInfos.getRealName() : "UpStart");
                    binding.memberEmail.setText(myInfos.getEmail());
                }
            }
            @Override
            public void onFailure(Call<ResultData<GetUserInfoData>> call, Throwable t) {
                MyToast.showCustom(getContext(), "网路超时");
            }
        });
    }
    private void getIsEditUserInfo() {
        token = PrefsUtil.getToken(requireContext());
        if(token == null || token.isEmpty()){
            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            startActivity(intent);
            return;
        }
        apiService.getIsEditUserInfo().enqueue(new Callback<ResultData<GetIsEditUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetIsEditUserInfoData>> call, Response<ResultData<GetIsEditUserInfoData>> response) {
                if(Common.isValidReq(response)){
                    if (response.body().getData().getStatus() == 1) {
                        Intent intent = new Intent(requireActivity(), MyInfo.class);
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
}
