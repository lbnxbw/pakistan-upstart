//package com.pakistan.loan;
//
//import android.app.Service;
//import android.support.annotation.NonNull;
//import android.util.Log;
//
//import com.google.firebase.messaging.FirebaseMessagingService;
//import com.google.firebase.messaging.RemoteMessage;
//
//public class MyFirebaseMessagingService extends FirebaseMessagingService {
//    @Override
//    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
//        super.onMessageReceived(remoteMessage);
//        Log.d("EngagelabPush", "Message received: " + remoteMessage.getData());
//    }
//
//    @Override
//    public void onNewToken(@NonNull String token) {
//        super.onNewToken(token);
//        Log.d("EngagelabPush", "New token: " + token);
//    }
//}
