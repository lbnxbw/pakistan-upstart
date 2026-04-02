package com.pakistan.loan;


import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import com.engagelab.privates.core.api.MTCorePrivatesApi;
import com.engagelab.privates.push.api.MTPushPrivatesApi;
import com.facebook.FacebookSdk;
import com.pakistan.loan.api.RetrofitClient;
import com.pakistan.loan.databinding.ActivityMainBinding;
import com.pakistan.loan.pages.home.NumberLoans;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.pages.tabbar.TabBar;
import com.pakistan.loan.pages.home.NumberLoans;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.BuildConfig;


public class MainActivity extends AppCompatActivity {
    // 视图绑定
    ActivityMainBinding binding;
    private static final String TAG = "MainApplication";

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RetrofitClient.createService(this);
        startActivity(new Intent(this, TabBar.class));
        IntentFilter filter = new IntentFilter("com.pakistan.loan");
        registerReceiver(logoutReceiver, filter, Context.RECEIVER_NOT_EXPORTED);

        // 可选：开启 SDK 的详细日志，方便调试
        FacebookSdk.setIsDebugEnabled(true);
        // 初始化 SDK
        FacebookSdk.sdkInitialize(getApplicationContext());
        com.engagelab.privates.common.api.MTCommonPrivatesApi.init(this, true);

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{
                    android.Manifest.permission.POST_NOTIFICATIONS
            }, 1001);
        }

        String registrationId = MTCorePrivatesApi.getRegistrationId(this);


    }

    private final BroadcastReceiver logoutReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            PrefsUtil.clearLoginInfo(context);
            MyToast.showCustom(context, "Identity verification failed, please log in again!");
            Intent loginIntent = new Intent(context, LoginActivity.class);
            loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(loginIntent);
        }
    };


}