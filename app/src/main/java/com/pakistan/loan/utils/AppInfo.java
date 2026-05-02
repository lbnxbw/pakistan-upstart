package com.pakistan.loan.utils;

import android.graphics.drawable.Drawable;
// 获取app列表
public class AppInfo {
    private String appName;      // 应用名称
    private String packageName;  // 包名
    private Drawable appIcon;    // 应用图标
    private long installTime;    // 安装时间
    private long updateTime;     // 更新时间
    private int versionCode;     // 版本号
    private String versionName;  // 版本名称

    // 构造方法
    public AppInfo(String appName, String packageName, Drawable appIcon,
                   long installTime, long updateTime, int versionCode, String versionName) {
        this.appName = appName;
        this.packageName = packageName;
        this.appIcon = appIcon;
        this.installTime = installTime;
        this.updateTime = updateTime;
        this.versionCode = versionCode;
        this.versionName = versionName;
    }

    // Getter 方法
    public String getAppName() { return appName; }
    public String getPackageName() { return packageName; }
    public Drawable getAppIcon() { return appIcon; }
    public long getInstallTime() { return installTime; }
    public long getUpdateTime() { return updateTime; }
    public int getVersionCode() { return versionCode; }
    public String getVersionName() { return versionName; }
}