package com.pakistan.loan.utils;

import android.content.Context;
import android.content.SharedPreferences;


public class PrefsUtil {
    private static final String PREF_NAME = "app_prefs";

    // 保存 token 和 userId
    public static void saveLoginInfo(Context context, String token, Long userId) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit()
                .putString("token", token)
                .putLong("userId", userId)
                .apply();
    }

    public static void saveUserSig(Context context,String userSig){
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit()
                .putString("userSig", userSig).apply();

    }

    public static String getUserSig(Context context){
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getString("userSig", null);
    }

    // 获取 token
    public static String getToken(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getString("token", null);
    }

    // 获取 userId
    public static Long getUserId(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getLong("userId", -1);
    }

    // 清除登录信息
    public static void clearLoginInfo(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().clear().apply();
    }
}

