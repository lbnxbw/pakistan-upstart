package com.pakistan.loan.pages.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.pakistan.loan.databinding.FragmentHomeBinding;
import com.pakistan.loan.pages.login.LoginActivity;

public class HomeFragment extends Fragment {

    FragmentHomeBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);

        binding.identity.setOnClickListener(view -> {

            Intent intent = new Intent(requireActivity(), HomeIdentity.class);
            startActivity(intent);

        });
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

        return binding.getRoot();
    }
}