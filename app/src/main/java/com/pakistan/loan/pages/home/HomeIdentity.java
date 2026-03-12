package com.pakistan.loan.pages.home;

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
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityHomeIdentityBinding;
import com.pakistan.loan.model.HomeUploadData;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.LoadingDialog;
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

public class HomeIdentity extends AppCompatActivity {

    private ActivityHomeIdentityBinding binding;
    private static final int PICK_FRONT_IMAGE_REQUEST = 1;
    private static final int PICK_BACK_IMAGE_REQUEST = 2;
    private static final int PICK_HANDHELD_IMAGE_REQUEST = 3;
    private static final int PERMISSION_REQUEST_CODE = 100;

    // 三张图片的URI
    private Uri frontImageUri;
    private Uri backImageUri;
    private Uri handheldImageUri;

    // 三张图片的上传结果URL
    private String frontImageUrl;
    private String backImageUrl;
    private String handheldImageUrl;

    // 视图控件
    private LinearLayout idCardFront;
    private LinearLayout idCardReverse;
    private LinearLayout idCardHandheld;

    private ImageView cardFrontImg;
    private ImageView cardFrontIcon;
    private ImageView cardReverseImg;
    private ImageView cardReverseIcon;
    private ImageView cardHandheldImg;
    private ImageView cardHandheldIcon;

    private LoadingDialog loadingDialog;
    private int currentUploadType = 0; // 0:正面, 1:反面, 2:手持

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHomeIdentityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 初始化加载对话框
        loadingDialog = new LoadingDialog(this, "上传中...");

        // 设置状态栏
        setupStatusBar();

        // 初始化视图
        initViews();

        // 设置点击事件
        setupClickListeners();

        // 返回按钮
        binding.toolbar.setOnClickListener(v -> finish());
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
     * 初始化视图 - 使用你布局中的ID
     */
    private void initViews() {
        // 获取三个点击区域
        idCardFront = findViewById(R.id.id_card_front);
        idCardReverse = findViewById(R.id.id_card_reverse);
        idCardHandheld = findViewById(R.id.id_card_handheld);

        // 获取正面身份证的图片和图标
        cardFrontImg = findViewById(R.id.card_front_img);
        cardFrontIcon = findViewById(R.id.card_front_icon);

        // 获取反面身份证的图片和图标
        cardReverseImg = findViewById(R.id.card_reverse_img);
        cardReverseIcon = findViewById(R.id.card_reverse_icon);

        // 获取手持身份证的图片和图标
        cardHandheldImg = findViewById(R.id.card_handheld_img);
        cardHandheldIcon = findViewById(R.id.card_handheld_icon);
    }

    /**
     * 设置点击事件
     */
    private void setupClickListeners() {
        // 正面身份证点击
        idCardFront.setOnClickListener(v -> {
            currentUploadType = 0;
            checkPermissionAndSelectImage(PICK_FRONT_IMAGE_REQUEST);
        });

        // 反面身份证点击
        idCardReverse.setOnClickListener(v -> {
            currentUploadType = 1;
            checkPermissionAndSelectImage(PICK_BACK_IMAGE_REQUEST);
        });

        // 手持身份证点击
        idCardHandheld.setOnClickListener(v -> {
            currentUploadType = 2;
            checkPermissionAndSelectImage(PICK_HANDHELD_IMAGE_REQUEST);
        });

        // 下一步按钮 - 三张图片一起上传
        binding.information.setOnClickListener(v -> {
            if (checkAllImagesSelected()) {
                uploadAllImages();
            } else {
                MyToast.showCustom(this, "请先上传三张身份证照片");
            }
        });
    }

    /**
     * 更新ImageView显示选中的图片，并隐藏相机图标
     */
    private void updateCardImage(int cardType, Uri imageUri) {
        switch (cardType) {
            case 0: // 正面
                if (cardFrontImg != null) {
                    cardFrontImg.setImageURI(imageUri);
                    cardFrontImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }
                if (cardFrontIcon != null) {
                    cardFrontIcon.setVisibility(View.GONE);
                }
                break;
            case 1: // 反面
                if (cardReverseImg != null) {
                    cardReverseImg.setImageURI(imageUri);
                    cardReverseImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }
                if (cardReverseIcon != null) {
                    cardReverseIcon.setVisibility(View.GONE);
                }
                break;
            case 2: // 手持
                if (cardHandheldImg != null) {
                    cardHandheldImg.setImageURI(imageUri);
                    cardHandheldImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }
                if (cardHandheldIcon != null) {
                    cardHandheldIcon.setVisibility(View.GONE);
                }
                break;
        }
    }

    /**
     * 检查三张图片是否都已选择
     */
    private boolean checkAllImagesSelected() {
        return frontImageUri != null && backImageUri != null && handheldImageUri != null;
    }

    /**
     * 检查并请求权限
     */
    private void checkPermissionAndSelectImage(int requestCode) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        PERMISSION_REQUEST_CODE);
            } else {
                openImagePicker(requestCode);
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        PERMISSION_REQUEST_CODE);
            } else {
                openImagePicker(requestCode);
            }
        }
    }

    /**
     * 打开图片选择器
     */
    private void openImagePicker(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, requestCode);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 权限获取后根据当前类型重新选择
                switch (currentUploadType) {
                    case 0:
                        openImagePicker(PICK_FRONT_IMAGE_REQUEST);
                        break;
                    case 1:
                        openImagePicker(PICK_BACK_IMAGE_REQUEST);
                        break;
                    case 2:
                        openImagePicker(PICK_HANDHELD_IMAGE_REQUEST);
                        break;
                }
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
        if (resultCode == RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                switch (requestCode) {
                    case PICK_FRONT_IMAGE_REQUEST:
                        frontImageUri = selectedImageUri;
                        updateCardImage(0, selectedImageUri);
                        break;
                    case PICK_BACK_IMAGE_REQUEST:
                        backImageUri = selectedImageUri;
                        updateCardImage(1, selectedImageUri);
                        break;
                    case PICK_HANDHELD_IMAGE_REQUEST:
                        handheldImageUri = selectedImageUri;
                        updateCardImage(2, selectedImageUri);
                        break;
                }
            }
        }
    }

    /**
     * 上传所有三张图片
     */
    private void uploadAllImages() {
        loadingDialog.show();
        uploadFrontImage();
    }

    /**
     * 上传正面身份证
     */
    private void uploadFrontImage() {
        if (frontImageUri == null) {
            uploadBackImage();
            return;
        }

        try {
            File imageFile = compressImage(frontImageUri);
            String fileName = getFileName(frontImageUri);
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageFile);
            MultipartBody.Part body = MultipartBody.Part.createFormData("file", fileName, requestFile);

            apiService.homeUpload(body).enqueue(new Callback<ResultData<HomeUploadData>>() {
                @Override
                public void onResponse(Call<ResultData<HomeUploadData>> call, Response<ResultData<HomeUploadData>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        frontImageUrl = response.body().getData().getUrl();
                        Log.d("HomeIdentity", "正面图片上传成功: " + frontImageUrl);
                    }
                    uploadBackImage();
                }

                @Override
                public void onFailure(Call<ResultData<HomeUploadData>> call, Throwable t) {
                    Log.e("HomeIdentity", "正面图片上传失败: " + t.getMessage());
                    uploadBackImage();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            uploadBackImage();
        }
    }

    /**
     * 上传反面身份证
     */
    private void uploadBackImage() {
        if (backImageUri == null) {
            uploadHandheldImage();
            return;
        }

        try {
            File imageFile = compressImage(backImageUri);
            String fileName = getFileName(backImageUri);
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageFile);
            MultipartBody.Part body = MultipartBody.Part.createFormData("file", fileName, requestFile);

            apiService.homeUpload(body).enqueue(new Callback<ResultData<HomeUploadData>>() {
                @Override
                public void onResponse(Call<ResultData<HomeUploadData>> call, Response<ResultData<HomeUploadData>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        backImageUrl = response.body().getData().getUrl();
                        Log.d("HomeIdentity", "反面图片上传成功: " + backImageUrl);
                    }
                    uploadHandheldImage();
                }

                @Override
                public void onFailure(Call<ResultData<HomeUploadData>> call, Throwable t) {
                    Log.e("HomeIdentity", "反面图片上传失败: " + t.getMessage());
                    uploadHandheldImage();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            uploadHandheldImage();
        }
    }

    /**
     * 上传手持身份证
     */
    private void uploadHandheldImage() {
        if (handheldImageUri == null) {
            allUploadsComplete();
            return;
        }

        try {
            File imageFile = compressImage(handheldImageUri);
            String fileName = getFileName(handheldImageUri);
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageFile);
            MultipartBody.Part body = MultipartBody.Part.createFormData("file", fileName, requestFile);

            apiService.homeUpload(body).enqueue(new Callback<ResultData<HomeUploadData>>() {
                @Override
                public void onResponse(Call<ResultData<HomeUploadData>> call, Response<ResultData<HomeUploadData>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        handheldImageUrl = response.body().getData().getUrl();
                        Log.d("HomeIdentity", "手持图片上传成功: " + handheldImageUrl);
                    }
                    allUploadsComplete();
                }

                @Override
                public void onFailure(Call<ResultData<HomeUploadData>> call, Throwable t) {
                    Log.e("HomeIdentity", "手持图片上传失败: " + t.getMessage());
                    allUploadsComplete();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            allUploadsComplete();
        }
    }

    /**
     * 所有图片上传完成
     */
    private void allUploadsComplete() {
        loadingDialog.dismiss();

        System.out.println("xxxxxwww" + frontImageUrl);
        System.out.println("xxxxxwww" + backImageUrl);
        System.out.println("xxxxxwww" + backImageUrl);
        if (frontImageUrl != null && backImageUrl != null && handheldImageUrl != null) {
            MyToast.showCustom(this, "所有图片上传成功");
//            private String frontImageUrl;
//            private String backImageUrl;
//            private String handheldImageUrl;
            // 跳转到下一个页面
            Intent intent = new Intent(HomeIdentity.this, Information.class);
            intent.putExtra("front_image_url", frontImageUrl);      // 正面图片URL
            intent.putExtra("back_image_url", backImageUrl);        // 反面图片URL
            intent.putExtra("handheld_image_url", handheldImageUrl); // 手持图片URL
            startActivity(intent);
        } else {
            MyToast.showCustom(this, "部分图片上传失败，请重试");
        }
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }
}