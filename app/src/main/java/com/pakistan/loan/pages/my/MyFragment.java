package com.pakistan.loan.pages.my;

import static androidx.core.content.ContextCompat.getSystemService;
import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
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
import android.widget.TextView;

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
import com.pakistan.loan.base.BaseFragment;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.FragmentMyBinding;
import com.pakistan.loan.model.CaptchaData;
import com.pakistan.loan.model.FeedbackReadNumQo;
import com.pakistan.loan.model.GetIsEditUserInfoData;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.IsPhoneQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.SetPhoneQo;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.home.FillEmergencyActivity;
import com.pakistan.loan.pages.home.HomeIdentity;
import com.pakistan.loan.pages.home.Information;
import com.pakistan.loan.pages.home.NumberLoans;
import com.pakistan.loan.pages.home.WebViewActivity;
import com.pakistan.loan.pages.login.ForgotActivity;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.pages.login.ResetActivity;
import com.pakistan.loan.utils.Base64RequestHandler;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.DialogEmailHelper;
import com.pakistan.loan.utils.DialogPhoneHelper;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.utils.Validator;
import com.skytech.devicelock.wrapper.SkyTechDeviceLockManager;
import com.squareup.picasso.Picasso;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyFragment extends BaseFragment {
    FragmentMyBinding binding;
    String token = null;
    Boolean goinfo = true;
    GetUserInfoData myInfo = null;
    private DialogPhoneHelper phoneHelper;
    private Dialog phoneDialog;
    private DialogEmailHelper forgotHelper;
    private Dialog dialog;
    private String version;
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
            if(token == null || token.isEmpty()){
                goLogin();
                return;
            }
            if (goinfo) {
                goinfo = false;
                getIsEditUserInfo();
            }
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

        binding.contactUs.setOnClickListener(view -> {
            if(token == null || token.isEmpty()){
                goLogin();
                return;
            }
            Intent intent = new Intent(requireActivity(), ContactUs.class);
            startActivity(intent);
        });

        binding.changeAccount.setOnClickListener(view -> {
            if(token == null || token.isEmpty()){
                goLogin();
                return;
            }

            if (AppConfig.COUNTRY.equals("PK")) {
                Intent intent = new Intent(getContext(), changeBank.class);
                startActivity(intent);
            } else {
                Intent intent = new Intent(getContext(), changeGcash.class);
                startActivity(intent);
            }
//            有验证的方式
//            isPhone();
        });
//        binding.changePassword.setOnClickListener(view -> {
//            if(token == null || token.isEmpty()){
//                goLogin();
//                return;
//            }
//            Intent intent = new Intent(requireActivity(), ChangePassword.class);
//            startActivity(intent);
//        });

//        binding.emergencyContact.setOnClickListener(view -> {
//            if(token == null || token.isEmpty()){
//                goLogin();
//                return;
//            }
//            Intent intent = new Intent(requireActivity(), FillEmergencyActivity.class);
//            startActivity(intent);
//        });

        binding.loan.setOnClickListener(view -> {
            Intent intent = new Intent(getContext(), WebViewActivity.class);
            intent.putExtra("url", "https://download.upstart.fit/uloan.html");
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
//                    binding.memberImg.setImageResource(R.drawable.ic_default_photo);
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
        version = getVersionName();
        binding.versionText.setText("v " + version);
        return binding.getRoot();
    }
    private String getVersionName() {
        try {
            if (getActivity() == null) return "1.0.0";
            PackageManager pm = getActivity().getPackageManager();
            PackageInfo packageInfo = pm.getPackageInfo(getActivity().getPackageName(), 0);
            return packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return "1.0.0";
        }
    }
    private void isPhone() {
        apiService.isPhone().enqueue(new Callback<ResultData<IsPhoneQo>>() {
            @Override
            public void onResponse(Call<ResultData<IsPhoneQo>> call, Response<ResultData<IsPhoneQo>> response) {
                if (Common.isValidReq(response) && response.body() != null) {
                    if (response.body().getData().getIsPhone() == 0) {
                        openPhone();
                    } else {
                        openEmail();
                    }
                }
            }
            @Override
            public void onFailure(Call<ResultData<IsPhoneQo>> call, Throwable t) {
            }
        });
    }
    void goLogin(){
        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        startActivity(intent);
    }
    @SuppressLint("SetTextI18n")
    private void openPhone() {
        // 检查 Fragment 是否存活
        if (!isAdded() || getActivity() == null) {
            return;
        }
        // 创建 Dialog
        phoneDialog = new Dialog(requireActivity());
        phoneDialog.setContentView(R.layout.activity_dialog_phone);

        // 设置窗口属性
        if (phoneDialog.getWindow() != null) {
            phoneDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = phoneDialog.getWindow().getAttributes();
            params.width = dpToPx(320);
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            phoneDialog.getWindow().setAttributes(params);
        }

        phoneDialog.setCancelable(false);
        phoneDialog.setCanceledOnTouchOutside(true);

        // 初始化 Helper
        phoneHelper = new DialogPhoneHelper(requireContext(), phoneDialog.getWindow().getDecorView());

        // 设置下一步回调
        phoneHelper.setOnNextListener((code,phone) -> {
            // 验证通过后的逻辑
            // 例如：跳转到重置密码页面
            setPhone(code,phone);
        });

        // 取消按钮
        Button btnCancel = phoneDialog.findViewById(R.id.btn_cancel);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> {
                if (phoneHelper != null) {
                    phoneHelper.destroy();
                }
                phoneDialog.dismiss();
            });
        }

        phoneDialog.setOnDismissListener(dialogInterface -> {
            if (phoneHelper != null) {
                phoneHelper.destroy();
            }
        });

        phoneDialog.show();
    }

    private void setPhone(String code,String phone) {
        if (phone == null || phone.isEmpty() || code == null || code.isEmpty()) {
            return;
        }
        SetPhoneQo SetPhoneQo = new SetPhoneQo();
        SetPhoneQo.setCode(code);
        SetPhoneQo.setPhone(phone);
        apiService.setPhone(SetPhoneQo).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    phoneDialog.dismiss();
                    Intent intent = new Intent(requireActivity(), changeBank.class);
                    startActivity(intent);
                } else {
                    String errorMsg = response.body() != null ? response.body().getMsg() : getContext().getString(R.string.msg_send_failed);
                    MyToast.showCustom(getContext(), errorMsg);
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                phoneDialog.dismiss();
            }
        });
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
        forgotHelper.setOnNextListener((phone,code) -> {
            // 验证通过后的逻辑
            // 例如：跳转到重置密码页面
            sendEmailCode(phone,code);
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
        emailCancel.setText(myInfo.getPhone().substring(0, 3) + "****" + myInfo.getPhone().substring(7));
        dialog.setOnDismissListener(dialogInterface -> {
            if (forgotHelper != null) {
                forgotHelper.destroy();
            }
        });

        dialog.show();
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }
    private void openInvite() {
        Intent intent = new Intent(requireActivity(), InviteFriend.class);
        startActivity(intent);
    }

    private void sendEmailCode(String phone, String code) {
        apiService.verifyEmail(phone, code).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    Intent intent = new Intent(requireActivity(), changeBank.class);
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

//                    Glide.with(requireContext())
//                            .load(myInfos.getAvatar())
//                            .placeholder(R.drawable.ic_default_photo)
//                            .into(binding.memberImg);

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
        String phoneModel = SkyTechDeviceLockManager.getDeviceModelPublic();
        apiService.getIsEditUserInfo(phoneModel).enqueue(new Callback<ResultData<GetIsEditUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetIsEditUserInfoData>> call, Response<ResultData<GetIsEditUserInfoData>> response) {
                if(Common.isValidReq(response)){
                    goinfo = true;
                    if (response.body().getData().getStatus() == 4) {
                        showUnfollowDialog();
                        return;
                    }

                    if (response.body().getData().getStatus() == 2 || response.body().getData().getStatus() == 3) {
                        Intent intent = new Intent(requireActivity(), MyInfo.class);
                        startActivity(intent);
                    } else {
                        Intent intent = new Intent(requireActivity(), Information.class);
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

    private void showUnfollowDialog() {
        Dialog dialog = new Dialog(getContext());
        dialog.setContentView(R.layout.activity_dialog_unfollow);
        TextView textView = dialog.findViewById(R.id.text);
        textView.setText((R.string.qualification_not_met));

        // 设置窗口属性
        if (dialog.getWindow() != null) {
            // 关键：设置背景透明
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            // 设置宽度
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.width = dpToPx(260);  // 固定宽度 300dp
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            dialog.getWindow().setAttributes(params);
        }

        // 设置按钮点击事件
        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
        Button btnConfirm = dialog.findViewById(R.id.btn_confirm);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            dialog.dismiss();
        });

        dialog.show();
    }

}
