package com.pakistan.loan.pages.tabbar;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.os.LocaleListCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.base.BaseActivity;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.model.CalcutorQo;
import com.pakistan.loan.model.VersionData;
import com.pakistan.loan.pages.calhome.CalhomeFragment;
import com.pakistan.loan.pages.calresult.CalresultFragment;
import com.pakistan.loan.pages.home.HomeFragment;
import com.pakistan.loan.pages.my.MyFragment;
import com.pakistan.loan.pages.order.OrderFragment;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Callback;

public class TabBar extends BaseActivity {

    private long lastBackTime = 0;
    private LinearLayout tabHome, tabOrder, tabMy;
    private ImageView iconHome, iconOrder, iconMy;
    private TextView textHome, textOrder, textMy;
    private Fragment activeFragment;
    private Fragment homeFragment, orderFragment, myFragment;

    // ==================== 新增：计算器模式 Fragment ====================
    private Fragment calHomeFragment, calResultFragment;
    private LinearLayout tabCalHome, tabCalResult;
    private ImageView iconCalHome, iconCalResult;
    private TextView textCalHome, textCalResult;

    // ==================== 新增：type 参数 ====================
    private int type = 0;

    // ✅ Dialog 管理
    private Dialog updateDialog;
    private ProgressDialog progressDialog;

    // ✅ 标志位
    private boolean isActivityDestroyed = false;

    @Override
    protected void onRestart() {
        super.onRestart();
        // ✅ 检查 Activity 状态
        if (!isActivityDestroyed && !isFinishing()) {
            checkUpdates();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setDefaultLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tab_bar);

        // ==================== 新增：获取 type 参数 ====================
        getDisplayPermission();
    }
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (v != null && (v instanceof EditText)) {
                int[] location = new int[2];
                v.getLocationOnScreen(location);
                int x = location[0], y = location[1];
                if (!(ev.getRawX() > x && ev.getRawX() < x + v.getWidth()
                        && ev.getRawY() > y && ev.getRawY() < y + v.getHeight())) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    v.clearFocus();
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }
    private void  getDisplayPermission() {
        apiService.getDisplayPermission().enqueue(new Callback<ResultData<CalcutorQo>>() {
            @Override
            public void onResponse(retrofit2.Call<ResultData<CalcutorQo>> call, retrofit2.Response<ResultData<CalcutorQo>> response) {
                if (Common.isValidReq(response)) {
                    if (response.body() != null) {
                        System.out.println("xxx===2222" + response.body().getData());
                        if (response.body().getData().getDisplayPermission() == 1) {
                            System.out.println("xxx===2222" + response.body().getData());
                            type = getIntent().getIntExtra("type", 1);
                        } else {
                            type = 0;
                        }
                    }
                } else {
                    type = 0;
                }

                // ✅ 重置标志位
                isActivityDestroyed = false;
                initGlobalNotification();

                initViews();
                initFragments();
                initTabClick();

                // ==================== 新增：根据 type 切换模式 ====================
                boolean showResult = getIntent().getBooleanExtra("show_result", false);
                if (type == 1) {
                    showCalculatorMode();
                    if (showResult) {
                        selectTab(R.id.tab_cal_result);
                    }
                } else {
                    showDefaultMode();
                }

                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (!isActivityDestroyed && !isFinishing()) {
                        checkUpdates();
                    }
                }, 2000);
            }

            @Override
            public void onFailure(retrofit2.Call<ResultData<CalcutorQo>> call, Throwable t) {
                isActivityDestroyed = false;
                initGlobalNotification();
                initViews();
                initFragments();
                initTabClick();

                // 默认使用 type = 0（默认模式）
                type = 0;
                showDefaultMode();

                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (!isActivityDestroyed && !isFinishing()) {
                        checkUpdates();
                    }
                }, 2000);
            }
        });
    }
    private void initViews() {
        tabHome = findViewById(R.id.tab_home);
        tabOrder = findViewById(R.id.tab_order);
        tabMy = findViewById(R.id.tab_my);

        iconHome = findViewById(R.id.icon_home);
        iconOrder = findViewById(R.id.icon_order);
        iconMy = findViewById(R.id.icon_my);

        textHome = findViewById(R.id.text_home);
        textOrder = findViewById(R.id.text_order);
        textMy = findViewById(R.id.text_my);

        // ==================== 新增：初始化计算器模式的 Tab ====================
        tabCalHome = findViewById(R.id.tab_cal_home);
        tabCalResult = findViewById(R.id.tab_cal_result);

        iconCalHome = findViewById(R.id.icon_cal_home);
        iconCalResult = findViewById(R.id.icon_cal_result);

        textCalHome = findViewById(R.id.text_cal_home);
        textCalResult = findViewById(R.id.text_cal_result);
    }

    public void initFragments() {
        homeFragment = new HomeFragment();
        orderFragment = new OrderFragment();
        myFragment = new MyFragment();

        // ==================== 新增：初始化计算器 Fragment ====================
        calHomeFragment = new CalhomeFragment();
        calResultFragment = new CalresultFragment();

        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.add(R.id.container, homeFragment);
        ft.add(R.id.container, orderFragment).hide(orderFragment);
        ft.add(R.id.container, myFragment).hide(myFragment);

        // ==================== 新增：添加计算器 Fragment ====================
        ft.add(R.id.container, calHomeFragment).hide(calHomeFragment);
        ft.add(R.id.container, calResultFragment).hide(calResultFragment);

        ft.commit();

        activeFragment = homeFragment;
    }
    public void switchToResultFragment() {
        // 获取当前 Fragment
        selectTab(R.id.tab_cal_result);
    }
    private void initTabClick() {
        tabHome.setOnClickListener(v -> {
            if (type == 0) selectTab(R.id.tab_home);
        });
        tabOrder.setOnClickListener(v -> {
            if (type == 0) selectTab(R.id.tab_order);
        });
        tabMy.setOnClickListener(v -> {
            if (type == 0) selectTab(R.id.tab_my);
        });

        // ==================== 新增：计算器模式点击事件 ====================
        tabCalHome.setOnClickListener(v -> {
            if (type == 1) selectTab(R.id.tab_cal_home);
        });
        tabCalResult.setOnClickListener(v -> {
            if (type == 1) selectTab(R.id.tab_cal_result);
        });
    }

    // ==================== 新增：显示默认模式 ====================
    private void showDefaultMode() {
        tabHome.setVisibility(View.VISIBLE);
        tabOrder.setVisibility(View.VISIBLE);
        tabMy.setVisibility(View.VISIBLE);

        tabCalHome.setVisibility(View.GONE);
        tabCalResult.setVisibility(View.GONE);

        selectTab(R.id.tab_home);
    }

    // ==================== 新增：显示计算器模式 ====================
    private void showCalculatorMode() {
        tabHome.setVisibility(View.GONE);
        tabOrder.setVisibility(View.GONE);
        tabMy.setVisibility(View.GONE);

        tabCalHome.setVisibility(View.VISIBLE);
        tabCalResult.setVisibility(View.VISIBLE);

        selectTab(R.id.tab_cal_home);
    }

    // ==================== Dialog 安全管理 ====================

    /**
     * ✅ 安全显示 Dialog
     */
    private void showDialogSafely(Dialog dialog) {
        if (isActivityDestroyed || isFinishing() || isDestroyed()) {
            System.out.println("====Activity 已销毁，跳过显示 Dialog");
            return;
        }

        if (dialog != null && !dialog.isShowing()) {
            try {
                dialog.show();
            } catch (WindowManager.BadTokenException e) {
                System.out.println("====显示 Dialog 异常: " + e.getMessage());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * ✅ 安全关闭 Dialog
     */
    private void dismissDialogSafely(Dialog dialog) {
        if (dialog == null) {
            return;
        }

        if (!dialog.isShowing()) {
            return;
        }

        try {
            if (!isActivityDestroyed && !isFinishing() && !isDestroyed()) {
                dialog.dismiss();
            } else {
                System.out.println("====Activity 已销毁，跳过 dismiss");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("====Dialog dismiss 异常: " + e.getMessage());
        } catch (WindowManager.BadTokenException e) {
            System.out.println("====Dialog dismiss BadTokenException: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * ✅ 关闭更新 Dialog
     */
    private void dismissUpdateDialog() {
        dismissDialogSafely(updateDialog);
        updateDialog = null;
    }

    /**
     * ✅ 关闭进度 Dialog
     */
    private void dismissProgressDialog() {
        if (progressDialog == null) {
            return;
        }

        if (progressDialog.isShowing()) {
            try {
                if (!isActivityDestroyed && !isFinishing() && !isDestroyed()) {
                    progressDialog.dismiss();
                }
            } catch (IllegalArgumentException e) {
                System.out.println("====ProgressDialog dismiss 异常: " + e.getMessage());
            } catch (WindowManager.BadTokenException e) {
                System.out.println("====ProgressDialog BadTokenException: " + e.getMessage());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        progressDialog = null;
    }

    /**
     * ✅ 关闭所有 Dialog
     */
    private void dismissAllDialogs() {
        dismissUpdateDialog();
        dismissProgressDialog();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isActivityDestroyed = true;
        dismissAllDialogs();
    }

    // ==================== 原业务逻辑 ====================

    @SuppressLint("ResourceAsColor")
    public void selectTab(int tabId) {
        Fragment target = null;

        if (type == 0) {
            // ==================== 默认模式 ====================
            if (tabId == R.id.tab_home) {
                target = homeFragment;
            } else if (tabId == R.id.tab_order) {
                target = orderFragment;
            } else if (tabId == R.id.tab_my) {
                target = myFragment;
            }

            if (target != null && target != activeFragment) {
                getSupportFragmentManager().beginTransaction()
                        .hide(activeFragment)
                        .show(target)
                        .commitAllowingStateLoss();
                activeFragment = target;
            }

            resetAllTabs();

            float x = 2.5f;
            float y = 2.5f;
            float top = -40f;

            if (tabId == R.id.tab_home) {
                iconHome.setImageResource(R.drawable.ic_sy1);
                textHome.setTextColor(Color.parseColor("#FF016839"));
                textHome.setTypeface(Typeface.DEFAULT_BOLD);
                iconHome.animate().scaleX(x).scaleY(y).translationY(top).setDuration(150).start();
                ((HomeFragment) homeFragment).getUserMoney();
                if (PrefsUtil.getToken(this) != null && !PrefsUtil.getToken(this).isEmpty()) {
                    ((HomeFragment) homeFragment).getUserInfo();
                    ((HomeFragment) homeFragment).getRePayMoney();
                }
            } else if (tabId == R.id.tab_order) {
                iconOrder.setImageResource(R.drawable.ic_dd1);
                textOrder.setTextColor(Color.parseColor("#FF016839"));
                textOrder.setTypeface(Typeface.DEFAULT_BOLD);
                iconOrder.animate().scaleX(x).scaleY(y).translationY(top).setDuration(150).start();
                if (PrefsUtil.getToken(this) != null && !PrefsUtil.getToken(this).isEmpty()) {
                    ((OrderFragment) orderFragment).getOrderList();
                }
            } else if (tabId == R.id.tab_my) {
                iconMy.setImageResource(R.drawable.ic_wd1);
                textMy.setTextColor(Color.parseColor("#FF016839"));
                textMy.setTypeface(Typeface.DEFAULT_BOLD);
                iconMy.animate().scaleX(x).scaleY(y).translationY(top).setDuration(150).start();
                if (PrefsUtil.getToken(this) != null && !PrefsUtil.getToken(this).isEmpty()) {
                    ((MyFragment) myFragment).onload();
                }
            }

        } else {
            // ==================== 计算器模式 ====================
            if (tabId == R.id.tab_cal_home) {
                target = calHomeFragment;
            } else if (tabId == R.id.tab_cal_result) {
                target = calResultFragment;
            }

            if (target != null && target != activeFragment) {
                getSupportFragmentManager().beginTransaction()
                        .hide(activeFragment)
                        .show(target)
                        .commitAllowingStateLoss();
                activeFragment = target;
            }

            resetCalTabs();

            float x = 2.5f;
            float y = 2.5f;
            float top = -40f;

            if (tabId == R.id.tab_cal_home) {
                iconCalHome.setImageResource(R.drawable.ic_sy1);
                textCalHome.setTextColor(Color.parseColor("#FF016839"));
                textCalHome.setTypeface(Typeface.DEFAULT_BOLD);
                iconCalHome.animate().scaleX(x).scaleY(y).translationY(top).setDuration(150).start();
            } else if (tabId == R.id.tab_cal_result) {
                iconCalResult.setImageResource(R.drawable.ic_jsq1);
                textCalResult.setTextColor(Color.parseColor("#FF016839"));
                textCalResult.setTypeface(Typeface.DEFAULT_BOLD);
                iconCalResult.animate().scaleX(x).scaleY(y).translationY(top).setDuration(150).start();
            }
        }
    }

    // ==================== 新增：重置计算器模式 Tab ====================
    @SuppressLint("ResourceAsColor")
    private void resetCalTabs() {
        textCalHome.setTextColor(ContextCompat.getColor(this, R.color.gray));
        textCalResult.setTextColor(ContextCompat.getColor(this, R.color.gray));

        textCalHome.setTypeface(Typeface.DEFAULT);
        textCalResult.setTypeface(Typeface.DEFAULT);

        iconCalHome.setImageResource(R.drawable.ic_sy0);
        iconCalResult.setImageResource(R.drawable.ic_jsq0);

        iconCalHome.animate().scaleX(1).scaleY(1).translationY(0).setDuration(150).start();
        iconCalResult.animate().scaleX(1).scaleY(1).translationY(0).setDuration(150).start();
    }

    // ==================== 跳转方法 ====================
    public static void start(Context context, int type) {
        Intent intent = new Intent(context, TabBar.class);
        intent.putExtra("type", type);
        context.startActivity(intent);
    }

    // ==================== 更新相关（你的原有代码） ====================

    public void checkUpdates() {
        // ✅ 检查 Activity 状态
        if (isActivityDestroyed || isFinishing() || isDestroyed()) {
            System.out.println("====checkUpdates: Activity 已销毁，跳过");
            return;
        }

        int code = Common.getVersionCode(this);

        apiService.checkUpdates(code, AppConfig.APP_ID)
                .enqueue(new Callback<ResultData<VersionData>>() {

                    @Override
                    public void onResponse(retrofit2.Call<ResultData<VersionData>> call, retrofit2.Response<ResultData<VersionData>> response) {
                        // ✅ 检查 Activity 状态
                        if (isActivityDestroyed || isFinishing() || isDestroyed()) {
                            System.out.println("====onResponse: Activity 已销毁，忽略回调");
                            return;
                        }

                        if (!response.isSuccessful()) {
                            return;
                        }

                        if (response.body() == null) {
                            return;
                        }

                        if (!Common.isValidReq(response)) {
                            return;
                        }

                        VersionData versionData = response.body().getData();

                        if (versionData == null || !versionData.getNeedUpdate()) {
                            return;
                        }

                        showUpdateDialog(
                                versionData.getForceUpdate(),
                                versionData.getDownloadUrl(),
                                versionData.getReleaseNote(),
                                versionData.getLatestVersionName()
                        );
                    }

                    @Override
                    public void onFailure(retrofit2.Call<ResultData<VersionData>> call, Throwable t) {
                        t.printStackTrace();
                    }
                });
    }

    private void showUpdateDialog(boolean forceUpdate, String downloadUrl, String note, String versionName) {
        // ✅ 检查 Activity 状态
        if (isActivityDestroyed || isFinishing() || isDestroyed()) {
            System.out.println("====showUpdateDialog: Activity 已销毁，跳过");
            return;
        }

        // ✅ 关闭之前的更新 Dialog
        dismissUpdateDialog();

        updateDialog = new Dialog(this);
        updateDialog.setContentView(R.layout.activity_updated_version);

        TextView textView = updateDialog.findViewById(R.id.text);
        Button btnUpdate = updateDialog.findViewById(R.id.go_return);
        TextView titleView = updateDialog.findViewById(R.id.title);

        if (titleView != null) {
            titleView.setText(getString(R.string.update_found_title) + versionName);
        }

        if (note == null || note.isEmpty()) {
            note = getString(R.string.update_default_message);
        }
        note = note.replace("\\n", "\n");
        textView.setText(note);

        if (updateDialog.getWindow() != null) {
            updateDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = updateDialog.getWindow().getAttributes();
            params.width = Common.dp2px(this, 300);
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            updateDialog.getWindow().setAttributes(params);
        }

        btnUpdate.setOnClickListener(v -> {
            // ✅ 点击更新按钮时先关闭 Dialog
            dismissUpdateDialog();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (!getPackageManager().canRequestPackageInstalls()) {
                    requestInstallPermission();
                    return;
                }
            }
            downloadAndInstallApk(downloadUrl);
        });

        updateDialog.setCancelable(!forceUpdate);
        updateDialog.setOnKeyListener((d, keyCode, event) -> {
            if (forceUpdate && keyCode == KeyEvent.KEYCODE_BACK) {
                return true;
            }
            return false;
        });

        // ✅ 安全显示
        showDialogSafely(updateDialog);
    }

    private void requestInstallPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, 100);
        }
    }

    private void downloadAndInstallApk(String downloadUrl) {
        // ✅ 检查 Activity 状态
        if (isActivityDestroyed || isFinishing() || isDestroyed()) {
            System.out.println("====downloadAndInstallApk: Activity 已销毁，跳过");
            return;
        }

        // ✅ 关闭之前的进度 Dialog
        dismissProgressDialog();

        progressDialog = new ProgressDialog(this);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.setTitle(getString(R.string.are_downloadings));
        progressDialog.setMessage(getString(R.string.please_wait));
        progressDialog.setProgress(0);
        progressDialog.setMax(100);
        progressDialog.setCancelable(false);

        // ✅ 安全显示
        showDialogSafely(progressDialog);

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();

        Request request = new Request.Builder()
                .url(downloadUrl)
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    // ✅ 安全关闭进度 Dialog
                    dismissProgressDialog();

                    if (!isActivityDestroyed && !isFinishing() && !isDestroyed()) {
                        MyToast.showCustom(TabBar.this, getString(R.string.download_failed) + e.getMessage());
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    runOnUiThread(() -> {
                        dismissProgressDialog();
                        if (!isActivityDestroyed && !isFinishing() && !isDestroyed()) {
                            MyToast.showCustom(TabBar.this, getString(R.string.download_failed));
                        }
                    });
                    return;
                }

                String fileName = "app_update_" + System.currentTimeMillis() + ".apk";
                File apkFile = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName);

                try (InputStream inputStream = response.body().byteStream();
                     FileOutputStream fos = new FileOutputStream(apkFile)) {

                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    long totalBytes = response.body().contentLength();
                    long downloaded = 0;

                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesRead);
                        downloaded += bytesRead;

                        int progress = (int) (downloaded * 100 / totalBytes);
                        runOnUiThread(() -> {
                            // ✅ 检查 Dialog 状态
                            if (progressDialog != null && progressDialog.isShowing() && !isActivityDestroyed) {
                                progressDialog.setProgress(progress);
                            }
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        dismissProgressDialog();
                    });
                    return;
                }

                runOnUiThread(() -> {
                    // ✅ 安全关闭进度 Dialog
                    dismissProgressDialog();

                    if (!isActivityDestroyed && !isFinishing() && !isDestroyed()) {
                        installApk(apkFile);
                    }
                });
            }
        });
    }

    private void installApk(File apkFile) {
        // ✅ 检查 Activity 状态
        if (isActivityDestroyed || isFinishing() || isDestroyed()) {
            return;
        }

        if (!apkFile.exists()) {
            MyToast.showCustom(this, getString(R.string.file_not_found));
            return;
        }

        Intent intent = new Intent(Intent.ACTION_VIEW);
        Uri apkUri;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            apkUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", apkFile);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } else {
            apkUri = Uri.fromFile(apkFile);
        }

        intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            startActivity(intent);
        } catch (Exception e) {
            MyToast.showCustom(this, getString(R.string.cannot_install_app) + e.getMessage());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (getPackageManager().canRequestPackageInstalls()) {
                    checkUpdates();
                } else {
                    if (!isActivityDestroyed && !isFinishing()) {
                        MyToast.showCustom(this, getString(R.string.installation_permission_app));
                    }
                }
            }
        }
    }

    private void setDefaultLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
        String savedLanguage = prefs.getString("language", null);

        String defaultLanguageCode = "en";
        AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(defaultLanguageCode)
        );
        prefs.edit().putString("language", "English").apply();
    }

    @Override
    public void onBackPressed() {
        if (type == 1) {
            return;
        }
        if (activeFragment != homeFragment) {
            getSupportFragmentManager().beginTransaction()
                    .hide(activeFragment)
                    .show(homeFragment)
                    .commitAllowingStateLoss();
            selectTab(R.id.tab_home);
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastBackTime < 2000) {
            finishAffinity();
        } else {
            lastBackTime = now;
            MyToast.showCustomBottom(this, getString(R.string.press_again_to_exit));
        }
    }

    @SuppressLint("ResourceAsColor")
    private void resetAllTabs() {
        textHome.setTextColor(ContextCompat.getColor(this, R.color.gray));
        textOrder.setTextColor(ContextCompat.getColor(this, R.color.gray));
        textMy.setTextColor(ContextCompat.getColor(this, R.color.gray));

        textHome.setTypeface(Typeface.DEFAULT);
        textOrder.setTypeface(Typeface.DEFAULT);
        textMy.setTypeface(Typeface.DEFAULT);

        iconHome.setImageResource(R.drawable.ic_sy0);
        iconOrder.setImageResource(R.drawable.ic_dd0);
        iconMy.setImageResource(R.drawable.ic_wd0);

        iconHome.animate().scaleX(1).scaleY(1).translationY(0).setDuration(150).start();
        iconOrder.animate().scaleX(1).scaleY(1).translationY(0).setDuration(150).start();
        iconMy.animate().scaleX(1).scaleY(1).translationY(0).setDuration(150).start();
    }
}