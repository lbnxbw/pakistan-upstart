package com.pakistan.loan.utils;


import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.engagelab.privates.common.component.MTCommonReceiver;
import com.engagelab.privates.push.api.NotificationMessage;
import com.engagelab.privates.push.api.CustomMessage;
import com.engagelab.privates.push.api.PlatformTokenMessage;
import com.engagelab.privates.core.api.MTCorePrivatesApi;

// 你原来的代码即可
public class UserReceiver extends MTCommonReceiver { @Override
public void onNotificationStatus(Context context, boolean enable) { /*...*/ }
    @Override
    public void onConnectStatus(Context context, boolean enable) { /*...*/ }
    @Override
    public void onNotificationArrived(Context context, NotificationMessage notificationMessage) { /*...*/ }
    @Override
    public void onNotificationUnShow(Context context, NotificationMessage notificationMessage) { /*...*/ }
    @Override
    public void onNotificationClicked(Context context, NotificationMessage notificationMessage) { /*...*/ }
    @Override
    public void onNotificationDeleted(Context context, NotificationMessage notificationMessage) { /*...*/ }
    @Override
    public void onCustomMessage(Context context, CustomMessage customMessage) { /*...*/ }

    @Override
    public void onPlatformToken(Context context, PlatformTokenMessage platformTokenMessage) {
        String token = platformTokenMessage.getToken();
        boolean success = token != null && !token.isEmpty();
        if (success) {
            Log.d("EngagelabPush", "集成成功，FCM token: " + token);
        } else {
            Log.d("EngagelabPush", "集成失败，未获取 token");
        }
    }
}
