package com.pakistan.loan.base;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.model.getATickerQo;
import com.pakistan.loan.utils.PrefsUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public abstract class BaseActivity extends AppCompatActivity {

    private static View globalNotificationBar;
    private static TextView tvGlobalMessage;
    private static String tip;

    // 添加定时器相关变量
    private static Handler handler = new Handler(Looper.getMainLooper());
    private static Runnable timerRunnable;
    private static Call<ResultData<getATickerQo>> currentCall; // 用于取消正在进行的请求
    private static Integer numShow = 0;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String token = PrefsUtil.getToken(this);
        if (token != null && !token.isEmpty()) {
            getATicker();
            startTimer(); // 启动定时器
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer(); // 停止定时器，避免内存泄漏
        cancelRequest(); // 取消正在进行的网络请求
    }

    // 初始化全局通知栏（在子类的 setContentView 之后调用）
    protected void initGlobalNotification() {
        globalNotificationBar = findViewById(R.id.global_notification_bar);
        if (globalNotificationBar != null) {
            tvGlobalMessage = globalNotificationBar.findViewById(R.id.tv_message);
            if (tvGlobalMessage != null) {
                tvGlobalMessage.setSelected(true);
            }
        }
    }

    // 启动定时器
    public static void startTimer() {
        if (timerRunnable == null) {
            timerRunnable = new Runnable() {
                @Override
                public void run() {

                    if (numShow > 1) {
                        System.out.println("========走马灯停止" + numShow);
                        stopTimer();
                        tvGlobalMessage.setText("");
                        globalNotificationBar.setVisibility(View.GONE);
                        return;
                    }
                    if (PrefsUtil.getToken(tvGlobalMessage.getContext()) != null && !PrefsUtil.getToken(tvGlobalMessage.getContext()).isEmpty() && numShow < 2) {
                        System.out.println("========走马灯开始" + numShow);
                        getATicker(); // 重新调用接口
                        handler.postDelayed(this, 15000); // 15秒后再次执行
                        numShow ++;
                    } else {
                        stopTimer();
                    }
                }
            };
            handler.postDelayed(timerRunnable, 15000); // 15秒后开始第一次轮询
        }
    }

    // 停止定时器
    public static void stopTimer() {
        if (handler != null && timerRunnable != null) {
            handler.removeCallbacks(timerRunnable);
            timerRunnable = null;
        }
    }

    // 取消网络请求
    private static void cancelRequest() {
        if (currentCall != null && !currentCall.isCanceled()) {
            currentCall.cancel();
        }
    }

    public static void getATicker() {
        // 取消之前的请求，避免重复
        cancelRequest();

        currentCall = apiService.getATicker();
        currentCall.enqueue(new Callback<ResultData<getATickerQo>>() {
            @Override
            public void onResponse(Call<ResultData<getATickerQo>> call, Response<ResultData<getATickerQo>> response) {
                if (call.isCanceled()) return;

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    tip = response.body().getData().getTip();
                    System.out.println("========走马灯" + tip);
                    // 网络请求成功后自动显示
                    if (tip != null && !tip.isEmpty()) {
                        if (globalNotificationBar != null && tvGlobalMessage != null) {
                            tvGlobalMessage.setText(tip);
                            globalNotificationBar.setVisibility(View.VISIBLE);
                        } else {
                            // 如果还没初始化，只更新 tip
                            showGlobalMessage();
                        }

                    } else {
                        tvGlobalMessage.setText("");
                        globalNotificationBar.setVisibility(View.GONE);
                    }
                }
            }
            @Override
            public void onFailure(Call<ResultData<getATickerQo>> call, Throwable t) {
                if (!call.isCanceled()) {
                    System.out.println("获取 tip 失败: " + t.getMessage());
                }
            }
        });
    }

    // 显示通知
    protected static void showGlobalMessage() {
        if (globalNotificationBar != null && tvGlobalMessage != null) {
            if (tip != null && !tip.isEmpty()) {
                tvGlobalMessage.setText(tip);
                globalNotificationBar.setVisibility(View.VISIBLE);
            }
        }
    }

    // 显示通知（自动隐藏）
    protected void showGlobalMessage(long delayMillis) {
        showGlobalMessage();
        if (delayMillis > 0 && globalNotificationBar != null) {
            globalNotificationBar.postDelayed(() -> hideGlobalMessage(), delayMillis);
        }
    }

    // 隐藏通知
    protected void hideGlobalMessage() {
        if (globalNotificationBar != null) {
            globalNotificationBar.setVisibility(View.GONE);
        }
    }
}