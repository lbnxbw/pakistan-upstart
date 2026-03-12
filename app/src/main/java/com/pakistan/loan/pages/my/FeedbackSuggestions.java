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

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityFeedbackSuggestionsBinding;
import com.pakistan.loan.model.feedbackSubmitQo;
import com.pakistan.loan.utils.Common;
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

    private ImageView ivPreview;
    private Button btnSelectImage, btnUpload;
    private Uri selectedImageUri;
    private String selectedImagePath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFeedbackSuggestionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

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
        // 从 binding 中获取控件
        ivPreview = binding.ivPreview; // 确保你的布局中有这个id
        btnSelectImage = binding.btnSelectImage; // 确保你的布局中有这个id
        btnUpload = binding.btnUpload; // 确保你的布局中有这个id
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
        // 提交按钮
        binding.btnSubmit.setOnClickListener(view -> feedbackSubmit());

        // 选择图片按钮
        if (btnSelectImage != null) {
            btnSelectImage.setOnClickListener(view -> checkPermissionAndSelectImage());
        }

        // 上传按钮
        if (btnUpload != null) {
            btnUpload.setOnClickListener(view -> uploadImage());
        }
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
     * 提交反馈
     */
    private void feedbackSubmit() {
        String textarea = binding.etTextarea.getText().toString().trim();

        if (textarea.isEmpty()) {
            MyToast.showCustom(this, "请输入反馈内容");
            return;
        }

        feedbackSubmitQo data = feedbackSubmitQo.builder()
                .message(textarea)
                .image(selectedImagePath != null ? selectedImagePath : "")
                .appId(AppConfig.APP_ID)
                .build();

        apiService.feedbackSubmit(data).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    MyToast.showCustom(FeedbackSuggestions.this, "提交成功");
                    finish();
                } else {
                    String errorMsg = response.body() != null ? response.body().getMsg() : "提交失败";
                    MyToast.showCustom(FeedbackSuggestions.this, errorMsg);
                }
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                MyToast.showCustom(FeedbackSuggestions.this, "网络超时");
            }
        });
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
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            if (selectedImageUri != null && ivPreview != null) {
                ivPreview.setVisibility(View.VISIBLE);
                ivPreview.setImageURI(selectedImageUri);

                if (btnUpload != null) {
                    btnUpload.setVisibility(View.VISIBLE);
                }

                selectedImagePath = getRealPathFromURI(selectedImageUri);
                Log.d(TAG, "Selected image path: " + selectedImagePath);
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

        if (btnUpload != null) {
            btnUpload.setEnabled(false);
            btnUpload.setText("上传中...");
        }

        try {
            File imageFile = compressImage(selectedImageUri);
            String fileName = getFileName(selectedImageUri);

            // 使用 Retrofit 的 apiService 上传，而不是自己创建 OkHttpClient
            // 这里需要你在 ApiService 中定义上传接口
            uploadImageWithRetrofit(imageFile, fileName);

        } catch (Exception e) {
            e.printStackTrace();
            if (btnUpload != null) {
                btnUpload.setEnabled(true);
                btnUpload.setText("上传图片");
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

        // 这里需要你在 ApiService 中定义上传接口
        // apiService.uploadImage(body).enqueue(...);

        // 临时使用原方法
        MyToast.showCustom(this, "请先定义上传接口");

        if (btnUpload != null) {
            btnUpload.setEnabled(true);
            btnUpload.setText("上传图片");
        }
    }
}