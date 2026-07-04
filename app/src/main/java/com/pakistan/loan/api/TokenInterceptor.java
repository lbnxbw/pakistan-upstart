package com.pakistan.loan.api;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

import com.pakistan.loan.BuildConfig;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.utils.PrefsUtil;
import com.skytech.devicelock.wrapper.SkyTechDeviceLockManager;

import org.json.JSONObject;
import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class TokenInterceptor implements Interceptor {
    private Context context;

    private Boolean loginType = true;
    public TokenInterceptor(Context context) {
        this.context = context.getApplicationContext();
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();
        String token = PrefsUtil.getToken(context);
        Request.Builder builder = original.newBuilder();

        String phoneModel = SkyTechDeviceLockManager.getDeviceModelPublic();
        System.out.println("===phoneModel" + phoneModel);
        if (token != null && !token.isEmpty()) {
            builder.header("Authorization", token);
            builder.header("X-Client-Type", "APP");
            builder.header("appVersion", String.valueOf(BuildConfig.VERSION_CODE));
            builder.header("appId", String.valueOf(AppConfig.APP_ID));
            builder.header("phoneModel", phoneModel);

        }

        Request request = builder.build();

        Response response = chain.proceed(request);

        // 打印日志
        System.out.println("loan-> 请求接口：" + request.url());

        ResponseBody body = response.body();

        if (body != null) {
            String json = body.string(); // body 只能读一次
            try {
                JSONObject obj = new JSONObject(json);

                int code = obj.optInt("code", 200);

                System.out.println("loan-> 请求接口：" + code);


                if (code == 401) {
                    if (loginType) {
                        loginType = false;
                        Thread.sleep(800);
                        System.out.println("loan-> 请求接口2222：" + request.url());
                        Intent intent = new Intent("com.pakistan.loan");
                        intent.setPackage(context.getPackageName());
                        context.getApplicationContext().sendBroadcast(intent);
//                        new Handler(Looper.getMainLooper()).post(() -> {
//                            // 清空 token
//                            PrefsUtil.clearLoginInfo(context);
//
//                            // 创建跳转 Intent
//                            Intent intent = new Intent(context, LoginActivity.class);
//                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//                            context.startActivity(intent);
//                        }); 917959

                    }

                }
                if (code == 801) {
                    Intent intent = new Intent("com.pakistan.loan.update");
                    intent.setPackage(context.getPackageName());
                    context.getApplicationContext().sendBroadcast(intent);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return response.newBuilder()
                    .body(ResponseBody.create(json, response.body().contentType()))
                    .build();
        }

        return response;
    }


}
