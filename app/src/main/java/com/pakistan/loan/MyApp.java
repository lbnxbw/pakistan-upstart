package com.pakistan.loan;

import static com.transsion.gslb.GslbSdk.context;

import android.app.Application;
//import com.engagelab.push.AppPush;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import com.android.installreferrer.api.InstallReferrerClient;
import com.android.installreferrer.api.InstallReferrerStateListener;
import com.android.installreferrer.api.ReferrerDetails;
import com.appsflyer.AppsFlyerConversionListener;
import com.appsflyer.AppsFlyerLib;
import com.engagelab.privates.common.global.MTGlobal;
import com.engagelab.privates.core.api.MTCorePrivatesApi;
import com.engagelab.privates.push.api.MTPushPrivatesApi;
import com.engagelab.privates.push.api.PlatformTokenMessage;
import com.google.firebase.messaging.FirebaseMessaging;
import com.pakistan.loan.pages.home.NumberLoans;
import com.pakistan.loan.utils.Common;

import java.util.Map;

import lombok.val;

public class MyApp extends Application {

    @Override

    public void onCreate() {
        super.onCreate();
//        AppPush.init(this);
        MTCorePrivatesApi.configDebugMode(this, true);

        // 设置国家码 -- 正式环境请不要设置
        MTGlobal.setCountryCode("US");

        // 初始化
        MTPushPrivatesApi.init(this);
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w("FCM", "Fetching FCM token failed", task.getException());
                        return;
                    }
                    // 获取 token
                    String token = task.getResult();
                    Log.d("FCM", "FCM Token: " + token);
                });
    }
}
