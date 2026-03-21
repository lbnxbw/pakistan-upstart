package com.pakistan.loan.utils;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.util.Log;
import com.android.installreferrer.api.InstallReferrerClient;
import com.android.installreferrer.api.InstallReferrerStateListener;
import com.android.installreferrer.api.ReferrerDetails;

public class ReferrerHelper {

    private InstallReferrerClient referrerClient;

    public void getInstallReferrer(final Context context) {
        referrerClient = InstallReferrerClient.newBuilder(context).build();
        referrerClient.startConnection(new InstallReferrerStateListener() {
            @Override
            public void onInstallReferrerSetupFinished(int responseCode) {
                switch (responseCode) {
                    case InstallReferrerClient.InstallReferrerResponse.OK:
                        try {
                            ReferrerDetails response = referrerClient.getInstallReferrer();
                            String referrer = response.getInstallReferrer(); // e.g. "channel=h5_banner_01"
                            Log.d("ReferrerHelper", "Install referrer: " + referrer);

                            // 保存到本地或上传服务器
                            context.getSharedPreferences("app_pref", MODE_PRIVATE)
                                    .edit()
                                    .putString("install_channel", referrer)
                                    .apply();

                            String channel = context.getSharedPreferences("app_pref", MODE_PRIVATE)
                                    .getString("install_channel", "unknown");

                            Log.d("ReferrerHelper", "channel: " + channel);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case InstallReferrerClient.InstallReferrerResponse.FEATURE_NOT_SUPPORTED:
                        Log.d("ReferrerHelper", "API 不支持");
                        break;
                    case InstallReferrerClient.InstallReferrerResponse.SERVICE_UNAVAILABLE:
                        Log.d("ReferrerHelper", "服务不可用");
                        break;
                }
            }

            @Override
            public void onInstallReferrerServiceDisconnected() {
                // 服务断开，可选择重连
                Log.d("ReferrerHelper", "Install referrer service disconnected");
            }
        });
    }

    public void endConnection() {
        if (referrerClient != null) {
            referrerClient.endConnection();
        }
    }
}