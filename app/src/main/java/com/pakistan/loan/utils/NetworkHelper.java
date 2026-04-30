package com.pakistan.loan.utils;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class NetworkHelper {

    public interface IpCallback {
        void onResult(String ip);
    }

    public static void getPublicIp(IpCallback callback) {
        new Thread(() -> {
            String ip = "";
            try {
                System.out.println("===x 1. 开始请求IP ===");

                // 使用 ipify 的 API
                URL url = new URL("https://api.ipify.org?format=json");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestMethod("GET");

                int responseCode = conn.getResponseCode();
                System.out.println("===x 2. 响应码: " + responseCode);

                if (responseCode == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String line = reader.readLine();
                    reader.close();

                    System.out.println("===x 3. 返回数据: " + line);

                    // 解析 JSON
                    JSONObject json = new JSONObject(line);
                    ip = json.getString("ip");
                    System.out.println("===x 4. 解析到IP: " + ip);
                } else {
                    System.out.println("===x 响应码不是200: " + responseCode);
                }
                conn.disconnect();

            } catch (Exception e) {
                System.out.println("===x 获取IP异常: " + e.getMessage());
                e.printStackTrace();
            }

            final String finalIp = ip;
            if (callback != null) {
                new Handler(Looper.getMainLooper()).post(() -> callback.onResult(finalIp));
            }
        }).start();
    }
}