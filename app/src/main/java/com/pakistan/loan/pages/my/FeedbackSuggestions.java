package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityFeedbackSuggestionsBinding;
import com.pakistan.loan.model.HomeUploadData;
import com.pakistan.loan.model.feedbackSubmitQo;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.LoadingDialog; // 添加加载对话框
import com.pakistan.loan.utils.MyToast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FeedbackSuggestions extends AppCompatActivity {

    private ActivityFeedbackSuggestionsBinding binding;
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final String TAG = "FeedbackSuggestions";

    // 注意：这里对应布局文件中的 ID
    private ImageView ivSelectImage;  // 对应 btn_select_image
    private Button btnUpload;

    private Uri selectedImageUri;
    private String selectedImagePath;
    private String uploadedImageUrl; // 保存上传后的图片URL

    private Boolean submitBoolean = true;
    private LoadingDialog loadingDialog; // 加载对话框

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFeedbackSuggestionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 初始化加载对话框
        loadingDialog = new LoadingDialog(this, "上传中...");

        // 初始化视图
        initViews();

        // 设置状态栏
        setupStatusBar();

        // 设置点击事件
        setupClickListeners();
    }

    /**
     * 初始化视图
     */
    private void initViews() {
        ivSelectImage = findViewById(R.id.btn_select_image);
        btnUpload = findViewById(R.id.btn_submit);
    }

    /**
     * 设置状态栏
     */
    private void setupStatusBar() {
        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
    }

    /**
     * 设置点击事件
     */
    private void setupClickListeners() {
        // 选择图片按钮 - 点击选择图片
        if (ivSelectImage != null) {
            ivSelectImage.setOnClickListener(view -> checkPermissionAndSelectImage());
        }

        // 提交按钮
        btnUpload.setOnClickListener(view -> {
            if (submitBoolean) {
                submitBoolean = false;
                if (!binding.etTextarea.getText().toString().trim().isEmpty()) {
                    // 直接提交反馈，使用已经上传的图片URL
                    feedbackSubmit(uploadedImageUrl != null ? uploadedImageUrl : "");
                } else {
                    submitBoolean = true;
                    MyToast.showCustom(this, "请输入反馈内容");
                }
            }
        });
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (v != null && (v instanceof EditText)) {
                int[] location = new int[2];
                v.getLocationOnScreen(location);
                int x = location[0], y = location[1];
                if (!(ev.getRawX() > x && ev.getRawX() < x + v.getWidth()
                        && ev.getRawY() > y && ev.getRawY() < y + v.getHeight())) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    v.clearFocus();
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    /**
     * 检查并请求权限
     */
    private void checkPermissionAndSelectImage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        PERMISSION_REQUEST_CODE);
            } else {
                openImagePicker();
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        PERMISSION_REQUEST_CODE);
            } else {
                openImagePicker();
            }
        }
    }

    /**
     * 打开图片选择器
     */
    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                MyToast.showCustom(this, "需要存储权限才能选择图片");
                openAppPermissionSettings();
            }
        }
    }

    private void openAppPermissionSettings() {
        Intent intent = new Intent();
        intent.setAction(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            Intent settingsIntent = new Intent(android.provider.Settings.ACTION_SETTINGS);
            startActivity(settingsIntent);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            if (selectedImageUri != null) {

                // 显示选中的图片
                if (ivSelectImage != null) {
                    ivSelectImage.setImageURI(selectedImageUri);
                    ivSelectImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }

                // 获取图片路径
                selectedImagePath = getRealPathFromURI(selectedImageUri);

                // ★★★ 关键修改：选中图片后立即上传 ★★★
                uploadImage();
            }
        }
    }

    /**
     * 从URI获取真实文件路径
     */
    private String getRealPathFromURI(Uri contentUri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        try (Cursor cursor = getContentResolver().query(contentUri, projection, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                return cursor.getString(columnIndex);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return contentUri.getPath();
    }

    /**
     * 获取文件名
     */
    private String getFileName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                return cursor.getString(nameIndex);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "image_" + System.currentTimeMillis() + ".jpg";
    }

    /**
     * 压缩图片
     */
    private File compressImage(Uri imageUri) throws IOException {
        try (InputStream inputStream = getContentResolver().openInputStream(imageUri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);

            File tempFile = new File(getCacheDir(), "upload_temp_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(baos.toByteArray());
                fos.flush();
            }

            bitmap.recycle();
            return tempFile;
        }
    }

    /**
     * 上传图片到服务器
     */
    private void uploadImage() {
        if (selectedImageUri == null) {
            MyToast.showCustom(this, "请先选择图片");
            return;
        }

        // 显示加载对话框
        if (loadingDialog != null) {
            loadingDialog.show();
        }

        try {
            File imageFile = compressImage(selectedImageUri);
            String fileName = getFileName(selectedImageUri);

            // 使用 Retrofit 上传
            uploadImageWithRetrofit(imageFile, fileName);

        } catch (Exception e) {
            e.printStackTrace();
            if (loadingDialog != null) {
                loadingDialog.dismiss();
            }
            MyToast.showCustom(this, "处理图片失败: " + e.getMessage());
        }
    }

    /**
     * 使用 Retrofit 上传图片
     */
    private void uploadImageWithRetrofit(File imageFile, String fileName) {
        // 创建 RequestBody
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageFile);
        MultipartBody.Part body = MultipartBody.Part.createFormData("file", fileName, requestFile);
        System.out.println("wwwxxx" + body);

        // 调用上传接口
        apiService.homeUpload(body).enqueue(new Callback<ResultData<HomeUploadData>>() {
            @Override
            public void onResponse(Call<ResultData<HomeUploadData>> call, Response<ResultData<HomeUploadData>> response) {
                // 隐藏加载对话框
                if (loadingDialog != null) {
                    loadingDialog.dismiss();
                }
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    // 保存上传成功的图片URL
                    uploadedImageUrl = response.body().getData().getUrl();
                    // 提示上传成功
                    runOnUiThread(() -> {
                        MyToast.showCustom(FeedbackSuggestions.this, "图片上传成功");
                        // 可选：改变上传按钮状态
                        btnUpload.setEnabled(true);
                    });

                    Log.d(TAG, "图片上传成功，URL: " + uploadedImageUrl);
                } else {
                    runOnUiThread(() -> {
                        MyToast.showCustom(FeedbackSuggestions.this, "图片上传失败");
                    });
                }
                submitBoolean = true;
            }

            @Override
            public void onFailure(Call<ResultData<HomeUploadData>> call, Throwable t) {
                if (loadingDialog != null) {
                    loadingDialog.dismiss();
                }
                runOnUiThread(() -> {
                    MyToast.showCustom(FeedbackSuggestions.this, "图片上传失败: " + t.getMessage());
                });
                submitBoolean = true;
            }
        });
    }

    /**
     * 提交反馈
     */
    private void feedbackSubmit(String img) {
        String textarea = binding.etTextarea.getText().toString().trim();

        if (textarea.isEmpty()) {
            MyToast.showCustom(this, "请输入反馈内容");
            submitBoolean = true;
            return;
        }

        // 显示加载对话框（可选）
        if (loadingDialog != null) {
            loadingDialog.show();
        }

        feedbackSubmitQo data = feedbackSubmitQo.builder()
                .message(textarea)
                .image(img)
                .appId(AppConfig.APP_ID)
                .build();

        apiService.feedbackSubmit(data).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (loadingDialog != null) {
                    loadingDialog.dismiss();
                }

                if (Common.isValidReq(response)) {
                    MyToast.showCustom(FeedbackSuggestions.this, "提交成功");
                    finish();
                } else {
                    String errorMsg = response.body() != null ? response.body().getMsg() : "提交失败";
                    MyToast.showCustom(FeedbackSuggestions.this, errorMsg);
                }
                submitBoolean = true;
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                if (loadingDialog != null) {
                    loadingDialog.dismiss();
                }
                MyToast.showCustom(FeedbackSuggestions.this, "网络超时");
                submitBoolean = true;
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }
}