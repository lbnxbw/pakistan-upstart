package com.pakistan.loan.utils;

import android.content.Context;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;

import com.google.gson.Gson;

import okhttp3.*;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

public class OcrService {
    private static final String TAG = "OcrService";

    // API 地址
    private static final String API_URL_PRIMARY = "https://cloudapi.pakistan-1.accuauth.com/ocr/idcard";
    private static final String API_URL_BACKUP = "https://cloudapi.pakistan.accuauth.com/ocr/idcard";

//    private static final String API_URL_PRIMARY = "https://cloudapi.philippine.accuauth.com/ocr/idcard";
//    private static final String API_URL_BACKUP = "https://cloudapi.philippine.accuauth.com/ocr/idcard";
    // API 凭证
    private static final String API_ID = "5da1a583a2e74abfbe1c4579d14e4623";
    private static final String API_SECRET = "2c4da922d3ca4aea8cc9cae946019e8a";

    

    private OkHttpClient client;
    private Gson gson;

    public OcrService() {
        client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        gson = new Gson();
    }

    // 通过文件路径识别
    public void recognizeByFile(String filePath, OcrCallback callback) {
        File file = new File(filePath);
        if (!file.exists()) {
            callback.onError("文件不存在");
            return;
        }

        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", file.getName(),
                        RequestBody.create(MediaType.parse("image/*"), file))
                .build();

        Request request = buildRequest(requestBody);
        executeRequest(request, callback);
    }

    // 通过 Base64 识别
    public void recognizeByBase64(String base64Image, OcrCallback callback) {
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("image_base64", base64Image);
        } catch (Exception e) {
            callback.onError("JSON 构建失败: " + e.getMessage());
            return;
        }

        RequestBody requestBody = RequestBody.create(
                MediaType.parse("application/json; charset=utf-8"),
                jsonBody.toString()
        );

        Request request = buildRequest(requestBody);
        executeRequest(request, callback);
    }

    private Request buildRequest(RequestBody requestBody) {
        return new Request.Builder()
                .url(API_URL_PRIMARY)
                .addHeader("X-DF-API-ID", API_ID)
                .addHeader("X-DF-API-SECRET", API_SECRET)
                .post(requestBody)
                .build();
    }

    private void executeRequest(Request request, OcrCallback callback) {
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Request failed: " + e.getMessage());
                // 尝试备用节点
                tryBackup(requestBodyFromRequest(request), callback);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body() != null ? response.body().string() : "";
                Log.d(TAG, "Response: " + responseBody);

                try {
                    OcrResponse ocrResponse = gson.fromJson(responseBody, OcrResponse.class);

                    if (response.isSuccessful() && ocrResponse.isSuccess()) {
                        callback.onSuccess(ocrResponse);
                    } else {
                        String errorMsg = getErrorMessage(ocrResponse, response.code());
                        callback.onError(errorMsg);
                    }
                } catch (Exception e) {
                    callback.onError("解析失败: " + e.getMessage());
                }
            }
        });
    }

    private RequestBody requestBodyFromRequest(Request request) {
        // 简化处理，实际需要保存原 request body
        return ((MultipartBody) request.body());
    }

    private void tryBackup(RequestBody requestBody, OcrCallback callback) {
        Request backupRequest = new Request.Builder()
                .url(API_URL_BACKUP)
                .addHeader("X-DF-API-ID", API_ID)
                .addHeader("X-DF-API-SECRET", API_SECRET)
                .post(requestBody)
                .build();

        client.newCall(backupRequest).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("网络请求失败: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body() != null ? response.body().string() : "";
                try {
                    OcrResponse ocrResponse = gson.fromJson(responseBody, OcrResponse.class);
                    if (response.isSuccessful() && ocrResponse.isSuccess()) {
                        callback.onSuccess(ocrResponse);
                    } else {
                        callback.onError(getErrorMessage(ocrResponse, response.code()));
                    }
                } catch (Exception e) {
                    callback.onError("解析失败: " + e.getMessage());
                }
            }
        });
    }
    /**
     * 通过 Uri 识别身份证
     */
    public void recognizeByUri(Context context, Uri uri, OcrCallback callback) {
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            byte[] imageData = getBytes(inputStream);

            // 将图片转为 Base64
            String base64Image = Base64.encodeToString(imageData, Base64.DEFAULT);
            recognizeByBase64(base64Image, callback);

        } catch (Exception e) {
            callback.onError("读取图片失败: " + e.getMessage());
        }
    }

    private byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }
    private String getErrorMessage(OcrResponse response, int httpCode) {
        if (response != null && response.getReason() != null) {
            return response.getReason();
        }

        switch (httpCode) {
            case 400: return "请求参数无效";
            case 401: return "未授权或 API 密钥已过期";
            case 403: return "没有权限或配额已用尽";
            case 404: return "接口不存在";
            case 500: return "服务器内部错误";
            default: return "识别失败，错误码: " + httpCode;
        }
    }

    public interface OcrCallback {
        void onSuccess(OcrResponse response);
        void onError(String error);
    }
}