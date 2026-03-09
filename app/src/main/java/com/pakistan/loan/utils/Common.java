package com.pakistan.loan.utils;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.os.Build;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.luck.picture.lib.BuildConfig;
import com.luck.picture.lib.basic.PictureSelector;
import com.luck.picture.lib.config.SelectMimeType;
import com.luck.picture.lib.entity.LocalMedia;
import com.luck.picture.lib.interfaces.OnResultCallbackListener;
import com.pakistan.loan.api.ResultData;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Common {

    public static <T> boolean isValidReq(Response<ResultData<T>> response) {
        return response.isSuccessful() && response.body() != null && response.body().getCode().equals(200);
    }

    /**
     * 获取当前apk的版本号
     *
     * @param mContext
     * @return
     */
    public static int getVersionCode(Context mContext) {
        int versionCode = 0;
        try {
            //获取软件版本号，对应AndroidManifest.xml下android:versionCode
            versionCode = mContext.getPackageManager().
                    getPackageInfo(mContext.getPackageName(), 0).versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return versionCode;
    }

    /**
     * 获取当前apk的版本名
     *
     * @param context 上下文
     * @return
     */
    public static String getVersionName(Context context) {
        String versionName = "";
        try {
            //获取软件版本号，对应AndroidManifest.xml下android:versionName
            versionName = context.getPackageManager().
                    getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return versionName;
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        // 中国大陆手机号正则：1开头 + 10位数字
        String regex = "^1[3-9]\\d{9}$";
        return phone.matches(regex);
    }

    public static int dp2px(Context context, int dp) {
        return (int) (dp * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static int getStatusBarHeight(Context context) {
        int result = 0;
        int resourceId = context.getResources()
                .getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = context.getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }

    public static void setRecyclerViewSpacing(RecyclerView recyclerView, int spanCount, int spacing) {
        recyclerView.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                                       @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {

                int position = parent.getChildAdapterPosition(view); // item position
                int column = position % spanCount; // 当前列

                int totalCount = state.getItemCount();
                int rowCount = (int) Math.ceil((double) totalCount / spanCount); // 总行数
                int row = position / spanCount; // 当前行

                // 左右间距平均分配
                outRect.left = spacing - column * spacing / spanCount;
                outRect.right = (column + 1) * spacing / spanCount;

                // 上间距固定
                outRect.top = spacing;

                // 底部：最后一行不加
                if (row == 0 || row == rowCount - 1) {
                    outRect.bottom = 0;
                } else {
                    outRect.bottom = spacing;
                }
            }
        });
    }

    public static String formatMoney(Object value) {
        if (value == null) return "0";

        double cellValue;

        try {
            if (value instanceof Number) {
                cellValue = ((Number) value).doubleValue();
            } else {
                cellValue = Double.parseDouble(value.toString());
            }
        } catch (Exception e) {
            return "0";
        }

        // 亿：保留 2 位（截断）
        if (cellValue >= 100_000_000) {
            return truncateDecimal(cellValue / 100_000_000d, 2) + "亿";
        }

        // 万：保留 4 位（截断）
        if (cellValue >= 10_000) {
            return truncateDecimal(cellValue / 10_000d, 4) + "万";
        }

        // 小于一万：原样返回（去掉 .0）
        if (cellValue == (long) cellValue) {
            return String.valueOf((long) cellValue);
        }
        return String.valueOf(cellValue);
    }

    /**
     * 截断小数（不四舍五入）
     */
    private static String truncateDecimal(double num, int decimalPlaces) {
        BigDecimal bd = new BigDecimal(String.valueOf(num));
        bd = bd.setScale(decimalPlaces, RoundingMode.DOWN);
        return bd.toPlainString();
    }

    public interface UploadCallback {
        void onSuccess(String url);   // 上传成功，返回图片 URL

        void onFailure(String error); // 上传失败，返回错误信息
    }

    public static void openMatisseWithPermission(Activity activity, UploadCallback callback) {
        List<String> permissionList = new ArrayList<>();

        // 相机权限
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            permissionList.add(Manifest.permission.CAMERA);
        }

        // 存储/照片权限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+
            if (ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionList.add(Manifest.permission.READ_MEDIA_IMAGES);
            }
        } else {
            // Android 12及以下
            if (ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionList.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
        }

        if (!permissionList.isEmpty()) {
            // 申请权限
            ActivityCompat.requestPermissions(activity,
                    permissionList.toArray(new String[0]), 100);
        } else {
            callback.onSuccess("");
        }
    }

    public interface MatisseCallback {
        void onSuccess(String url);   // 上传成功，返回图片 URL

        void onFailure(String error); // 上传失败，返回错误信息
    }

    public static void openMatisse(Activity activity, MatisseCallback matisseCallback) {
        PictureSelector.create(activity)
                .openGallery(SelectMimeType.ofImage())
                .setImageEngine(GlideEngine.createGlideEngine()) // ✅ 必须设置图片加载引擎！
                .setMaxSelectNum(1)
                .isDisplayCamera(true)
                .forResult(new OnResultCallbackListener<LocalMedia>() {
                    @Override
                    public void onResult(ArrayList<LocalMedia> result) {

                        if (result.isEmpty()) return;

                        LocalMedia media = result.get(0);

                        // PictureSelector 新版推荐用这个
                        String path = media.getRealPath();

                        File file = new File(path);

                        RequestBody requestBody =
                                RequestBody.create(file, MediaType.parse("image/*"));

                        MultipartBody.Part body =
                                MultipartBody.Part.createFormData("file", file.getName(), requestBody);

//                        apiService.uploadImage(body).enqueue(new Callback<ResultData<UploadImageVO>>() {
//                            @Override
//                            public void onResponse(Call<ResultData<UploadImageVO>> call, Response<ResultData<UploadImageVO>> response) {
//                                if(response.body().getData() != null){
//                                    matisseCallback.onSuccess(response.body().getData().getOriginUrl());
//                                }
//                            }
//
//                            @Override
//                            public void onFailure(Call<ResultData<UploadImageVO>> call, Throwable t) {
//                                matisseCallback.onFailure(t.getMessage());
//                            }
//                        });
                    }

                    @Override
                    public void onCancel() {
                        Log.d("选择结果", "取消选择");
                    }
                });
    }

}
