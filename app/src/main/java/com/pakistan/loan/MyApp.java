package com.pakistan.loan;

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
