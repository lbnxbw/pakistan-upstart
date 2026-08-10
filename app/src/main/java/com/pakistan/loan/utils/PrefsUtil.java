package com.pakistan.loan.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.OpeninStallQo;


public class PrefsUtil {
    private static final String PREF_NAME = "app_prefs";

    private static final String PREFS_NAME = "id_cache";
    private static final String KEY_GENERATED_ID = "generated_id";

    private static final String PREF_OPENINSTALL = "openinstall_prefs";
    private static final String KEY_OPENINSTALL_DATA = "openinstall_data";

    private static final String PREF_APP_DATA = "app_data";
    private static final String KEY_SELECTED_APP_ID = "selected_app_id";

    private static final String PREF_APPSFLYER = "appsflyer_prefs";
    private static final String KEY_APPSFLYER_ID = "appsflyer_id";

    // 保存 token 和 userId
    public static void saveShow(Context context, String text) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit()
                .putString("homeshow", text)
                .apply();
    }

    public static String getsaveShow(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getString("homeshow", null);
    }
    /**
     * 生成并保存ID到缓存
     */
    public static String generateAndSaveId(Context context) {
        long time = System.currentTimeMillis();
        int random = (int) (Math.random() * 10000);
        String id = (time + "" + random).substring(3, 13) + "@upstart.com";

        // 保存到SharedPreferences
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_GENERATED_ID, id).apply();

        return id;
    }

    /**
     * 从缓存获取ID
     */
    public static String getCachedId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_GENERATED_ID, null);
    }

    /**
     * 清除缓存
     */
    public static void clearCachedId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove(KEY_GENERATED_ID).apply();
    }
    /**
     * 保存 appsflyer_id 到缓存
     */
    public static void saveAppsFlyerId(Context context, String appsflyerId) {
        if (context == null || appsflyerId == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_APPSFLYER, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_APPSFLYER_ID, appsflyerId).apply();
    }

    /**
     * 获取缓存的 appsflyer_id
     */
    public static String getAppsFlyerId(Context context) {
        if (context == null) return null;
        SharedPreferences sp = context.getSharedPreferences(PREF_APPSFLYER, Context.MODE_PRIVATE);
        return sp.getString(KEY_APPSFLYER_ID, null);
    }

    /**
     * 清除缓存的 appsflyer_id
     */
    public static void clearAppsFlyerId(Context context) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_APPSFLYER, Context.MODE_PRIVATE);
        sp.edit().remove(KEY_APPSFLYER_ID).apply();
    }
    /**
     * 保存选择的 App ID
     */
    public static void saveSelectedAppId(Context context, int id) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_APP_DATA, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_SELECTED_APP_ID, id).apply();
    }

    /**
     * 获取选择的 App ID
     */
    public static int getSelectedAppId(Context context) {
        if (context == null) return 1;
        SharedPreferences sp = context.getSharedPreferences(PREF_APP_DATA, Context.MODE_PRIVATE);
        return sp.getInt(KEY_SELECTED_APP_ID, 1);
    }
    /**
     * 清除选择的 App ID
     */
    public static void clearSelectedAppId(Context context) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_APP_DATA, Context.MODE_PRIVATE);
        sp.edit().remove(KEY_SELECTED_APP_ID).apply();
    }
    // 保存 token 和 userId
    public static void saveLoginInfo(Context context, String token) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit()
                .putString("token", token)
                .apply();
    }

    public static String getToken(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getString("token", null);
    }

    // 保存 个人信息
    public static void saveUserInfo(Context context, GetUserInfoData data) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Gson gson = new Gson();
        String jsonString = gson.toJson(data);
        sp.edit()
                .putString("userInfo", jsonString)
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
    public static GetUserInfoData getUserInfo(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String jsonString = sp.getString("userInfo", "");

        if (!jsonString.isEmpty()) {
            Gson gson = new Gson();
            return gson.fromJson(jsonString, GetUserInfoData.class);
        }
        return null;
    }

    // 获取 userId
    public static Long getUserId(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getLong("userId", -1);
    }
    /**
     * 保存 openinstall 传入的信息
     */
    public static void saveOpenInstallInfo(Context context, OpeninStallQo qo) {
        if (qo == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_OPENINSTALL, Context.MODE_PRIVATE);
        Gson gson = new Gson();
        String jsonString = gson.toJson(qo);
        sp.edit()
                .putString(KEY_OPENINSTALL_DATA, jsonString)
                .apply();
    }

    /**
     * 获取 openinstall 传入的信息
     */
    public static OpeninStallQo getOpenInstallInfo(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_OPENINSTALL, Context.MODE_PRIVATE);
        String jsonString = sp.getString(KEY_OPENINSTALL_DATA, null);
        if (jsonString != null && !jsonString.isEmpty()) {
            Gson gson = new Gson();
            return gson.fromJson(jsonString, OpeninStallQo.class);
        }
        return null;
    }
    // 清除登录信息
    public static void clearLoginInfo(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().clear().apply();
    }
}

