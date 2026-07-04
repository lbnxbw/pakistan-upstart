package com.pakistan.loan.pages.tabbar;

import static androidx.core.content.ContentProviderCompat.requireContext;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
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
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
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
import com.pakistan.loan.model.VersionData;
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
import retrofit2.Retrofit;

public class TabBar extends BaseActivity {

    private long lastBackTime = 0;
    private LinearLayout tabHome, tabOrder, tabMy;
    private ImageView iconHome, iconOrder, iconMy;
    private TextView textHome, textOrder, textMy;
    private Fragment activeFragment;
    private Fragment homeFragment, orderFragment, myFragment;

    private ProgressDialog progressDialog;

    @Override
    protected void onRestart() {
        super.onRestart();
        // 回到前台时检查更新
        checkUpdates();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setDefaultLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tab_bar);

        initGlobalNotification();

        initViews();
        initFragments();
        initTabClick();
        selectTab(R.id.tab_home);

        // 延迟检查更新，避免影响启动速度
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            checkUpdates();
        }, 2000);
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
    }

    public void initFragments() {
        homeFragment = new HomeFragment();
        orderFragment = new OrderFragment();
        myFragment = new MyFragment();

        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.add(R.id.container, homeFragment);
        ft.add(R.id.container, orderFragment).hide(orderFragment);
        ft.add(R.id.container, myFragment).hide(myFragment);
        ft.commit();

        activeFragment = homeFragment;
    }

    private void initTabClick() {
        tabHome.setOnClickListener(v -> selectTab(R.id.tab_home));
        tabOrder.setOnClickListener(v -> selectTab(R.id.tab_order));
        tabMy.setOnClickListener(v -> selectTab(R.id.tab_my));
    }

    @SuppressLint("ResourceAsColor")
    public void selectTab(int tabId) {
        Fragment target = null;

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
            if(PrefsUtil.getToken(this) != null && !PrefsUtil.getToken(this).isEmpty()){
                ((HomeFragment) homeFragment).getUserInfo();
                ((HomeFragment) homeFragment).getRePayMoney();
            }
        } else if (tabId == R.id.tab_order) {
            iconOrder.setImageResource(R.drawable.ic_dd1);
            textOrder.setTextColor(Color.parseColor("#FF016839"));
            textOrder.setTypeface(Typeface.DEFAULT_BOLD);
            iconOrder.animate().scaleX(x).scaleY(y).translationY(top).setDuration(150).start();
            if(PrefsUtil.getToken(this) != null && !PrefsUtil.getToken(this).isEmpty()){
                ((OrderFragment) orderFragment).getOrderList();
            }
        } else if (tabId == R.id.tab_my) {
            iconMy.setImageResource(R.drawable.ic_wd1);
            textMy.setTextColor(Color.parseColor("#FF016839"));
            textMy.setTypeface(Typeface.DEFAULT_BOLD);
            iconMy.animate().scaleX(x).scaleY(y).translationY(top).setDuration(150).start();
            if(PrefsUtil.getToken(this) != null && !PrefsUtil.getToken(this).isEmpty()){
                ((MyFragment) myFragment).onload();
            }
        }
    }

    /**
     * 检查更新
     */
    public void checkUpdates() {
        int code = Common.getVersionCode(this);

        apiService.checkUpdates(code, AppConfig.APP_ID)
                .enqueue(new Callback<ResultData<VersionData>>() {

                    @Override
                    public void onResponse(retrofit2.Call<ResultData<VersionData>> call, retrofit2.Response<ResultData<VersionData>> response) {
                        // 1. 检查响应是否成功
                        if (!response.isSuccessful()) {
                            return;
                        }

                        // 2. 检查 body 是否存在
                        if (response.body() == null) {
                            return;
                        }

                        // 3. 检查业务状态码
                        if (!Common.isValidReq(response)) {
                            return;
                        }

                        VersionData versionData = response.body().getData();

                        // 4. 检查是否需要更新
                        if (versionData == null || !versionData.getNeedUpdate()) {
                            return;
                        }

                        // 5. 显示更新弹窗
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

    /**
     * 显示更新弹窗
     */
    private void showUpdateDialog(boolean forceUpdate, String downloadUrl, String note, String versionName) {
        if (isFinishing() || isDestroyed()) {
            return;
        }

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.activity_updated_version);

        TextView textView = dialog.findViewById(R.id.text);
        Button btnUpdate = dialog.findViewById(R.id.go_return);
        TextView titleView = dialog.findViewById(R.id.title);

        if (titleView != null) {
            titleView.setText(getString(R.string.update_found_title) + versionName);
        }

        if (note == null || note.isEmpty()) {
            note = getString(R.string.update_default_message);
        }
        note = note.replace("\\n", "\n");
        textView.setText(note);

        // 设置窗口属性
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.width = Common.dp2px(this, 300);
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            dialog.getWindow().setAttributes(params);
        }

        btnUpdate.setOnClickListener(v -> {
            dialog.dismiss();
            // 检查安装权限
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (!getPackageManager().canRequestPackageInstalls()) {
                    requestInstallPermission();
                    return;
                }
            }
            // 下载并安装
            downloadAndInstallApk(downloadUrl);
        });

        dialog.setCancelable(!forceUpdate);
        dialog.setOnKeyListener((d, keyCode, event) -> {
            if (forceUpdate && keyCode == KeyEvent.KEYCODE_BACK) {
                return true;
            }
            return false;
        });

        if (!isFinishing() && !isDestroyed()) {
            dialog.show();
        }
    }

    /**
     * 引导用户开启安装未知应用权限
     */
    private void requestInstallPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, 100);
        }
    }

    /**
     * 下载 APK 并安装
     */
    private void downloadAndInstallApk(String downloadUrl) {
        progressDialog = new ProgressDialog(this);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.setTitle(getString(R.string.are_downloadings));
        progressDialog.setMessage(getString(R.string.please_wait));
        progressDialog.setProgress(0);
        progressDialog.setMax(100);
        progressDialog.setCancelable(false);
        progressDialog.show();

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
                    if (progressDialog != null && progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                    MyToast.showCustom(TabBar.this, getString(R.string.download_failed) + e.getMessage());
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    runOnUiThread(() -> {
                        if (progressDialog != null && progressDialog.isShowing()) {
                            progressDialog.dismiss();
                        }
                        MyToast.showCustom(TabBar.this, getString(R.string.download_failed));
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
                            if (progressDialog != null) {
                                progressDialog.setProgress(progress);
                            }
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        if (progressDialog != null && progressDialog.isShowing()) {
                            progressDialog.dismiss();
                        }
                    });
                    return;
                }

                runOnUiThread(() -> {
                    if (progressDialog != null && progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                    installApk(apkFile);
                });
            }
        });
    }

    /**
     * 安装 APK
     */
    private void installApk(File apkFile) {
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
                    MyToast.showCustom(this, getString(R.string.installation_permission_app));
                }
            }
        }
    }


    private void setDefaultLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
        String savedLanguage = prefs.getString("language", null);

        // 默认设置为英语
        String defaultLanguageCode = "en";
        AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(defaultLanguageCode)
        );
        // 保存默认设置
        prefs.edit().putString("language", "English").apply();

//        if (savedLanguage == null) {
//            if (AppConfig.APP_ID == 1000001) {
//                // 用户第一次打开应用，默认设置为乌尔都语
//                String defaultLanguageCode = "ur";
//                AppCompatDelegate.setApplicationLocales(
//                        LocaleListCompat.forLanguageTags(defaultLanguageCode)
//                );
//                // 保存默认设置
//                prefs.edit().putString("language", "اردو").apply();
//            } else if (AppConfig.APP_ID == 1000002) {
//                // 默认设置为英语
//                String defaultLanguageCode = "en";
//                AppCompatDelegate.setApplicationLocales(
//                        LocaleListCompat.forLanguageTags(defaultLanguageCode)
//                );
//                // 保存默认设置
//                prefs.edit().putString("language", "English").apply();
//            } else {
//                // 默认设置为英语
//                String defaultLanguageCode = "en";
//                AppCompatDelegate.setApplicationLocales(
//                        LocaleListCompat.forLanguageTags(defaultLanguageCode)
//                );
//                // 保存默认设置
//                prefs.edit().putString("language", "English").apply();
//            }
//        } else {
//            // 用户之前选择过语言，恢复该语言
//            String languageCode = "ur";
//            if (savedLanguage.equals("中文")) languageCode = "zh";
//            else if (savedLanguage.equals("English")) languageCode = "en";
//            else languageCode = "ur";
//
//            AppCompatDelegate.setApplicationLocales(
//                    LocaleListCompat.forLanguageTags(languageCode)
//            );
//        }
    }
    @Override
    public void onBackPressed() {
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