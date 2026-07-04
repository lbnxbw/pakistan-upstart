package com.pakistan.loan;

import android.app.Application;
import android.app.ActivityManager;
import android.content.Context;

import com.engagelab.privates.core.api.MTCorePrivatesApi;
import com.engagelab.privates.push.api.MTPushPrivatesApi;
import com.fm.openinstall.OpenInstall;
import com.liveness.dflivenesslibrary.DFProductResult;
import com.liveness.dflivenesslibrary.DFTransferResultInterface;

import java.io.InputStream;

public class MyApp extends Application implements DFTransferResultInterface {

    private DFProductResult mResult;

    @Override
    public void onCreate() {
        super.onCreate();

        // 只在主进程初始化 SDK
        if (isMainProcess(this)) {
            // 开启 SDK 调试模式
            MTCorePrivatesApi.configDebugMode(this, true);
            // 初始化推送 SDK
            MTPushPrivatesApi.init(this);

        }
        initDFSDK();
        OpenInstall.preInit(this);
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