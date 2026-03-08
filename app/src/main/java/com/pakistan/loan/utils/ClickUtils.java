package com.pakistan.loan.utils;

public class ClickUtils {
    private static long lastClickTime = 0;

    public static boolean isFastClick(long intervalMillis) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastClickTime < intervalMillis) {
            return true; // 快速点击
        }
        lastClickTime = currentTime;
        return false;
    }
}
