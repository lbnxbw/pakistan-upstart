package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.base.BaseActivity;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityFeedbackSuggestionsBinding;
import com.pakistan.loan.model.HomeUploadData;
import com.pakistan.loan.model.feedbackSubmitQo;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.home.HomeIdentity;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.LoadingDialog;
import com.pakistan.loan.utils.MyToast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FeedbackSuggestions extends BaseActivity {

    private ActivityFeedbackSuggestionsBinding binding;
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final int MAX_IMAGE_COUNT = 3;
    private static final String TAG = "FeedbackSuggestions";

    // 存储多张图片的URI和预览视图
    private List<Uri> selectedImageUris = new ArrayList<>();
    private List<String> uploadedImageUrls = new ArrayList<>();

    private ImageView ivSelectImage;
    private Button btnSubmit;
    private LinearLayout previewContainer;

    // 预定义的图片槽位
    private FrameLayout[] imageSlots = new FrameLayout[3];
    private ImageView[] imageViews = new ImageView[3];
    private ImageView[] deleteButtons = new ImageView[3];

    private Boolean submitBoolean = true;
    private DialogOrbitLoading loadingDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFeedbackSuggestionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

//        loadingDialog = new LoadingDialog(this, "上传中...");
        loadingDialog = new DialogOrbitLoading(this);

        initViews();
        setupStatusBar();
        setupClickListeners();

        binding.toolbar.setOnClickListener(view -> {
            finish();
        });

        binding.tvRightAction.setOnClickListener(view -> {
            Intent intent = new Intent(this, FeedList.class);
            startActivity(intent);
        });

        // 初始化图片槽位
        initImageSlots();
    }

    private void initViews() {
        ivSelectImage = findViewById(R.id.btn_select_image);
        btnSubmit = findViewById(R.id.btn_submit);
        previewContainer = findViewById(R.id.preview_container);
    }
    private void initImageSlots() {
        // 获取三个图片槽位
        imageSlots[0] = findViewById(R.id.image_slot_1);
        imageSlots[1] = findViewById(R.id.image_slot_2);
        imageSlots[2] = findViewById(R.id.image_slot_3);

        // 获取图片视图
        imageViews[0] = findViewById(R.id.image_1);
        imageViews[1] = findViewById(R.id.image_2);
        imageViews[2] = findViewById(R.id.image_3);

        // 获取删除按钮
        deleteButtons[0] = findViewById(R.id.delete_1);
        deleteButtons[1] = findViewById(R.id.delete_2);
        deleteButtons[2] = findViewById(R.id.delete_3);

        // 设置删除按钮点击事件
        for (int i = 0; i < deleteButtons.length; i++) {
            final int position = i;
            deleteButtons[i].setOnClickListener(v -> removeImage(position));
        }
    }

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

    private void setupClickListeners() {
        ivSelectImage.setOnClickListener(view -> {
            if (selectedImageUris.size() < MAX_IMAGE_COUNT) {
                checkPermissionAndSelectImage();
            } else {
                MyToast.showCustom(this,  getString(R.string.feedback_max_images, MAX_IMAGE_COUNT));
            }
        });

        btnSubmit.setOnClickListener(view -> {
            if (submitBoolean) {
                submitBoolean = false;
                if (!binding.etTextarea.getText().toString().trim().isEmpty()) {
                    uploadAllImages();
                } else {
                    submitBoolean = true;
                    MyToast.showCustom(this, getString(R.string.feedback_enter_content));
                }
            }
        });
    }

    /**
     * 更新图片预览（使用预定义的槽位）
     */
    private void updateImagePreviews() {
        // 先隐藏所有槽位和删除按钮
        for (int i = 0; i < imageSlots.length; i++) {
            imageSlots[i].setVisibility(View.GONE);
            deleteButtons[i].setVisibility(View.GONE);
        }

        // 显示已选择的图片
        for (int i = 0; i < selectedImageUris.size(); i++) {
            if (i < imageSlots.length) {
                imageSlots[i].setVisibility(View.VISIBLE);
                imageViews[i].setImageURI(selectedImageUris.get(i));
                deleteButtons[i].setVisibility(View.VISIBLE);
            }
        }

        // 更新上传按钮显示状态
        if (selectedImageUris.size() >= MAX_IMAGE_COUNT) {
            ivSelectImage.setVisibility(View.GONE);
        } else {
            ivSelectImage.setVisibility(View.VISIBLE);
        }
    }

    /**
     * 移除图片
     */
    private void removeImage(int position) {
        if (position >= 0 && position < selectedImageUris.size()) {
            selectedImageUris.remove(position);
            updateImagePreviews();
        }
    }

    /**
     * 上传所有图片
     */
    private void uploadAllImages() {
        if (selectedImageUris.isEmpty()) {
            // 没有图片，直接提交反馈
            feedbackSubmit("");
            return;
        }

        loadingDialog.show();

        try {
            List<MultipartBody.Part> imageParts = new ArrayList<>();

            // 记录每个图片的索引
            for (Uri uri : selectedImageUris) {
                File imageFile = compressImage(uri);
                String fileName = getFileName(uri);
                RequestBody requestBody = RequestBody.create(MediaType.parse("image/*"), imageFile);
                MultipartBody.Part part = MultipartBody.Part.createFormData("files", fileName, requestBody);
                imageParts.add(part);
            }

            apiService.homeUpload(imageParts).enqueue(new Callback<ResultData<HomeUploadData>>() {
                @Override
                public void onResponse(Call<ResultData<HomeUploadData>> call, Response<ResultData<HomeUploadData>> response) {
                    loadingDialog.dismiss();

                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        HomeUploadData uploadedData = response.body().getData();

                        if (uploadedData.getUrls() != null) {
                            uploadedImageUrls = uploadedData.getUrls();
                            String urlsString = String.join(",", uploadedImageUrls);
                            // 提交反馈
                            feedbackSubmit(urlsString);
                        }
                    } else {
                        String errorMsg = response.body() != null ? response.body().getMsg() : getString(R.string.feedback_upload_failed);
                        MyToast.showCustom(FeedbackSuggestions.this, errorMsg);
                        submitBoolean = true;
                    }
                }

                @Override
                public void onFailure(Call<ResultData<HomeUploadData>> call, Throwable t) {
                    loadingDialog.dismiss();
                    MyToast.showCustom(FeedbackSuggestions.this, getString(R.string.feedback_network_failed));
                    submitBoolean = true;
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            loadingDialog.dismiss();
            MyToast.showCustom(this, getString(R.string.feedback_image_processing_failed, e.getMessage()));
            submitBoolean = true;
        }
    }

    /**
     * 提交反馈
     */
    private void feedbackSubmit(String imageUrls) {
        String textarea = binding.etTextarea.getText().toString().trim();

        if (textarea.isEmpty()) {
            MyToast.showCustom(this, getString(R.string.feedback_enter_content));
            submitBoolean = true;
            return;
        }
        loadingDialog.show();
        feedbackSubmitQo data = feedbackSubmitQo.builder()
                .message(textarea)
                .image(imageUrls)
                .appId(AppConfig.APP_ID)
                .build();

        apiService.feedbackSubmit(data).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                loadingDialog.dismiss();

                if (Common.isValidReq(response)) {
                    MyToast.showCustom(FeedbackSuggestions.this, getString(R.string.feedback_submit_success));
                    finish();
                } else {
                    String errorMsg = response.body() != null ? response.body().getMsg() : getString(R.string.feedback_submit_failed);
                    MyToast.showCustom(FeedbackSuggestions.this, errorMsg);
                }
                submitBoolean = true;
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                loadingDialog.dismiss();
                MyToast.showCustom(FeedbackSuggestions.this, getString(R.string.feedback_network_timeout));
                submitBoolean = true;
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
                MyToast.showCustom(this, getString(R.string.feedback_storage_permission_required));
//                openAppPermissionSettings();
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
            Uri selectedImageUri = data.getData();
            if (selectedImageUri != null && selectedImageUris.size() < MAX_IMAGE_COUNT) {
                selectedImageUris.add(selectedImageUri);
                updateImagePreviews();
            }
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

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }
}