package com.pakistan.loan;


import static com.google.firebase.analytics.FirebaseAnalytics.ConsentStatus.GRANTED;
import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.engagelab.privates.core.api.MTCorePrivatesApi;
import com.engagelab.privates.push.api.MTPushPrivatesApi;
import com.facebook.FacebookSdk;
import com.facebook.LoggingBehavior;
import com.facebook.appevents.AppEventsLogger;
import com.fm.openinstall.OpenInstall;
import com.fm.openinstall.listener.AppInstallListener;
import com.fm.openinstall.model.AppData;
import com.fm.openinstall.model.Error;

import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import com.google.android.gms.common.GooglePlayServicesNotAvailableException;
import com.google.android.gms.common.GooglePlayServicesRepairableException;
import com.google.gson.Gson;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.api.RetrofitClient;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityMainBinding;
import com.pakistan.loan.model.OpeninStallQo;
import com.pakistan.loan.model.PlaceAnOrderQo;
import com.pakistan.loan.model.VersionData;
import com.pakistan.loan.model.openTheAppQo;
import com.pakistan.loan.pages.home.NumberLoans;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.pages.tabbar.TabBar;
import com.pakistan.loan.pages.home.NumberLoans;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.BuildConfig;
import com.tencent.bugly.crashreport.CrashReport;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainApplication";
    private Boolean openshow = false;

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RetrofitClient.createService(this);
        startActivity(new Intent(this, TabBar.class));

        // ======================================================================================================================================
        // ======================================================================================================================================
        System.out.println("===openinstall 开始开始");
        new Thread(() -> {
            try {
                AdvertisingIdClient.Info adInfo = AdvertisingIdClient.getAdvertisingIdInfo(MainActivity.this);
                String gaid = adInfo.getId();
                // 切换到主线程更新 UI
                runOnUiThread(() -> {
                    System.out.println("===openinstall 开始开始1");
                    processOpenInstallWithGaid(gaid);
                });
            } catch (IOException | GooglePlayServicesNotAvailableException | GooglePlayServicesRepairableException e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    // 处理错误
                    System.out.println("===openinstall 开始开始2");
                    String fallbackGaid = getFallbackGaid();
                    processOpenInstallWithGaid(fallbackGaid);
                });
            }
        }).start();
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
        // 备用方案：使用 Android ID
        return Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
    }
    private void processOpenInstallWithGaid(String gaid) {
        OpenInstall.init(this);
        OpenInstall.getInstall(new AppInstallListener() {
            @Override
            public void onInstallFinish(AppData appData, Error error) {
                System.out.println("===openinstall 开始开始4");
                if (error != null && error.shouldRetry()) {
                    // 获取数据异常
                    handleDirectInstall();
                } else {
                    System.out.println("===openinstall data" + new Gson().toJson(appData));
                    if(appData == null || appData.getData().isEmpty()) {
                        handleDirectInstall();
                        return;
                    }
                    // 获取h5传参
                    String promotionText = appData.getData();

                    System.out.println("===openinstall getData" + promotionText + "||" + !promotionText.isEmpty());

                    if (openshow) {
                        return;
                    }
                    openshow = true;

                    Gson gson = new Gson();
                    OpeninStallQo qo = gson.fromJson(promotionText, OpeninStallQo.class);
                    // 存入缓存
                    PrefsUtil.saveOpenInstallInfo(MainActivity.this,qo);
                    System.out.println("===openinstall qo" + "||" + "||" + qo.getChannel() + "||" + qo.getSessionId() + "||" + qo.getFbclid() + "||" + qo.getCurrency());
                    // AppConfig赋值
                    AppConfig.setFromOpenInstall(qo.getChannel(),qo.getCurrency());
                    openTheAppQo data = openTheAppQo.builder().adId(qo.getFbclid()).sessionId(qo.getSessionId()).channel(qo.getChannel()).gaid(gaid).build();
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
    private void handleDirectInstall () {
        System.out.println("===openinstall 开始开始3");
        OpeninStallQo qo = PrefsUtil.getOpenInstallInfo(MainActivity.this);
        if (qo == null) {
            System.out.println("===openinstall no qo");
            //                        TelephonyManager tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
            //                        String networkCountry = tm.getNetworkCountryIso();
            //                        System.out.println("===simCountry" + "||" + networkCountry);
            AppConfig.setFromOpenInstall("","PK");
        } else {
            System.out.println("===openinstall yes qo" + "||" + qo.getChannel() + "||" + qo.getSessionId() + "||" + qo.getFbclid() + "||" + qo.getCurrency());
            AppConfig.setFromOpenInstall(qo.getChannel(),qo.getCurrency());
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

    public void checkUpdates() {
        int code = Common.getVersionCode(this);
        Activity activity = this;
        apiService.checkUpdates(code, AppConfig.APP_ID)
                .enqueue(new Callback<ResultData<VersionData>>() {
                    @Override
                    public void onResponse(Call<ResultData<VersionData>> call,
                                           Response<ResultData<VersionData>> response) {

                        if (Common.isValidReq(response)) {

                            VersionData versionData = response.body().getData();

                            System.out.println("v----------" + versionData);

                            if (versionData == null || !versionData.getNeedUpdate()) {
                                return;
                            }

                            boolean forceUpdate = versionData.getForceUpdate();
                            String url = versionData.getDownloadUrl();
                            String note = versionData.getReleaseNote();

                            // 创建自定义 Dialog
                            Dialog dialog = new Dialog(MainActivity.this);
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
                                params.width = Common.dp2px(MainActivity.this,300);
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
                                    MyToast.showCustom(MainActivity.this, getString(R.string.cannot_open_link));
                                }
                            });

                            // 设置对话框属性
                            dialog.setCancelable(!forceUpdate);

                            // 设置返回键监听
                            dialog.setOnKeyListener((d, keyCode, event) -> {
                                if (forceUpdate && keyCode == KeyEvent.KEYCODE_BACK) {
                                    return true;
                                }
                                return false;
                            });

                            if (!activity.isFinishing() && !activity.isDestroyed()) {
                                dialog.show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<ResultData<VersionData>> call, Throwable t) {
                        // 失败处理

                    }
                });
    }
}