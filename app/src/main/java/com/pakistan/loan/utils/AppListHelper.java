package com.pakistan.loan.utils;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
// 获取app列表
public class AppListHelper {

    /**
     * 获取所有用户已安装的应用（排除系统应用）
     */
    public static List<AppInfo> getUserInstalledApps(Context context) {
        List<AppInfo> appList = new ArrayList<>();
        PackageManager pm = context.getPackageManager();

        // 获取所有可启动的应用（用户能看到的）
        Intent mainIntent = new Intent(Intent.ACTION_MAIN);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolveInfos = pm.queryIntentActivities(mainIntent, 0);

        for (ResolveInfo resolveInfo : resolveInfos) {
            String packageName = resolveInfo.activityInfo.packageName;

            try {
                PackageInfo packageInfo = pm.getPackageInfo(packageName, 0);
                ApplicationInfo appInfo = packageInfo.applicationInfo;

                // 判断是否为用户应用（排除系统应用）
                boolean isSystemApp = (appInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
                boolean isUpdatedSystemApp = (appInfo.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0;

                // 只保留用户安装的应用（非系统应用）
                if (!isSystemApp && !isUpdatedSystemApp) {
                    String appName = appInfo.loadLabel(pm).toString();
                    Drawable appIcon = appInfo.loadIcon(pm);
                    long installTime = packageInfo.firstInstallTime;
                    long updateTime = packageInfo.lastUpdateTime;
                    int versionCode = packageInfo.versionCode;
                    String versionName = packageInfo.versionName;

                    AppInfo app = new AppInfo(appName, packageName, appIcon,
                            installTime, updateTime, versionCode, versionName);
                    appList.add(app);
                }
            } catch (PackageManager.NameNotFoundException e) {
                e.printStackTrace();
            }
        }

        // 按应用名称排序
        Collections.sort(appList, new Comparator<AppInfo>() {
            @Override
            public int compare(AppInfo a, AppInfo b) {
                return a.getAppName().compareToIgnoreCase(b.getAppName());
            }
        });

        return appList;
    }

    /**
     * 获取所有应用（包括系统应用）
     */
    public static List<AppInfo> getAllApps(Context context) {
        List<AppInfo> appList = new ArrayList<>();
        PackageManager pm = context.getPackageManager();

        Intent mainIntent = new Intent(Intent.ACTION_MAIN);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolveInfos = pm.queryIntentActivities(mainIntent, 0);

        for (ResolveInfo resolveInfo : resolveInfos) {
            String packageName = resolveInfo.activityInfo.packageName;

            try {
                PackageInfo packageInfo = pm.getPackageInfo(packageName, 0);
                ApplicationInfo appInfo = packageInfo.applicationInfo;

                String appName = appInfo.loadLabel(pm).toString();
                Drawable appIcon = appInfo.loadIcon(pm);
                long installTime = packageInfo.firstInstallTime;
                long updateTime = packageInfo.lastUpdateTime;
                int versionCode = packageInfo.versionCode;
                String versionName = packageInfo.versionName;

                AppInfo app = new AppInfo(appName, packageName, appIcon,
                        installTime, updateTime, versionCode, versionName);
                appList.add(app);
            } catch (PackageManager.NameNotFoundException e) {
                e.printStackTrace();
            }
        }

        return appList;
    }

    /**
     * 检查特定应用是否已安装
     */
    public static boolean isAppInstalled(Context context, String packageName) {
        try {
            context.getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }
}