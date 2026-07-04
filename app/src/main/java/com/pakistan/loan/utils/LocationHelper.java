package com.pakistan.loan.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

/**
 * 位置获取工具类
 * 使用方法：LocationHelper.getInstance(context).getCurrentLocation(callback)
 */
public class LocationHelper {

    private static volatile LocationHelper instance;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private LocationListener listener;
    private boolean isUpdating = false;
    private Context context;

    // 单例模式
    private LocationHelper(Context context) {
        this.context = context.getApplicationContext();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this.context);
    }

    public static LocationHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (LocationHelper.class) {
                if (instance == null) {
                    instance = new LocationHelper(context);
                }
            }
        }
        return instance;
    }

    /**
     * 位置监听接口
     */
    public interface LocationListener {
        void onSuccess(Location location);
        void onError(String error);
    }

    /**
     * 检查是否有位置权限
     */
    public boolean hasPermission() {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * 获取单次最新位置（推荐使用）
     * 自动选择最佳定位方式，无需持续监听
     */
    public void getCurrentLocation(LocationListener listener) {
        this.listener = listener;

        if (!hasPermission()) {
            if (listener != null) {
                listener.onError("缺少位置权限");
            }
            return;
        }

        fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                new CancellationTokenSource().getToken()
        ).addOnSuccessListener(location -> {
            if (location != null) {
                if (listener != null) {
                    listener.onSuccess(location);
                }
            } else {
                // 获取不到，尝试获取最后已知位置
                getLastLocation();
            }
        }).addOnFailureListener(e -> {
            if (listener != null) {
                listener.onError("获取位置失败: " + e.getMessage());
            }
        });
    }

    /**
     * 获取最后已知位置（可能为null或过时，但速度快）
     */
    public void getLastLocation(LocationListener listener) {
        this.listener = listener;

        if (!hasPermission()) {
            if (listener != null) {
                listener.onError("缺少位置权限");
            }
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null && listener != null) {
                        listener.onSuccess(location);
                    } else if (listener != null) {
                        listener.onError("无法获取位置，请确保GPS已开启");
                    }
                })
                .addOnFailureListener(e -> {
                    if (listener != null) {
                        listener.onError("获取位置失败: " + e.getMessage());
                    }
                });
    }

    /**
     * 获取最后已知位置（简化版）
     */
    private void getLastLocation() {
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null && listener != null) {
                        listener.onSuccess(location);
                    } else if (listener != null) {
                        listener.onError("无法获取位置，请确保GPS已开启");
                    }
                })
                .addOnFailureListener(e -> {
                    if (listener != null) {
                        listener.onError("获取位置失败: " + e.getMessage());
                    }
                });
    }

    /**
     * 开始持续定位（用于导航等场景）
     * @param interval 更新间隔（毫秒）
     */
    public void startLocationUpdates(long interval, LocationListener listener) {
        this.listener = listener;

        if (!hasPermission()) {
            if (listener != null) {
                listener.onError("缺少位置权限");
            }
            return;
        }

        if (isUpdating) {
            stopLocationUpdates();
        }

        // 创建 LocationRequest
        LocationRequest locationRequest = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                interval
        )
                .setMinUpdateIntervalMillis(interval / 2)
                .setWaitForAccurateLocation(false)
                .build();

        // 创建回调
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                super.onLocationResult(locationResult);
                Location location = locationResult.getLastLocation();
                if (location != null && listener != null) {
                    listener.onSuccess(location);
                }
            }
        };

        // 开始更新
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    Looper.getMainLooper()
            );
            isUpdating = true;
        }
    }

    /**
     * 停止持续定位
     */
    public void stopLocationUpdates() {
        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
            locationCallback = null;
            isUpdating = false;
        }
    }

    /**
     * 检查是否正在持续定位
     */
    public boolean isUpdating() {
        return isUpdating;
    }
}