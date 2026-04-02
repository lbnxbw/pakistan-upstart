package com.pakistan.loan.pages.home;

import static androidx.core.app.ActivityCompat.finishAffinity;
import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.os.LocaleListCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;

import android.text.Html;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.engagelab.privates.core.api.MTCorePrivatesApi;
import com.engagelab.privates.push.api.MTPushPrivatesApi;
import com.pakistan.loan.BuildConfig;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.FragmentHomeBinding;
import com.pakistan.loan.databinding.FragmentMyBinding;
import com.pakistan.loan.model.GetIsEditUserInfoData;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.OrderListQo;
import com.pakistan.loan.model.PayResult;
import com.pakistan.loan.model.VersionData;
import com.pakistan.loan.model.UserMoneyData;
import com.pakistan.loan.model.getRePayMoneyQo;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.pages.login.ResetActivity;
import com.pakistan.loan.pages.my.MyFragment;
import com.pakistan.loan.pages.my.RepaymentStatus;
import com.pakistan.loan.pages.order.BillDetails;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.model.QuotaMoneyQo;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    String token = null;
    FragmentHomeBinding binding;
    List<QuotaMoneyQo> list;

    // 添加语言选择相关的变量
    private PopupWindow languagePopup;
    private String currentLanguage = "اردو"; // 默认语言
    private static final String PREFS_NAME = "settings";
    private static final String KEY_LANGUAGE = "language";
    GetUserInfoData myInfo = new GetUserInfoData();
    private int status = -1;
    private String orderId = null;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();

        // 在视图布局完成后滚动到底部
        if (PrefsUtil.getsaveShow(requireContext()) != null) {
            binding.scrollView.post(() -> {
                binding.scrollView.fullScroll(View.FOCUS_DOWN);
            });
            PrefsUtil.saveShow(requireActivity(), null);
        }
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

        binding.server.setOnClickListener(view -> {
            token = PrefsUtil.getToken(requireContext());
            if (token == null || token.isEmpty()) {
                Intent intent = new Intent(requireActivity(), LoginActivity.class);
                startActivity(intent);
                return;
            }
            if (myInfo.getEmail() == null || myInfo.getEmail().isEmpty()) return;
            Intent intent = new Intent(getActivity(), WebViewActivity.class);
            intent.putExtra("url", "https://service.upstart.fit/h5/#/pages/chat/chat-box?email=" + myInfo.getEmail() + "&code=Aa11111&chatIdx=0&time="  + new Date().getTime());
            startActivity(intent);
        });

        Common.transparentStatusBar(requireActivity());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            binding.scrollView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                @Override
                public void onScrollChange(View view, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    if (scrollY > 0) {
                        binding.topContent.setBackgroundResource(R.color.white);
                        binding.zh.setTextColor(getResources().getColor(R.color.colorPrimary));
                        binding.upStart.setImageResource(R.drawable.ic_logos_green);
                        binding.zhIcon.setImageResource(R.drawable.ic_invertedtriangle);
                    } else {
                        binding.topContent.setBackgroundResource(R.color.colorPrimary);
                        binding.zh.setTextColor(getResources().getColor(R.color.white));
                        binding.upStart.setImageResource(R.drawable.ic_logos_white);
                        binding.zhIcon.setImageResource(R.drawable.ic_invertedtriangle_white);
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
            if (ClickUtils.isFastClick(1000)) {
                return;
            }
            getIsEditUserInfo();
        });
        //点击订单详情
        binding.goLoanInfo.setOnClickListener(view -> {
            goLoanInfo();
        });

        // 修改这里：设置语言切换点击事件
        binding.zhBtn.setOnClickListener(view -> {
            showLanguagePopup(view);
        });

        // 加载保存的语言设置
        loadLanguageSetting();
        getUserMoney();

        if (PrefsUtil.getToken(requireContext()) != null && !PrefsUtil.getToken(requireContext()).isEmpty()) {
            getUserInfo();
            getRePayMoney();
            updateRegistrationId();
        }

        return binding.getRoot();
    }

    /***
     * 同步id
     */
    private void updateRegistrationId() {
        String registrationId = MTCorePrivatesApi.getRegistrationId(getContext());
        if (registrationId != null && !registrationId.isEmpty()) {
            apiService.updateRegistrationId(registrationId).enqueue(new Callback<ResultData<Object>>() {
                @Override
                public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                    System.out.println("responseaaaaa" + response);
                    if(Common.isValidReq(response)){

                    }
                }
                @Override
                public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                }
            });
        }
    }
    /**
     * 加载保存的语言设置
     */
    private void loadLanguageSetting() {
        SharedPreferences prefs = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        currentLanguage = prefs.getString(KEY_LANGUAGE, "اردو");
        binding.zh.setText(currentLanguage);
    }

    /**
     * 保存语言设置
     */
    private void saveLanguageSetting(String language) {
        SharedPreferences prefs = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_LANGUAGE, language);
        editor.apply();
    }

    /**
     * 显示语言选择弹窗
     */
    /**
     * 显示语言选择弹窗
     */
    private void showLanguagePopup(View anchorView) {
        // 如果已经显示，则关闭
        if (languagePopup != null && languagePopup.isShowing()) {
            languagePopup.dismiss();
            return;
        }

        // 加载弹窗布局
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View popupView = inflater.inflate(R.layout.layout_popup_language, null);

        // 设置弹窗宽度
        int popupWidth = 120; // dp
        float density = getResources().getDisplayMetrics().density;
        int widthInPx = (int) (popupWidth * density);

        // 创建 PopupWindow
        languagePopup = new PopupWindow(
                popupView,
                widthInPx,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );

        // 设置背景变暗
        setBackgroundAlpha(0.5f);
 
        // 设置点击外部关闭
        languagePopup.setOutsideTouchable(true);
        languagePopup.setFocusable(true);
        languagePopup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        // 设置关闭监听
        languagePopup.setOnDismissListener(() -> {
            setBackgroundAlpha(1.0f);
        });

        // 初始化弹窗内的视图和点击事件
        initPopupViews(popupView);

        // 获取 anchorView 的位置
        int[] location = new int[2];
        anchorView.getLocationOnScreen(location);

        // 计算位置：在 anchorView 下方，右边距20dp
        int rightMargin = (int) (1 * density); // 20dp 右边距
        int x = location[0] - widthInPx + anchorView.getWidth() - rightMargin;
        int y = location[1] + anchorView.getHeight() + 10;

        // 确保不超出屏幕左边
        if (x < 5) {
            x = 5; // 左边至少留10dp
        }

        // 显示在指定位置
        languagePopup.showAtLocation(anchorView, Gravity.NO_GRAVITY, x, y);
    }

    public void getUserInfo() {
        apiService.getInfo().enqueue(new Callback<ResultData<GetUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetUserInfoData>> call, Response<ResultData<GetUserInfoData>> response) {
                if (Common.isValidReq(response)) {
                    myInfo = response.body().getData();
                    MTPushPrivatesApi.setAlias(requireContext(), 1, myInfo.getId());
                    PrefsUtil.saveUserInfo(requireContext(), myInfo);
                }
            }

            @Override
            public void onFailure(Call<ResultData<GetUserInfoData>> call, Throwable t) {
            }
        });
    }

    /**
     * 初始化弹窗内的视图
     */
    private void initPopupViews(View popupView) {
        TextView layoutChinese = popupView.findViewById(R.id.layout_chinese);
        TextView layoutEnglish = popupView.findViewById(R.id.layout_english);
        TextView layoutUrdu = popupView.findViewById(R.id.layout_urdu);
        // 根据当前语言设置选中状态
        updateLanguageSelection(layoutChinese, layoutEnglish, layoutUrdu);

        // 中文选项点击
        layoutChinese.setVisibility(View.GONE);
//        layoutChinese.setOnClickListener(v -> {
//            currentLanguage = "中文";
//            binding.zh.setText("中文");
//            updateLanguageSelection(layoutChinese, layoutEnglish, layoutUrdu);
//            languagePopup.dismiss();
//
//            // 保存语言设置
//            saveLanguageSetting("中文");
//
//            // 切换语言
//            changeLanguage("zh");
//        });

        // 英文选项点击
        layoutEnglish.setOnClickListener(v -> {
            currentLanguage = "English";
            binding.zh.setText("English");
            updateLanguageSelection(layoutChinese, layoutEnglish, layoutUrdu);
            languagePopup.dismiss();

            // 保存语言设置
            saveLanguageSetting("English");

            // 切换语言
            changeLanguage("en");
        });

        // 乌尔都语选项点击
        layoutUrdu.setOnClickListener(v -> {
            currentLanguage = "اردو";
            binding.zh.setText("اردو");
            updateLanguageSelection(layoutChinese, layoutEnglish, layoutUrdu);
            languagePopup.dismiss();

            // 保存语言设置
            saveLanguageSetting("اردو");

            // 切换语言
            changeLanguage("ur");
        });
    }

    /**
     * 更新语言选中状态（使用红色文字表示选中）
     */
    private void updateLanguageSelection(TextView chinese, TextView english, TextView urdu) {
        // 先全部设为未选中
        chinese.setSelected(false);
        english.setSelected(false);
        urdu.setSelected(false);

        // 根据当前语言设置选中
        if (currentLanguage.equals("中文")) {
            chinese.setSelected(true);
        } else if (currentLanguage.equals("English")) {
            english.setSelected(true);
        } else if (currentLanguage.equals("اردو")) {
            urdu.setSelected(true);
        }
    }

    /**
     * 设置背景透明度
     */
    private void setBackgroundAlpha(float alpha) {
        Window window = requireActivity().getWindow();
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.alpha = alpha;
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setAttributes(lp);
    }

    /**
     * 切换应用语言
     */
    private void changeLanguage(String languageCode) {

        System.out.println("languageCode-------" + languageCode);

        // 保存语言设置到 SharedPreferences
        SharedPreferences prefs = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        String str = "ur";

        if (languageCode.equals("ur")) str = "اردو";
        if (languageCode.equals("en")) str = "English";
        if (languageCode.equals("zh")) str = "中文";

        prefs.edit().putString(KEY_LANGUAGE, str).apply();

//        Locale locale = new Locale(languageCode);
//        Locale.setDefault(locale);
//        Configuration config = new Configuration();

        AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(languageCode)
        );

//        requireActivity().getResources().updateConfiguration(config,
//                requireActivity().getResources().getDisplayMetrics());
//
//        requireActivity().recreate();
    }

    public void getRePayMoney() {
        apiService.getRePayMoney().enqueue(new Callback<ResultData<OrderListQo>>() {
            @Override
            public void onResponse(Call<ResultData<OrderListQo>> call, Response<ResultData<OrderListQo>> response) {
                if (Common.isValidReq(response)) {
                    if (response.body().getData() != null) {
                        OrderListQo data = response.body().getData();
                        orderId = data.getId();
                        binding.layoutEmpty.setVisibility(View.GONE);
                        binding.repaymentAmount.setText(String.valueOf(data.getAmountDue()));
                        binding.repaymentDate.setText(data.getRepayTime());
                        binding.layoutData.setVisibility(View.VISIBLE);

                        if (data.getStatus() == 7) {
                            binding.repaymentAmount.setTextColor(0xFFB40134);
                            binding.repaymentCuerrny.setTextColor(0xFFB40134);
                            binding.repaymentDate.setText(getString(R.string.overdue_text));
                            binding.repaymentDate.setTextColor(0xFFB40134);
                            binding.repaymentDatetext.setVisibility(View.GONE);
                        }
                    } else {
                        orderId = null;
                        binding.layoutEmpty.setVisibility(View.VISIBLE);
                        binding.layoutData.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onFailure(Call<ResultData<OrderListQo>> call, Throwable t) {
                System.out.println(getString(R.string.network_request_failed));
            }
        });
    }

    private void goLoanInfo() {
        if (orderId != null) {
            Intent intent = new Intent(getContext(), BillDetails.class);
            intent.putExtra("order_no", String.valueOf(orderId));
            startActivity(intent);
        }
    }

    public void getUserMoney() {
        apiService.userMoney().enqueue(new Callback<ResultData<UserMoneyData>>() {
            @Override
            public void onResponse(Call<ResultData<UserMoneyData>> call, Response<ResultData<UserMoneyData>> response) {
                if (Common.isValidReq(response)) {
                    binding.tvQuotaMoney.setText(String.valueOf(response.body().getData().getLimitAmount()));
                    status = response.body().getData().getStatus();
                    System.out.println("statusstatus" + status);
                    if (status == 0) {
                        binding.identity.setText(R.string.not_open);
                        binding.identity.setTextColor(0XFF016839);
                        binding.identity.setBackgroundResource(R.drawable.ic_home_nobtn);
                    } else if (status == 2) {
                        binding.identity.setText(R.string.loan_in_progress);
                        binding.identity.setTextColor(0XFF016839);
                        binding.identity.setBackgroundResource(R.drawable.ic_home_nobtn);
                    } else if (status == 3) {
                        binding.identity.setText(R.string.loan_status_lending);
                        binding.identity.setTextColor(0XFF016839);
                        binding.identity.setBackgroundResource(R.drawable.ic_home_nobtn);
                    } else {
                        binding.identity.setText(R.string.apply_loan);
                        binding.identity.setTextColor(0XFFFFFFFF);
                        binding.identity.setBackgroundResource(R.drawable.detailsbutton);
                    }
                    binding.identity.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<ResultData<UserMoneyData>> call, Throwable t) {
                System.out.println(getString(R.string.network_request_failed));
            }
        });
        if (binding != null && binding.tvQuotaMoney.getText().toString().trim().isEmpty()) {
            binding.tvQuotaMoney.setText("");
        }
    }

    public void getIsEditUserInfo() {
        token = PrefsUtil.getToken(requireContext());

        if (token == null || token.isEmpty()) {
            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            startActivity(intent);
            return;
        }
        apiService.getIsEditUserInfo().enqueue(new Callback<ResultData<GetIsEditUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetIsEditUserInfoData>> call, Response<ResultData<GetIsEditUserInfoData>> response) {
                if (Common.isValidReq(response)) {
                    if (status != 1) return;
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
                MyToast.showCustom(requireContext(), getString(R.string.network_timeout));
            }
        });
    }

    //    void checkUpdates() {
//        int code = Common.getVersionCode(requireContext());
//        apiService.checkUpdates(code, AppConfig.APP_ID)
//                .enqueue(new Callback<ResultData<VersionData>>() {
//                    @Override
//                    public void onResponse(Call<ResultData<VersionData>> call,
//                                           Response<ResultData<VersionData>> response) {
//                        if (!isAdded()) return;
//                        if (Common.isValidReq(response)) {
//                            VersionData versionData = response.body().getData();
//                            if (versionData == null || !versionData.getNeedUpdate()) {
//                                return;
//                            }
//                            boolean forceUpdate = versionData.getForceUpdate();
//                            String url = versionData.getDownloadUrl();
//                            String note = versionData.getReleaseNote();
//
//                            AlertDialog.Builder builder =
//                                    new AlertDialog.Builder(requireContext());
//
//                            builder.setTitle("发现新版本 " + versionData.getLatestVersionName());
//
//                            if (note == null || note.isEmpty()) {
//                                note = "发现新版本，请及时更新";
//                            }
//
//                            note = note.replace("\\n", "\n");
//                            builder.setMessage(note);
//
//                            builder.setPositiveButton("立即更新", (dialog, which) -> {
//                                try {
//                                    Intent intent = new Intent(Intent.ACTION_VIEW);
//                                    intent.setData(Uri.parse(url));
//                                    startActivity(intent);
//                                } catch (Exception e) {
//                                    MyToast.showCustom(requireContext(),"无法打开下载链接");
//                                }
//                            });
//
//                            if (!forceUpdate) {
//                                builder.setNegativeButton("暂不更新",
//                                        (dialog, which) -> dialog.dismiss());
//                            }
//
//                            builder.setCancelable(!forceUpdate);
//
//                            AlertDialog dialog = builder.create();
//
//                            dialog.setOnKeyListener((d, keyCode, event) -> {
//
//                                if (forceUpdate && keyCode == KeyEvent.KEYCODE_BACK) {
//                                    return true;
//                                }
//
//                                return false;
//                            });
//                            dialog.show();
//                            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
//                                    .setTextColor(ContextCompat.getColor(
//                                            requireContext(), R.color.black));
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<ResultData<VersionData>> call, Throwable t) {
//
//                    }
//                });
//    }
    public void checkUpdates() {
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

                            // 创建自定义 Dialog
                            Dialog dialog = new Dialog(requireContext());
                            dialog.setContentView(R.layout.activity_updated_version);

                            // 获取控件
                            TextView textView = dialog.findViewById(R.id.text);
                            Button btnUpdate = dialog.findViewById(R.id.go_return);

                            // 设置更新内容
                            if (note == null || note.isEmpty()) {
                                note = getString(R.string.update_default_message);
                            }
                            note = note.replace("\\n", "\n");
                            textView.setText(note);

                            // 设置 Dialog 标题（可选，如果布局中有标题控件）
                            TextView titleView = dialog.findViewById(R.id.title);
                            if (titleView != null) {
                                titleView.setText(versionData.getLatestVersionName());
                            }

                            // 设置窗口属性
                            if (dialog.getWindow() != null) {
                                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                                WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
                                params.width = dpToPx(300);
                                params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                                params.gravity = Gravity.CENTER;
                                dialog.getWindow().setAttributes(params);
                            }

                            // 设置更新按钮点击事件
                            btnUpdate.setOnClickListener(v -> {
                                try {
                                    Intent intent = new Intent(Intent.ACTION_VIEW);
                                    intent.setData(Uri.parse(url));
                                    startActivity(intent);
                                    dialog.dismiss();
                                } catch (Exception e) {
                                    MyToast.showCustom(requireContext(), getString(R.string.cannot_open_link));
                                }
                            });

                            // 设置取消按钮（如果布局中有）
                            // Button btnCancel = dialog.findViewById(R.id.btn_cancel);
                            // if (btnCancel != null) {
                            //     btnCancel.setOnClickListener(v -> {
                            //         if (!forceUpdate) {
                            //             dialog.dismiss();
                            //         }
                            //     });
                            // }

                            // 设置对话框属性
                            dialog.setCancelable(!forceUpdate);

                            // 设置返回键监听
                            dialog.setOnKeyListener((d, keyCode, event) -> {
                                if (forceUpdate && keyCode == KeyEvent.KEYCODE_BACK) {
                                    return true;
                                }
                                return false;
                            });

                            // 显示对话框
                            dialog.show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResultData<VersionData>> call, Throwable t) {
                        // 失败处理
                    }
                });
    }

    /**
     * dp 转 px
     */
    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (dp * density);
    }
}