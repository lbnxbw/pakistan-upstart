package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.bumptech.glide.Glide;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.FragmentMyBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.LoginToken;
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

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public void onResume() {
        super.onResume();
        token = PrefsUtil.getToken(requireContext());
        if(token == null || token.isEmpty()){
            binding.loginOut.setText("登录");
        } else {
            binding.loginOut.setText("退出登录");
        }
        getInfo();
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
            if(token == null || token.isEmpty()){
                goLogin();
                return;
            }
            Intent intent = new Intent(requireActivity(), MyInfo.class);
            startActivity(intent);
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
            Intent intent = new Intent(requireActivity(), MyRepayment.class);
            startActivity(intent);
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
                binding.memberImg.setImageResource(R.drawable.ic_default_photo);
                binding.memberName.setText("UpStart");
                binding.memberEmail.setText("");
                MyToast.showCustom(requireContext(),"退出成功");
            }
            goLogin();
        });

        return binding.getRoot();
    }

    void goLogin(){
        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        startActivity(intent);
    }

    private void getInfo() {
        apiService.getInfo().enqueue(new Callback<ResultData<GetUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetUserInfoData>> call, Response<ResultData<GetUserInfoData>> response) {
                if (Common.isValidReq(response)) {
                    GetUserInfoData myInfo = response.body().getData();
                    Glide.with(MyFragment.this)
                            .load(myInfo.getAvatar())
                            .placeholder(R.drawable.ic_default_photo)
                            .into(binding.memberImg);
                    if (myInfo != null && myInfo.getRealName() != null && !myInfo.getRealName().trim().isEmpty()) {
                        binding.memberName.setText(myInfo.getRealName().trim());
                    } else {
                        binding.memberName.setText("UpStart");
                    }
                    binding.memberEmail.setText(myInfo.getEmail());
                } else {
//                  MyToast.showCustom(getContext(), response.body().getMsg());
                }
            }
            @Override
            public void onFailure(Call<ResultData<GetUserInfoData>> call, Throwable t) {
//                MyToast.showCustom(getContext(), "网路超时");
            }
        });
    }
}