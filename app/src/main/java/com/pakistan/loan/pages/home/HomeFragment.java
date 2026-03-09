package com.pakistan.loan.pages.home;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.FragmentHomeBinding;
import com.pakistan.loan.databinding.FragmentMyBinding;
import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.VersionData;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    FragmentHomeBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);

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

    void checkUpdates(){
        apiService.checkUpdates(1, AppConfig.APP_ID).enqueue(new Callback<ResultData<VersionData>>() {
            @Override
            public void onResponse(Call<ResultData<VersionData>> call, Response<ResultData<VersionData>> response) {
                if(Common.isValidReq(response)){

                }
            }

            @Override
            public void onFailure(Call<ResultData<VersionData>> call, Throwable t) {

            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        TextView tvMessage = binding.getRoot().findViewById(R.id.texttext);
        String Token = PrefsUtil.getToken(requireActivity());
        tvMessage.setText(Token);
    }

}