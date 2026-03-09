package com.pakistan.loan.utils;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;

public class DeviceAppUtils {

    private Context context;

    public DeviceAppUtils(Context context) {
        this.context = context;
    }

    // ============= 设备信息 =============

    /**
     * 获取手机型号
     * String brand = Build.BRAND;      // 品牌：Xiaomi / Redmi
     * String model = Build.MODEL;      // 型号代码：22021211RC
     * String device = Build.DEVICE;    // 设备代号：xaga
     * String product = Build.PRODUCT;  // 产品名：xaga
     */
    public String getPhoneModel() {
        return Build.MODEL;
    }

    /**
     * 获取手机品牌
     */
    public String getPhoneBrand() {
        return Build.BRAND;
    }

    /**
     * 获取手机制造商
     */
    public String getPhoneManufacturer() {
        return Build.MANUFACTURER;
    }

    /**
     * 获取 Android 系统版本
     */
    public String getAndroidVersion() {
        return Build.VERSION.RELEASE;
    }

    /**
     * 获取 SDK 版本
     */
    public int getSdkVersion() {
        return Build.VERSION.SDK_INT;
    }

    // ============= 应用信息 =============

    /**
     * 获取应用包名（App ID）
     */
    public String getPackageName() {
        return context.getPackageName();
    }

    /**
     * 获取应用版本名
     */
    public String getVersionName() {
        try {
            PackageInfo packageInfo = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            return packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return "";
        }
    }

    /**
     * 获取应用版本号
     */
    public int getVersionCode() {
        try {
            PackageInfo packageInfo = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            return packageInfo.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 获取应用名称
     */
    public String getAppName() {
        try {
            PackageManager packageManager = context.getPackageManager();
            return packageManager.getApplicationLabel(
                    packageManager.getApplicationInfo(context.getPackageName(), 0)
            ).toString();
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return "";
        }
    }

    // ============= 组合信息 =============

    /**
     * 获取完整设备信息
     */
    public String getFullDeviceInfo() {
        return String.format(
                "品牌: %s, 型号: %s, 系统: Android %s, SDK: %d",
                Build.BRAND, Build.MODEL, Build.VERSION.RELEASE, Build.VERSION.SDK_INT
        );
    }

    /**
     * 获取完整应用信息
     */
    public String getFullAppInfo() {
        return String.format(
                "包名: %s, 版本: %s, 版本号: %d",
                getPackageName(), getVersionName(), getVersionCode()
        );
    }

    /**
     * 获取上报用的设备信息（JSON格式）
     */
    public String getDeviceReportData() {
        return String.format(
                "{\"brand\":\"%s\",\"model\":\"%s\",\"system\":\"Android %s\",\"sdk\":%d,\"app_version\":\"%s\"}",
                Build.BRAND, Build.MODEL, Build.VERSION.RELEASE, Build.VERSION.SDK_INT, getVersionName()
        );
    }
}