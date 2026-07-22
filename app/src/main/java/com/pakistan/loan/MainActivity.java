package com.pakistan.loan;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import com.fm.openinstall.OpenInstall;
import com.fm.openinstall.listener.AppInstallListener;
import com.fm.openinstall.model.AppData;
import com.fm.openinstall.model.Error;

import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import com.google.gson.Gson;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.api.RetrofitClient;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.model.OpeninStallQo;
import com.pakistan.loan.model.VersionData;
import com.pakistan.loan.model.openTheAppQo;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.pages.tabbar.TabBar;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.tencent.bugly.crashreport.CrashReport;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainApplication";
    private Boolean openshow = false;

    // ✅ 添加 Dialog 管理
    private Dialog updateDialog;  // 更新弹窗
    private Dialog currentDialog; // 当前显示的 Dialog

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RetrofitClient.createService(this);
        startActivity(new Intent(this, TabBar.class));

        // ======================================================================================================================================
        // ======================================================================================================================================
//        System.out.println("===openinstall 开始开始");
//        new Thread(() -> {
//            try {
//                AdvertisingIdClient.Info adInfo = AdvertisingIdClient.getAdvertisingIdInfo(MainActivity.this);
//                String gaid = adInfo.getId();
//                runOnUiThread(() -> {
//                    System.out.println("===openinstall 开始开始1");
//                    processOpenInstallWithGaid(gaid);
//                });
//            } catch (IOException | GooglePlayServicesNotAvailableException | GooglePlayServicesRepairableException e) {
//                e.printStackTrace();
//                runOnUiThread(() -> {
//                    System.out.println("===openinstall 开始开始2");
//                    String fallbackGaid = getFallbackGaid();
//                    processOpenInstallWithGaid(fallbackGaid);
//                });
//            }
//        }).start();
        // ======================================================================================================================================
        // ======================================================================================================================================
        IntentFilter filter = new IntentFilter("com.pakistan.loan");
        registerReceiver(logoutReceiver, filter, Context.RECEIVER_NOT_EXPORTED);

        IntentFilter updateApp = new IntentFilter("com.pakistan.loan.update");
        registerReceiver(updateAppReceiver, updateApp, Context.RECEIVER_NOT_EXPORTED);

        com.engagelab.privates.common.api.MTCommonPrivatesApi.init(this, true);

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{
                    android.Manifest.permission.POST_NOTIFICATIONS
            }, 1001);
        }
        CrashReport.initCrashReport(getApplicationContext(), "0f462b0f1b", false);
    }

    private String getFallbackGaid() {
        return Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
    }
    private String getAdIdSync() {
        try {
            // 需要在子线程调用，不能在主线程
            AdvertisingIdClient.Info adInfo = AdvertisingIdClient.getAdvertisingIdInfo(MainActivity.this);
            return adInfo.getId();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    private void processOpenInstallWithGaid(String gaid) {
        OpenInstall.init(this);
        OpenInstall.getInstall(new AppInstallListener() {
            @Override
            public void onInstallFinish(AppData appData, Error error) {
                System.out.println("===openinstall 开始开始4");
                if (error != null && error.shouldRetry()) {
                    handleDirectInstall();
                } else {
                    if (appData == null || appData.getData().isEmpty()) {
                        handleDirectInstall();
                        return;
                    }
                    String promotionText = appData.getData();
                    System.out.println("===openinstall getData" + promotionText + "||" + !promotionText.isEmpty());

                    if (openshow) {
                        return;
                    }
                    openshow = true;

                    Gson gson = new Gson();
                    OpeninStallQo qo = gson.fromJson(promotionText, OpeninStallQo.class);
                    PrefsUtil.saveOpenInstallInfo(MainActivity.this, qo);
                    System.out.println("===openinstall qo" + "||" + "||" + qo.getChannel() + "||" + qo.getSessionId() + "||" + qo.getFbclid() + "||" + qo.getCurrency());
                    AppConfig.setFromOpenInstall(qo.getChannel(), qo.getCurrency());
                    String adId = getAdIdSync();
                    openTheAppQo data = openTheAppQo.builder().adId(adId).sessionId(qo.getSessionId()).channel(qo.getChannel()).gaid(gaid).build();
                    apiService.openTheApp(data).enqueue(new Callback<ResultData<Object>>() {
                        @Override
                        public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                            if (Common.isValidReq(response)) {
                                System.out.println("===openinstall onResponse");
                            }
                        }

                        @Override
                        public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                            System.out.println("===onFailure");
                        }
                    });
                }
            }
        });
    }

    private void handleDirectInstall() {
        System.out.println("===openinstall 开始开始3");
        OpeninStallQo qo = PrefsUtil.getOpenInstallInfo(MainActivity.this);
        if (qo == null) {
            System.out.println("===openinstall no qo");
            AppConfig.setFromOpenInstall("", "PK");
        } else {
            System.out.println("===openinstall yes qo" + "||" + qo.getChannel() + "||" + qo.getSessionId() + "||" + qo.getFbclid() + "||" + qo.getCurrency());
            AppConfig.setFromOpenInstall(qo.getChannel(), qo.getCurrency());
        }
    }

    private final BroadcastReceiver logoutReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            PrefsUtil.clearLoginInfo(context);
            MyToast.showCustom(context, "Identity verification failed, please log in again!");
            Intent loginIntent = new Intent(context, LoginActivity.class);
            loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(loginIntent);
        }
    };

    private final BroadcastReceiver updateAppReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            checkUpdates();
        }
    };

    // ✅ 安全显示 Dialog 的方法
    private void showDialogSafely(Dialog dialog) {
        // 检查 Activity 状态
        if (isFinishing() || isDestroyed()) {
            return;
        }

        // 关闭已存在的更新 Dialog
        dismissUpdateDialog();

        currentDialog = dialog;
        if (dialog != null && !dialog.isShowing()) {
            try {
                dialog.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ✅ 安全关闭更新 Dialog
    private void dismissUpdateDialog() {
        if (updateDialog != null && updateDialog.isShowing()) {
            try {
                updateDialog.dismiss();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        updateDialog = null;
        currentDialog = null;
    }

    // ✅ 安全关闭所有 Dialog
    private void dismissAllDialogs() {
        dismissUpdateDialog();
        if (currentDialog != null && currentDialog.isShowing()) {
            try {
                currentDialog.dismiss();
            } catch (Exception e) {
                e.printStackTrace();
            }
            currentDialog = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // ✅ 在 Activity 销毁时关闭所有 Dialog
        dismissAllDialogs();
    }

    public void checkUpdates() {
        int code = Common.getVersionCode(this);
        Activity activity = this;

        apiService.checkUpdates(code, AppConfig.APP_ID)
                .enqueue(new Callback<ResultData<VersionData>>() {
                    @Override
                    public void onResponse(Call<ResultData<VersionData>> call,
                                           Response<ResultData<VersionData>> response) {

                        // ✅ 检查 Activity 状态
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        if (Common.isValidReq(response)) {

                            VersionData versionData = response.body().getData();

                            System.out.println("v----------" + versionData);

                            if (versionData == null || !versionData.getNeedUpdate()) {
                                return;
                            }

                            boolean forceUpdate = versionData.getForceUpdate();
                            String url = versionData.getDownloadUrl();
                            String note = versionData.getReleaseNote();

                            // ✅ 先关闭之前存在的 Dialog
                            dismissUpdateDialog();

                            // 创建自定义 Dialog
                            updateDialog = new Dialog(MainActivity.this);
                            updateDialog.setContentView(R.layout.activity_updated_version);

                            // 获取控件
                            TextView textView = updateDialog.findViewById(R.id.text);
                            Button btnUpdate = updateDialog.findViewById(R.id.go_return);

                            // 设置更新内容
                            if (note == null || note.isEmpty()) {
                                note = getString(R.string.update_default_message);
                            }
                            note = note.replace("\\n", "\n");
                            textView.setText(note);

                            // 设置 Dialog 标题
                            TextView titleView = updateDialog.findViewById(R.id.title);
                            if (titleView != null) {
                                titleView.setText(versionData.getLatestVersionName());
                            }

                            // 设置窗口属性
                            if (updateDialog.getWindow() != null) {
                                updateDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                                WindowManager.LayoutParams params = updateDialog.getWindow().getAttributes();
                                params.width = Common.dp2px(MainActivity.this, 300);
                                params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                                params.gravity = Gravity.CENTER;
                                updateDialog.getWindow().setAttributes(params);
                            }

                            // 设置更新按钮点击事件
                            btnUpdate.setOnClickListener(v -> {
                                try {
                                    Intent intent = new Intent(Intent.ACTION_VIEW);
                                    intent.setData(Uri.parse(url));
                                    startActivity(intent);
                                    dismissUpdateDialog();
                                } catch (Exception e) {
                                    MyToast.showCustom(MainActivity.this, getString(R.string.cannot_open_link));
                                }
                            });

                            // 设置对话框属性
                            updateDialog.setCancelable(!forceUpdate);

                            // 设置返回键监听
                            updateDialog.setOnKeyListener((d, keyCode, event) -> {
                                if (forceUpdate && keyCode == KeyEvent.KEYCODE_BACK) {
                                    return true;
                                }
                                return false;
                            });

                            // ✅ 安全显示 Dialog
                            if (!activity.isFinishing() && !activity.isDestroyed()) {
                                try {
                                    updateDialog.show();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<ResultData<VersionData>> call, Throwable t) {
                        // 失败处理
                        System.out.println("===checkUpdates onFailure: " + t.getMessage());
                    }
                });
    }
}