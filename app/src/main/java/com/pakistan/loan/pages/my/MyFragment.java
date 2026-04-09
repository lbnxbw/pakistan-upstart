package com.pakistan.loan.pages.my;

import static androidx.core.content.ContextCompat.getSystemService;
import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import androidx.fragment.app.Fragment;

import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.google.gson.Gson;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.FragmentMyBinding;
import com.pakistan.loan.model.CaptchaData;
import com.pakistan.loan.model.FeedbackReadNumQo;
import com.pakistan.loan.model.GetIsEditUserInfoData;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.home.HomeIdentity;
import com.pakistan.loan.pages.home.NumberLoans;
import com.pakistan.loan.pages.login.ForgotActivity;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.pages.login.ResetActivity;
import com.pakistan.loan.utils.Base64RequestHandler;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.DialogEmailHelper;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.utils.Validator;
import com.squareup.picasso.Picasso;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyFragment extends Fragment {
    FragmentMyBinding binding;
    String token = null;
    GetUserInfoData myInfo = null;
    private DialogEmailHelper forgotHelper;
    private Dialog dialog;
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
            binding.loginOut.setText(R.string.login);
        } else {
            getInfo();
            getFeedbackReadNum();
            binding.loginOut.setText(R.string.logout);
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

//        binding.inviteFriend.setOnClickListener(view -> {
//            if(token == null || token.isEmpty()){
//                goLogin();
//                return;
//            }
//            openInvite();
//        });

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
                MyToast.showCustom(requireContext(),getString(R.string.logout_success));
            }
            goLogin();
        });

        if (PrefsUtil.getToken(requireContext()) != null && !PrefsUtil.getToken(requireContext()).isEmpty()) {
            getInfo();
        }

        return binding.getRoot();
    }

    void goLogin(){
        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        startActivity(intent);
    }
    @SuppressLint("SetTextI18n")
    private void openEmail() {
        // 创建 Dialog
        dialog = new Dialog(requireActivity());
        dialog.setContentView(R.layout.activity_dialog_email);

        // 设置窗口属性
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.width = dpToPx(320);
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            dialog.getWindow().setAttributes(params);
        }

        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(true);

        // 初始化 Helper
        forgotHelper = new DialogEmailHelper(requireContext(), dialog.getWindow().getDecorView());

        // 设置下一步回调
        forgotHelper.setOnNextListener((code) -> {
            // 验证通过后的逻辑
            // 例如：跳转到重置密码页面
            sendEmailCode(code);

        });

        // 取消按钮
        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> {
                if (forgotHelper != null) {
                    forgotHelper.destroy();
                }
                dialog.dismiss();
            });
        }

        EditText emailCancel = dialog.findViewById(R.id.text_input);
        emailCancel.setText(myInfo.getEmail().substring(0, 3) + "****" + myInfo.getEmail().substring(7));
        dialog.setOnDismissListener(dialogInterface -> {
            if (forgotHelper != null) {
                forgotHelper.destroy();
            }
        });

        dialog.show();
    }

    private void openInvite() {
        Intent intent = new Intent(requireActivity(), InviteFriend.class);
        startActivity(intent);
    }

    private void sendEmailCode(String code) {
        apiService.verifyEmail(myInfo.getEmail(), code).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    Intent intent = new Intent(requireActivity(), changeBank.class);
                    intent.putExtra("email", myInfo.getEmail());
                    intent.putExtra("code", code);
                    startActivity(intent);
                    dialog.dismiss();
                } else {
                    MyToast.showCustom(getContext(), getString(R.string.verification_failed));
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                MyToast.showCustom(getContext(), getString(R.string.network_timeout_retry));
                dialog.dismiss();
            }
        });
    }

    // dp 转 px 工具方法
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
    private void getInfo() {
        myInfo = PrefsUtil.getUserInfo(requireContext());

        apiService.getInfo().enqueue(new Callback<ResultData<GetUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetUserInfoData>> call, Response<ResultData<GetUserInfoData>> response) {
                if (Common.isValidReq(response)) {
                    if (!isAdded() || getContext() == null) {
                        return;
                    }

                    GetUserInfoData myInfos = response.body().getData();

                    Glide.with(requireContext())
                            .load(myInfos.getAvatar())
                            .placeholder(R.drawable.ic_default_photo)
                            .into(binding.memberImg);

                    binding.memberName.setText(myInfos.getRealName() != null ? myInfos.getRealName() : "UpStart");
                    binding.memberEmail.setText(myInfos.getEmail());
                }
            }
            @Override
            public void onFailure(Call<ResultData<GetUserInfoData>> call, Throwable t) {
                MyToast.showCustom(getContext(), getString(R.string.network_timeout));
            }
        });
    }
    private void getFeedbackReadNum() {
        apiService.getFeedbackReadNum().enqueue(new Callback<ResultData<FeedbackReadNumQo>>() {
            @Override
            public void onResponse(Call<ResultData<FeedbackReadNumQo>> call, Response<ResultData<FeedbackReadNumQo>> response) {
                if (Common.isValidReq(response)) {
                    if (!isAdded() || getContext() == null) {
                        return;
                    }
                    Integer num = response.body().getData().getNum();
                    if (num > 0) {
                        binding.feedRed.setVisibility(View.VISIBLE);
                    } else  {
                        binding.feedRed.setVisibility(View.GONE);
                    }
                }
            }
            @Override
            public void onFailure(Call<ResultData<FeedbackReadNumQo>> call, Throwable t) {
                MyToast.showCustom(getContext(), getString(R.string.network_timeout));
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
                MyToast.showCustom(requireContext(), getString(R.string.network_timeout));
            }
        });
    }

}
