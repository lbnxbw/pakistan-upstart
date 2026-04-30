package com.pakistan.loan.utils;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.google.gson.Gson;

import okhttp3.*;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

public class FaceVerifyService {
    private static final String TAG = "FaceVerifyService";

    // API 地址
    private static final String API_URL = "https://cloudapi.pakistan-1.accuauth.com/face/v2/verify";
    // 备用节点
    private static final String API_URL_BACKUP = "https://cloudapi.pakistan.accuauth.com/face/v2/verify";

    // 你的 API 凭证
    private static final String API_ID = "5da1a583a2e74abfbe1c4579d14e4623";
    private static final String API_SECRET = "2c4da922d3ca4aea8cc9cae946019e8a";

    private OkHttpClient client;
    private Gson gson;

    public FaceVerifyService() {
        client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        gson = new Gson();
    }

    /**
     * 人脸比对回调接口
     */
    public interface VerifyCallback {
        void onSuccess(FaceVerifyResponse response);
        void onError(String error);
    }

    /**
     * 使用文件路径进行人脸比对
     * @param face1Path 第一张人脸图片路径（活体检测获取的人脸）
     * @param face2Path 第二张人脸图片路径（身份证照片）
     */
    public void verifyByFiles(String face1Path, String face2Path, VerifyCallback callback) {
        File file1 = new File(face1Path);
        File file2 = new File(face2Path);

        if (!file1.exists()) {
            callback.onError("第一张图片文件不存在");
            return;
        }
        if (!file2.exists()) {
            callback.onError("第二张图片文件不存在");
            return;
        }

        // 构建 multipart 请求
        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file_1", file1.getName(),
                        RequestBody.create(MediaType.parse("image/*"), file1))
                .addFormDataPart("file_2", file2.getName(),
                        RequestBody.create(MediaType.parse("image/*"), file2))
                .addFormDataPart("api_id", API_ID)
                .addFormDataPart("api_secret", API_SECRET)
                .addFormDataPart("compare_mode", "1")  // 1: 生活照比对模式
                .build();

        Request request = buildRequest(requestBody);
        executeRequest(request, callback);
    }

    /**
     * 使用 Base64 进行人脸比对
     */
    public void verifyByBase64(String base64Image1, String base64Image2, VerifyCallback callback) {
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("api_id", API_ID);
            jsonBody.put("api_secret", API_SECRET);
            jsonBody.put("image_base64_1", base64Image1);
            jsonBody.put("image_base64_2", base64Image2);
            jsonBody.put("compare_mode", 1);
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

    /**
     * 使用 Uri 进行人脸比对
     */
//    public void verifyByUris(Context context, Uri uri1, Uri uri2, VerifyCallback callback) {
//        try {
//            byte[] imageData1 = getBytesFromUri(context, uri1);
//            byte[] imageData2 = getBytesFromUri(context, uri2);
//
//            String base64Image1 = Base64.getEncoder().encodeToString(imageData1);
//            String base64Image2 = Base64.getEncoder().encodeToString(imageData2);
//
//            verifyByBase64(base64Image1, base64Image2, callback);
//
//        } catch (Exception e) {
//            callback.onError("读取图片失败: " + e.getMessage());
//        }
//    }

    /**
     * 使用 Bitmap 进行人脸比对（需要先将 Bitmap 转为字节数组）
     */
//    public void verifyByBitmaps(byte[] faceImageData, byte[] idCardImageData, VerifyCallback callback) {
//        String base64Image1 = Base64.getEncoder().encodeToString(faceImageData);
//        String base64Image2 = Base64.getEncoder().encodeToString(idCardImageData);
//        verifyByBase64(base64Image1, base64Image2, callback);
//    }

    private Request buildRequest(RequestBody requestBody) {
        return new Request.Builder()
                .url(API_URL)
                .addHeader("X-DF-API-ID", API_ID)
                .addHeader("X-DF-API-SECRET", API_SECRET)
                .post(requestBody)
                .build();
    }

    private void executeRequest(Request request, VerifyCallback callback) {
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Request failed: " + e.getMessage());
                // 尝试备用节点
                tryBackup(request, callback);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body() != null ? response.body().string() : "";
                Log.d(TAG, "Response: " + responseBody);

                try {
                    FaceVerifyResponse verifyResponse = gson.fromJson(responseBody, FaceVerifyResponse.class);

                    if (response.isSuccessful() && verifyResponse.isSuccess()) {
                        callback.onSuccess(verifyResponse);
                    } else {
                        String errorMsg = getErrorMessage(verifyResponse, response.code());
                        callback.onError(errorMsg);
                    }
                } catch (Exception e) {
                    callback.onError("解析失败: " + e.getMessage());
                }
            }
        });
    }

    private void tryBackup(Request originalRequest, VerifyCallback callback) {
        // 重新构建备用请求
        Request backupRequest = new Request.Builder()
                .url(API_URL_BACKUP)
                .headers(originalRequest.headers())
                .method(originalRequest.method(), originalRequest.body())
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
                    FaceVerifyResponse verifyResponse = gson.fromJson(responseBody, FaceVerifyResponse.class);
                    if (response.isSuccessful() && verifyResponse.isSuccess()) {
                        callback.onSuccess(verifyResponse);
                    } else {
                        callback.onError(getErrorMessage(verifyResponse, response.code()));
                    }
                } catch (Exception e) {
                    callback.onError("解析失败: " + e.getMessage());
                }
            }
        });
    }

    private byte[] getBytesFromUri(Context context, Uri uri) throws IOException {
        InputStream inputStream = context.getContentResolver().openInputStream(uri);
        return getBytes(inputStream);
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

    private String getErrorMessage(FaceVerifyResponse response, int httpCode) {
        if (response != null && response.getReason() != null) {
            return response.getReason();
        }

        switch (httpCode) {
            case 400: return "请求参数错误或图片检测失败";
            case 401: return "未授权或账号过期";
            case 403: return "无调用权限或超出限额";
            case 404: return "请求路径错误";
            case 500: return "服务器内部错误";
            default: return "识别失败，错误码: " + httpCode;
        }
    }
}