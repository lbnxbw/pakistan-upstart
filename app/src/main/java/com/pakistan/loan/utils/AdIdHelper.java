package com.pakistan.loan.utils;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;

import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import com.google.android.gms.common.GooglePlayServicesNotAvailableException;
import com.google.android.gms.common.GooglePlayServicesRepairableException;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 广告 ID (GAID/AAID) 获取工具类
 * 需要在子线程中调用，不能在主线程执行
 */
public class AdIdHelper {

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    public interface AdIdCallback {
        void onSuccess(String adId, boolean isLimitAdTrackingEnabled);
        void onFailure(String errorMsg);
    }

    /**
     * 获取广告 ID（推荐方式）
     */
    public static void getAdvertisingId(Context context, AdIdCallback callback) {
        if (context == null || callback == null) return;

        executor.execute(() -> {
            try {
                // 获取广告 ID 信息
                AdvertisingIdClient.Info adInfo = AdvertisingIdClient.getAdvertisingIdInfo(context);

                if (adInfo != null) {
                    String adId = adInfo.getId();
                    boolean isLimitAdTrackingEnabled = adInfo.isLimitAdTrackingEnabled();

                    // 回调到主线程
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (isLimitAdTrackingEnabled) {
                            // 用户开启了"限制广告跟踪"，不应使用广告 ID 进行个性化广告
                            // 但仍可以获取到 ID，只是需要尊重用户选择
                            callback.onSuccess(adId, true);
                        } else {
                            callback.onSuccess(adId, false);
                        }
                    });
                } else {
                    new Handler(Looper.getMainLooper()).post(() ->
                            callback.onFailure("获取广告 ID 失败：adInfo 为空"));
                }
            } catch (IOException e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onFailure("网络连接失败：" + e.getMessage()));
            } catch (GooglePlayServicesNotAvailableException e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onFailure("Google Play Services 不可用，设备可能不支持 GMS"));
            } catch (GooglePlayServicesRepairableException e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onFailure("Google Play Services 需要更新：" + e.getMessage()));
            } catch (IllegalStateException e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onFailure("不能在主线程调用此方法"));
            } catch (Exception e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onFailure("获取广告 ID 异常：" + e.getMessage()));
            }
        });
    }

    /**
     * 同步获取广告 ID（需要在子线程中调用）
     */
    public static AdvertisingIdClient.Info getAdvertisingIdSync(Context context)
            throws IOException, GooglePlayServicesNotAvailableException,
            GooglePlayServicesRepairableException, IllegalStateException {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            throw new IllegalStateException("不能在主线程调用此方法");
        }
        return AdvertisingIdClient.getAdvertisingIdInfo(context);
    }

    /**
     * 检查广告 ID 提供程序是否可用
     */
    public static boolean isAdIdProviderAvailable() {
        // 通过 AndroidX 库检查（可选）
        // 需要添加 androidx.ads:ads-identifier 依赖
        // return AdvertisingIdClient.isAdvertisingIdProviderAvailable();

        // 简单判断：默认返回 true，实际获取时会抛出异常
        return true;
    }
}