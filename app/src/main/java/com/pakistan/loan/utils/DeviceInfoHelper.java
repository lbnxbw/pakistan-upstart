package com.pakistan.loan.utils;

import android.os.Build;

public class DeviceInfoHelper {

    /**
     * 获取手机完整机型信息
     */
    public static String getDeviceModel() {
        return Build.BRAND + " " + Build.MODEL;
    }

    /**
     * 获取手机型号（仅型号）
     */
    public static String getModel() {
        return Build.MODEL;
    }

    /**
     * 获取手机品牌
     */
    public static String getBrand() {
        return Build.BRAND;
    }

    /**
     * 获取制造商
     */
    public static String getManufacturer() {
        return Build.MANUFACTURER;
    }

    /**
     * 获取详细设备信息
     */
    public static String getDetailedDeviceInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("品牌: ").append(Build.BRAND).append("\n");
        sb.append("型号: ").append(Build.MODEL).append("\n");
        sb.append("制造商: ").append(Build.MANUFACTURER).append("\n");
        sb.append("设备: ").append(Build.DEVICE).append("\n");
        sb.append("产品: ").append(Build.PRODUCT).append("\n");
        sb.append("硬件: ").append(Build.HARDWARE).append("\n");
        sb.append("主板: ").append(Build.BOARD).append("\n");
        sb.append("ABI: ").append(Build.CPU_ABI).append("\n");
        return sb.toString();
    }
}