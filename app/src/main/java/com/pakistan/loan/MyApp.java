package com.pakistan.loan;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.app.Application;
import android.app.ActivityManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.adjust.sdk.Adjust;
import com.adjust.sdk.AdjustConfig;
import com.adjust.sdk.AdjustSessionSuccess;
import com.adjust.sdk.LogLevel;
import com.adjust.sdk.OnSessionTrackingSucceededListener;
//import com.engagelab.privates.core.api.MTCorePrivatesApi;
//import com.engagelab.privates.push.api.MTPushPrivatesApi;
//import com.fm.openinstall.OpenInstall;
import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import com.liveness.dflivenesslibrary.DFProductResult;
import com.liveness.dflivenesslibrary.DFTransferResultInterface;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.api.RetrofitClient;
import com.pakistan.loan.model.openTheAppQo;
import com.pakistan.loan.utils.Common;

import android.app.Application;
import com.appsflyer.AppsFlyerLib;
import com.pakistan.loan.utils.PrefsUtil;

import java.io.InputStream;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyApp extends Application implements DFTransferResultInterface {

    private static final String AF_DEV_KEY = "rRMgAKz7TUkbYdyoxFWvhV";
    private DFProductResult mResult;

    @Override
    public void onCreate() {
        super.onCreate();
        // 网络请求
        RetrofitClient.createService(this);
        // 极光推送
        PrivatesApi();
        // OpenInstall 归因
        // OpenInstall.preInit(this);
        // 人脸活体检测 SDK
        initDFSDK();
        // Adjust 归因
//        initAdjustSdk();
        // AppsFlyer 归因
        initAppsFlyerSdk();
    }
    public void initAppsFlyerSdk() {
        // 开启调试日志（测试阶段建议开启）
        AppsFlyerLib.getInstance().setDebugLog(true);
        // 初始化 SDK
        AppsFlyerLib.getInstance().init(AF_DEV_KEY, null, this);
        // 启动 SDK（OAID 会自动采集）
        AppsFlyerLib.getInstance().start(this, AF_DEV_KEY);

        String appsflyerId = AppsFlyerLib.getInstance().getAppsFlyerUID(this);
        PrefsUtil.saveAppsFlyerId(this, appsflyerId);
        System.out.println("===appsflyerId" + appsflyerId);
        new Thread(() -> {
            String adId = null;
            try {
                // 需要在子线程调用，不能在主线程
                AdvertisingIdClient.Info adInfo = AdvertisingIdClient.getAdvertisingIdInfo(MyApp.this);
                adId = adInfo.getId();
            } catch (Exception e) {
                e.printStackTrace();
                adId = null;
            }
            openTheAppQo data = openTheAppQo.builder().adId(adId).sessionId("").channel("").gaid(adId).appsflyerId(appsflyerId).build();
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
        }).start();
    }
    public void PrivatesApi() {
        // // 只在主进程初始化 SDK
        // if (isMainProcess(this)) {
        // // 开启 SDK 调试模式
        // MTCorePrivatesApi.configDebugMode(this, true);
        // // 初始化推送 SDK
        // MTPushPrivatesApi.init(this);
        // }
    }
    private void initAdjustSdk() {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                String appToken = "e6kj3c2uc0zk";
                String environment = AdjustConfig.ENVIRONMENT_PRODUCTION;

                AdjustConfig config = new AdjustConfig(MyApp.this, appToken, environment);
                config.enableSendingInBackground();
                config.setOnSessionTrackingSucceededListener(new OnSessionTrackingSucceededListener() {
                    @Override
                    public void onSessionTrackingSucceeded(AdjustSessionSuccess sessionSuccessResponseData) {
                        // ⚠️ 这里的代码现在不会执行！

                    }
                });

                config.setLogLevel(LogLevel.VERBOSE);
                Adjust.initSdk(config);
                new Thread(() -> {
                    String adId = null;
                    try {
                        // 需要在子线程调用，不能在主线程
                        AdvertisingIdClient.Info adInfo = AdvertisingIdClient.getAdvertisingIdInfo(MyApp.this);
                        adId = adInfo.getId();
                    } catch (Exception e) {
                        e.printStackTrace();
                        adId = null;
                    }
                    openTheAppQo data = openTheAppQo.builder().adId(adId).sessionId("").channel("").gaid(adId).build();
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
                }).start();
            }
        }, 6000);
    }
    // 判断是否为主进程
    private boolean isMainProcess(Context context) {
        String processName = getProcessName(context);
        return context.getPackageName().equals(processName);
    }

    private String getProcessName(Context context) {
        int pid = android.os.Process.myPid();
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (am != null) {
            for (ActivityManager.RunningAppProcessInfo info : am.getRunningAppProcesses()) {
                if (info.pid == pid) {
                    return info.processName;
                }
            }
        }
        return null;
    }
    private void initDFSDK() {
        try {
            // 读取 license
            InputStream licenseStream = getAssets().open("DFLicense.license");
            byte[] licenseData = new byte[licenseStream.available()];
            licenseStream.read(licenseData);
            licenseStream.close();

            // 初始化 SDK（注意：具体初始化方法请参考您的 SDK 文档）
            // DFLivenessSDK.init(this, licenseData);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void setResult(DFProductResult result) {
        this.mResult = result;
    }

    @Override
    public DFProductResult getResult() {
        return mResult;
    }
}