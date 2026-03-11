package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.FragmentMyBinding;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyFragment extends Fragment {

    FragmentMyBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public void onResume() {
        super.onResume();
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
            Intent intent = new Intent(requireActivity(), MyInfo.class);
            startActivity(intent);
        });
        binding.feedbackSuggestions.setOnClickListener(view -> {
            Intent intent = new Intent(requireActivity(), FeedbackSuggestions.class);
            startActivity(intent);
        });
        binding.feedAq.setOnClickListener(view -> {
            Intent intent = new Intent(requireActivity(), FeedAQ.class);
            startActivity(intent);
        });
        binding.myRepayment.setOnClickListener(view -> {
            Intent intent = new Intent(requireActivity(), MyRepayment.class);
            startActivity(intent);
        });
        binding.changePassword.setOnClickListener(view -> {
            Intent intent = new Intent(requireActivity(), ChangePassword.class);
            startActivity(intent);
        });
        return binding.getRoot();
    }

    private void getInfo() {
        System.out.println("549595959");
        apiService.getInfo().enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    System.out.println("sqsqssqqs" + response.body());
                } else {
                    System.out.println("1111111111" + response.body());
//                        MyToast.showCustom(ChangePassword.this, response.body().getMsg());
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                System.out.println("22222222222");
            }
        });
    }
}