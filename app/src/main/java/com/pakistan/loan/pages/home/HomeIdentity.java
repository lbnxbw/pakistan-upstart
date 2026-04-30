package com.pakistan.loan.pages.home;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityHomeIdentityBinding;
import com.pakistan.loan.model.HomeUploadData;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.liveDetection.LivenessActivity;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.OcrResponse;
import com.pakistan.loan.utils.OcrService;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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

    // OCR识别结果
    private OcrResponse.CardInfo ocrCardInfo;
    private String cardType;
    private String cardSide;
    private boolean ocrCompleted = false;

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

    // OCR 结果显示
    private TextView tvOcrStatus;
    private TextView tvOcrResult;

    private DialogOrbitLoading loadingDialog;
    private int currentUploadType = 0; // 0:正面, 1:反面, 2:手持

    private OcrService ocrService;
    private ExecutorService executorService;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHomeIdentityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 初始化服务
        ocrService = new OcrService();
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        // 初始化加载对话框
        loadingDialog = new DialogOrbitLoading(this);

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

        // 初始化 OCR 结果显示控件（需要在布局中添加，如果没有可以先注释）
        // tvOcrStatus = findViewById(R.id.tv_ocr_status);
        // tvOcrResult = findViewById(R.id.tv_ocr_result);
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

        // 下一步按钮 - 三张图片一起上传，然后进行OCR识别
        binding.information.setOnClickListener(v -> {
            if (ClickUtils.isFastClick(1000)) {
                return;
            }
            if (checkAllImagesSelected()) {
                uploadAllImages();
            } else {
                MyToast.showCustom(this, getString(R.string.toast_upload_all_images_first));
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
                MyToast.showCustom(this, getString(R.string.toast_storage_permission_required));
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
     * 上传所有三张图片 - 一次上传
     */
    private void uploadAllImages() {
        // 检查三张图片是否都已选择
        if (!checkAllImagesSelected()) {
            MyToast.showCustom(this, getString(R.string.toast_upload_all_images_first));
            return;
        }

        loadingDialog.show();

        try {
            // 创建 MultipartBody.Part 列表
            List<MultipartBody.Part> imageParts = new ArrayList<>();

            // 添加三张图片到列表
            addImagePart(imageParts, frontImageUri);
            addImagePart(imageParts, backImageUri);
            addImagePart(imageParts, handheldImageUri);

            // 调用上传接口（一次上传所有图片）
            apiService.homeUpload(imageParts).enqueue(new Callback<ResultData<HomeUploadData>>() {
                @Override
                public void onResponse(Call<ResultData<HomeUploadData>> call, Response<ResultData<HomeUploadData>> response) {

                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        HomeUploadData uploadedImages = response.body().getData();
                        // 根据返回的图片列表顺序赋值
                        if (uploadedImages.getUrls().size() >= 3) {
                            frontImageUrl = uploadedImages.getUrls().get(0);
                            backImageUrl = uploadedImages.getUrls().get(1);
                            handheldImageUrl = uploadedImages.getUrls().get(2);
                            // 图片上传成功，正在识别身份证...
                            MyToast.showCustom(HomeIdentity.this, getString(R.string.uploading_and_recognizing));

                            // 先识别 背面
                            // 上传成功后，对正面图片进行 OCR 识别
                            performOcrOnFrontImage(frontImageUrl);
                        }
                    } else {
                        String errorMsg = response.body() != null ? response.body().getMsg() : getString(R.string.toast_upload_failed);
                        loadingDialog.dismiss();
                        MyToast.showCustom(HomeIdentity.this, errorMsg);
                    }
                }

                @Override
                public void onFailure(Call<ResultData<HomeUploadData>> call, Throwable t) {
                    loadingDialog.dismiss();
                    MyToast.showCustom(HomeIdentity.this, getString(R.string.toast_network_failed));
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            loadingDialog.dismiss();
            MyToast.showCustom(this, getString(R.string.toast_image_processing_failed));
        }
    }

    /**
     * 对正面身份证图片进行 OCR 识别
     * @param imageUrl 图片的网络URL
     */
    private void performOcrOnFrontImage(String imageUrl) {
        executorService.execute(() -> {
            try {
                // 从网络URL下载图片到本地
                String localImagePath = downloadImageToFile(imageUrl);

                if (localImagePath != null) {
                    // 调用 OCR 识别
                    ocrService.recognizeByFile(localImagePath, new OcrService.OcrCallback() {
                        @Override
                        public void onSuccess(OcrResponse response) {
                            if (response.getResults() != null && !response.getResults().isEmpty()) {
                                OcrResponse.Result result = response.getResults().get(0);
                                ocrCardInfo = result.getCardInfo();
                                cardType = result.getCardType();
                                cardSide = result.getCardSide();
                                ocrCompleted = true;

                                runOnUiThread(() -> {
                                    loadingDialog.dismiss();
                                    displayOcrResult(ocrCardInfo);
                                    // 跳转到下一个页面
                                    goToNextPage();
                                });
                            } else {
                                runOnUiThread(() -> {
                                    loadingDialog.dismiss();
                                    // 未识别到身份证信息，请重新上传身份证正面
                                    MyToast.showCustom(HomeIdentity.this, getString(R.string.id_card_front_not_recognized));
                                    // 即使识别失败也可以继续
                                    goToNextPage();
                                });
                            }
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> {
                                loadingDialog.dismiss();
                                // 身份证识别失败
                                MyToast.showCustom(HomeIdentity.this, getString(R.string.id_card_recognition_failed) + error);
                                // 即使识别失败也可以继续
                                goToNextPage();
                            });
                        }
                    });
                } else {
                    runOnUiThread(() -> {
                        loadingDialog.dismiss();
                        // 图片下载失败
                        MyToast.showCustom(HomeIdentity.this, getString(R.string.image_download_failed));
                        goToNextPage();
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    loadingDialog.dismiss();
                    // 识别异常
                    MyToast.showCustom(HomeIdentity.this, getString(R.string.recognition_error) + e.getMessage());
                    goToNextPage();
                });
            }
        });
    }
    /**
     * 对反面身份证图片进行 OCR 识别
     * @param imageUrl 图片的网络URL
     */
    private void performOcrOnbackImage(String imageUrl) {
        loadingDialog.show();
        executorService.execute(() -> {
            try {
                // 从网络URL下载图片到本地
                String localImagePath = downloadImageToFile(imageUrl);

                if (localImagePath != null) {
                    // 调用 OCR 识别
                    ocrService.recognizeByFile(localImagePath, new OcrService.OcrCallback() {
                        @Override
                        public void onSuccess(OcrResponse response) {
                            if (response.getResults() != null && !response.getResults().isEmpty()) {
                                OcrResponse.Result result = response.getResults().get(0);
                                String cardSides = result.getCardSide();
                                System.out.println("==反面" + cardSides);
                                if (cardSides.equals("back")) {
                                    Intent intent = new Intent(HomeIdentity.this, LivenessActivity.class);
                                    // 传递OCR识别结果
                                    intent.putExtra("id_card_image_url", frontImageUrl);
                                    intent.putExtra("front_image_url", frontImageUrl);
                                    intent.putExtra("back_image_url", backImageUrl);
                                    intent.putExtra("handheld_image_url", handheldImageUrl);

                                    intent.putExtra("ocr_type", cardType);
                                    intent.putExtra("ocr_id_number", nullToEmpty(ocrCardInfo.getIdNumber()));
                                    intent.putExtra("ocr_name", nullToEmpty(ocrCardInfo.getName()));
                                    intent.putExtra("ocr_name_ur", nullToEmpty(ocrCardInfo.getNameUrdu()));
                                    intent.putExtra("ocr_father_name", nullToEmpty(ocrCardInfo.getFatherName()));
                                    intent.putExtra("ocr_birthday", nullToEmpty(ocrCardInfo.getBirthday()));
                                    intent.putExtra("ocr_gender", nullToEmpty(ocrCardInfo.getGender()));
                                    intent.putExtra("ocr_issue_date", nullToEmpty(ocrCardInfo.getIssueDate()));
                                    intent.putExtra("ocr_expiry_date", nullToEmpty(ocrCardInfo.getExpiryDate()));
                                    intent.putExtra("ocr_country_of_stay", nullToEmpty(ocrCardInfo.getCountryOfStay()));
                                    startActivity(intent);
                                }
                            } else {
                                runOnUiThread(() -> {
                                    loadingDialog.dismiss();
                                    // 未识别到身份证信息，请重新上传身份证正面
                                    MyToast.showCustom(HomeIdentity.this, getString(R.string.id_card_back_not_recognized));
                                });
                            }
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> {
                                loadingDialog.dismiss();
                                // 身份证识别失败
                                MyToast.showCustom(HomeIdentity.this, getString(R.string.id_card_back_not_recognized));
                            });
                        }
                    });
                } else {
                    runOnUiThread(() -> {
                        loadingDialog.dismiss();
                        // 图片下载失败
                        MyToast.showCustom(HomeIdentity.this, getString(R.string.image_download_failed));
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    loadingDialog.dismiss();
                    // 识别异常
                    MyToast.showCustom(HomeIdentity.this, getString(R.string.recognition_error) + e.getMessage());
                });
            }
        });
    }
    /**
     * 从网络URL下载图片到本地
     */
    private String downloadImageToFile(String imageUrl) throws Exception {
        URL url = new URL(imageUrl);
        InputStream inputStream = url.openStream();

        String fileName = "ocr_image_" + System.currentTimeMillis() + ".jpg";
        File tempFile = new File(getCacheDir(), fileName);

        FileOutputStream fos = new FileOutputStream(tempFile);
        byte[] buffer = new byte[4096];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            fos.write(buffer, 0, len);
        }
        fos.close();
        inputStream.close();

        return tempFile.getAbsolutePath();
    }

    /**
     * 显示OCR识别结果
     */
    private void displayOcrResult(OcrResponse.CardInfo info) {
        if (info == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("sucess：\n");
        sb.append(nullToEmpty(info.getName())).append("\n");
        sb.append(nullToEmpty(info.getIdNumber())).append("\n");
        sb.append(nullToEmpty(info.getGender())).append("\n");
        sb.append(nullToEmpty(info.getBirthday())).append("\n");

        if (!TextUtils.isEmpty(info.getFatherName())) {
            sb.append(info.getFatherName()).append("\n");
        }

        Log.d("HomeIdentity", sb.toString());

        // 保存识别结果到 SharedPreferences
        saveOcrResult(info);
    }

    /**
     * 保存OCR识别结果
     */
    private void saveOcrResult(OcrResponse.CardInfo info) {
        getSharedPreferences("loan_app", MODE_PRIVATE)
                .edit()
                .putString("ocr_name", nullToEmpty(info.getName()))
                .putString("ocr_id_number", nullToEmpty(info.getIdNumber()))
                .putString("ocr_gender", nullToEmpty(info.getGender()))
                .putString("ocr_birthday", nullToEmpty(info.getBirthday()))
                .putString("ocr_father_name", nullToEmpty(info.getFatherName()))
                .putBoolean("ocr_completed", true)
                .apply();
    }

    /**
     * 跳转到下一个页面
     */
    private void goToNextPage() {
        if (cardType == null || ocrCardInfo.getIdNumber() == null || ocrCardInfo.getNameUrdu() == null || ocrCardInfo.getBirthday() == null || ocrCardInfo.getGender() == null) {
            MyToast.showCustom(HomeIdentity.this, getString(R.string.ocr_front_failed));
            return;
        }
          performOcrOnbackImage(backImageUrl);
//        System.out.println("=>>> 卡片类型" + cardType);
//        System.out.println("=>>> 卡片面" + cardSide);
//        System.out.println("=>>> 身份证号" + nullToEmpty(ocrCardInfo.getIdNumber()));
//        System.out.println("=>>> 姓名" + nullToEmpty(ocrCardInfo.getName()));
//        System.out.println("=>>> 姓名(乌尔都)" + nullToEmpty(ocrCardInfo.getNameUrdu()));
//        System.out.println("=>>> 父亲姓名" + nullToEmpty(ocrCardInfo.getFatherName()));
//        System.out.println("=>>> 出生日期" + nullToEmpty(ocrCardInfo.getBirthday()));
//        System.out.println("=>>> 性别" + nullToEmpty(ocrCardInfo.getGender()));
//        System.out.println("=>>> 签发日期" + nullToEmpty(ocrCardInfo.getIssueDate()));
//        System.out.println("=>>> 有效期至" + nullToEmpty(ocrCardInfo.getExpiryDate()));
//        System.out.println("=>>> 居住国家" + nullToEmpty(ocrCardInfo.getCountryOfStay()));
    }
    /**
     * 辅助方法：添加图片到列表
     */
    private void addImagePart(List<MultipartBody.Part> parts, Uri imageUri) throws IOException {
        if (imageUri != null) {
            File imageFile = compressImage(imageUri);
            String fileName = getFileName(imageUri);
            RequestBody requestBody = RequestBody.create(MediaType.parse("image/*"), imageFile);
            MultipartBody.Part part = MultipartBody.Part.createFormData("files", fileName, requestBody);
            parts.add(part);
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

    private String nullToEmpty(String str) {
        return TextUtils.isEmpty(str) ? "" : str;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}