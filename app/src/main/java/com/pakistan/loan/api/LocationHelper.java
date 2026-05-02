package com.pakistan.loan.api;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class LocationHelper {

    private Context context;
    private LocationManager locationManager;
    private OnLocationResultListener listener;

    // 定位超时时间（10秒）
    private static final long LOCATION_TIMEOUT = 10000;
    // 最小更新距离（米）
    private static final float MIN_DISTANCE = 0f;
    // 最小更新间隔（毫秒）
    private static final long MIN_TIME = 1000;

    public LocationHelper(Context context) {
        this.context = context;
        this.locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
    }

    // 设置回调监听
    public void setOnLocationResultListener(OnLocationResultListener listener) {
        this.listener = listener;
    }

    // 检查是否有定位权限
    public boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    // 检查 GPS 是否开启
    public boolean isGpsEnabled() {
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    // 检查网络定位是否开启
    public boolean isNetworkEnabled() {
        return locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }

    // 开始获取当前位置
    public void getCurrentLocation() {
        if (!hasLocationPermission()) {
            if (listener != null) {
                listener.onLocationFailed("缺少定位权限");
            }
            return;
        }

        // 优先使用 GPS，如果没有则使用网络定位
        String provider = null;
        if (isGpsEnabled()) {
            provider = LocationManager.GPS_PROVIDER;
        } else if (isNetworkEnabled()) {
            provider = LocationManager.NETWORK_PROVIDER;
        }

        if (provider == null) {
            if (listener != null) {
                listener.onLocationFailed("请打开GPS或网络定位");
            }
            return;
        }

        // 请求位置更新
        try {
            locationManager.requestSingleUpdate(provider, locationListener, Looper.getMainLooper());
        } catch (SecurityException e) {
            if (listener != null) {
                listener.onLocationFailed("定位权限异常");
            }
        }

        // 设置超时
        new android.os.Handler(Looper.getMainLooper()).postDelayed(() -> {
            stopLocationUpdates();
            if (listener != null && !isLocationReceived) {
                listener.onLocationFailed("定位超时，请稍后重试");
            }
        }, LOCATION_TIMEOUT);
    }

    private boolean isLocationReceived = false;

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(Location location) {
            if (location != null && !isLocationReceived) {
                isLocationReceived = true;
                stopLocationUpdates();
                if (listener != null) {
                    listener.onLocationSuccess(location);
                }
            }
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {
            // 状态变化
        }

        @Override
        public void onProviderEnabled(String provider) {
            // 定位提供者可用
        }

        @Override
        public void onProviderDisabled(String provider) {
            // 定位提供者不可用
        }
    };

    // 停止定位更新
    private void stopLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            locationManager.removeUpdates(locationListener);
        }
    }

    // 获取上次已知位置（快速，但不精确）
    public Location getLastKnownLocation() {
        if (!hasLocationPermission()) {
            return null;
        }

        Location bestLocation = null;
        float bestAccuracy = Float.MAX_VALUE;

        // 检查所有可用的定位提供者
        for (String provider : locationManager.getProviders(true)) {
            try {
                Location location = locationManager.getLastKnownLocation(provider);
                if (location != null) {
                    float accuracy = location.getAccuracy();
                    long time = System.currentTimeMillis() - location.getTime();

                    // 选择精度最高且在5分钟内的位置
                    if (time < 5 * 60 * 1000 && accuracy < bestAccuracy) {
                        bestAccuracy = accuracy;
                        bestLocation = location;
                    }
                }
            } catch (SecurityException e) {
                e.printStackTrace();
            }
        }

        return bestLocation;
    }

    // 回调接口
    public interface OnLocationResultListener {
        void onLocationSuccess(Location location);
        void onLocationFailed(String errorMsg);
    }
}