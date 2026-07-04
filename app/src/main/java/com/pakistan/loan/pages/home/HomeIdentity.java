package com.pakistan.loan.pages.home;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.appcompat.app.AlertDialog;

import com.google.gson.Gson;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityHomeIdentityBinding;
import com.pakistan.loan.model.HomeUploadData;
import com.pakistan.loan.model.IsAppAuthQo;
import com.pakistan.loan.model.ReportPermissionQo;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.liveDetection.LivenessActivity;
import com.pakistan.loan.utils.CalendarEventInfo;
import com.pakistan.loan.utils.CalendarHelper;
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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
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

    // 压缩配置
    private static final int COMPRESS_QUALITY = 70;      // 压缩质量 70%
    private static final int COMPRESS_MAX_SIZE = 1080;   // 最大尺寸 1080px

    // 相机请求码
    private static final int CAMERA_FRONT_REQUEST = 1001;
    private static final int CAMERA_BACK_REQUEST = 1002;
    private static final int CAMERA_HANDHELD_REQUEST = 1003;
    private static final int CAMERA_WORK_REQUEST = 1004;

    // 权限请求码
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 101;
    private static final int REQUEST_READ_CALENDAR = 100;

    // 当前拍照类型
    private int currentCameraType = 0; // 0:正面, 1:反面, 2:手持, 3:工作证

    // 照片文件路径
    private String currentPhotoPath;

    // 三张图片的本地文件路径
    private File frontImageFile;
    private File backImageFile;
    private File handheldImageFile;
//    private File workImageFile;

    // 三张图片的上传结果URL
    private String frontImageUrl;
    private String backImageUrl;
    private String handheldImageUrl;
//    private String workImageUrl;

    // OCR识别结果
    private OcrResponse.CardInfo ocrCardInfo;
    private OcrResponse.CardInfo ocrBackInfo;
    private String cardType;
    private String cardSide;
    private boolean ocrCompleted = false;

    // 视图控件
    private LinearLayout idCardFront;
    private LinearLayout idCardReverse;
    private LinearLayout idCardHandheld;
    //    private LinearLayout idCardWork;
    private ImageView cardFrontImg;
    private ImageView cardFrontIcon;
    private ImageView cardReverseImg;
    //    private ImageView cardWorkImg;
    private ImageView cardReverseIcon;
    private ImageView cardHandheldImg;
    private ImageView cardHandheldIcon;
//    private ImageView cardWorkIcon;

    private DialogOrbitLoading loadingDialog;
    private OcrService ocrService;
    private ExecutorService executorService;
    private Handler mainHandler;
    private IsAppAuthQo isAppAuthData;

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

        isAppAuth();
    }

    private void isAppAuth() {
        apiService.isAppAuth().enqueue(new Callback<ResultData<IsAppAuthQo>>() {
            @Override
            public void onResponse(Call<ResultData<IsAppAuthQo>> call, Response<ResultData<IsAppAuthQo>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    isAppAuthData = response.body().getData();
                    if (isAppAuthData.getIsReportCalendar() == 0) {
                        requestCalendarPermission();
                    }
                }
            }
            @Override
            public void onFailure(Call<ResultData<IsAppAuthQo>> call, Throwable t) {
            }
        });
    }

    // ==================== 日历权限相关 ====================
    private void requestCalendarPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_CALENDAR}, REQUEST_READ_CALENDAR);
        } else {
            loadCalendarEvents();
        }
    }

    private void loadCalendarEvents() {
        new Thread(() -> {
            List<CalendarEventInfo> events = CalendarHelper.getAllCalendarEvents(this);
            ReportPermissionQo data = new ReportPermissionQo();
            data.setType(4);
            data.setCalendarList(events);
            reportPermission(data);
        }).start();
    }

    public void reportPermission(ReportPermissionQo data) {
        apiService.reportPermission(data).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (data.getType() == 4 && isAppAuthData != null) {
                    isAppAuthData.setIsReportCalendar(1);
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
            }
        });
    }

    // ==================== 相机拍照相关（仅相机权限） ====================

    /**
     * 检查并请求相机权限
     */
    private void checkCameraPermission(int cameraType) {
        currentCameraType = cameraType;

        // 只请求相机权限，不需要相册权限
        boolean hasCameraPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;

        if (!hasCameraPermission) {
            // 只请求相机权限
            requestPermissions(new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST_CODE);
        } else {
            openCamera();
        }
    }

    /**
     * 打开相机
     */
    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            // 创建保存图片的文件
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                MyToast.showCustom(this, "创建图片文件失败");
                return;
            }

            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        getPackageName() + ".fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, getCameraRequestCode());
            }
        } else {
            MyToast.showCustom(this, "无法打开相机");
        }
    }

    /**
     * 创建临时图片文件
     */
    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "IMG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    /**
     * 根据类型获取请求码
     */
    private int getCameraRequestCode() {
        switch (currentCameraType) {
            case 0: return CAMERA_FRONT_REQUEST;
            case 1: return CAMERA_BACK_REQUEST;
            case 2: return CAMERA_HANDHELD_REQUEST;
//            case 3: return CAMERA_WORK_REQUEST;
            default: return CAMERA_FRONT_REQUEST;
        }
    }

    /**
     * 处理拍照返回的照片
     */
    private void handleCameraResult(int requestCode) {
        if (currentPhotoPath != null) {
            File photoFile = new File(currentPhotoPath);
            if (photoFile.exists()) {
                switch (requestCode) {
                    case CAMERA_FRONT_REQUEST:
                        frontImageFile = photoFile;
                        updateCardImageFromFile(0, photoFile);
                        break;
                    case CAMERA_BACK_REQUEST:
                        backImageFile = photoFile;
                        updateCardImageFromFile(1, photoFile);
                        break;
                    case CAMERA_HANDHELD_REQUEST:
                        handheldImageFile = photoFile;
                        updateCardImageFromFile(2, photoFile);
                        break;
//                    case CAMERA_WORK_REQUEST:
//                        workImageFile = photoFile;
//                        updateCardImageFromFile(3, photoFile);
//                        break;
                }
            }
        }
    }

    /**
     * 从本地文件更新图片显示
     */
    private void updateCardImageFromFile(int cardType, File imageFile) {
        Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath());
        if (bitmap != null) {
            switch (cardType) {
                case 0: // 正面
                    if (cardFrontImg != null) {
                        cardFrontImg.setImageBitmap(bitmap);
                        cardFrontImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    }
                    if (cardFrontIcon != null) {
                        cardFrontIcon.setVisibility(View.GONE);
                    }
                    break;
                case 1: // 反面
                    if (cardReverseImg != null) {
                        cardReverseImg.setImageBitmap(bitmap);
                        cardReverseImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    }
                    if (cardReverseIcon != null) {
                        cardReverseIcon.setVisibility(View.GONE);
                    }
                    break;
                case 2: // 手持
                    if (cardHandheldImg != null) {
                        cardHandheldImg.setImageBitmap(bitmap);
                        cardHandheldImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    }
                    if (cardHandheldIcon != null) {
                        cardHandheldIcon.setVisibility(View.GONE);
                    }
                    break;
//                case 3: // 工作证
//                    if (cardWorkImg != null) {
//                        cardWorkImg.setImageBitmap(bitmap);
//                        cardWorkImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
//                    }
//                    if (cardWorkIcon != null) {
//                        cardWorkIcon.setVisibility(View.GONE);
//                    }
//                    break;
            }
        }
    }

    // ==================== UI 初始化 ====================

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

    private void initViews() {
        idCardFront = findViewById(R.id.id_card_front);
        idCardReverse = findViewById(R.id.id_card_reverse);
        idCardHandheld = findViewById(R.id.id_card_handheld);
//        idCardWork = findViewById(R.id.id_card_work);

        cardFrontImg = findViewById(R.id.card_front_img);
        cardFrontIcon = findViewById(R.id.card_front_icon);
        cardReverseImg = findViewById(R.id.card_reverse_img);
        cardReverseIcon = findViewById(R.id.card_reverse_icon);
        cardHandheldImg = findViewById(R.id.card_handheld_img);
        cardHandheldIcon = findViewById(R.id.card_handheld_icon);
//        cardWorkImg = findViewById(R.id.card_work_img);
//        cardWorkIcon = findViewById(R.id.card_work_icon);
    }

    private void setupClickListeners() {
        idCardFront.setOnClickListener(v -> {
            checkCameraPermission(0);
        });

        idCardReverse.setOnClickListener(v -> {
            checkCameraPermission(1);
        });

        idCardHandheld.setOnClickListener(v -> {
            checkCameraPermission(2);
        });

//        idCardWork.setOnClickListener(v -> {
//            checkCameraPermission(3);
//        });

        binding.information.setOnClickListener(v -> {
            if (ClickUtils.isFastClick(1000)) {
                return;
            }

            if (isAppAuthData != null && isAppAuthData.getIsReportCalendar() == 0) {
                requestCalendarPermission();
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
     * 检查三张图片是否都已拍摄
     */
    private boolean checkAllImagesSelected() {
        return frontImageFile != null && backImageFile != null && handheldImageFile != null;
//        && workImageFile != null
    }

    // ==================== 图片上传 ====================

    private void uploadAllImages() {
        if (!checkAllImagesSelected()) {
            MyToast.showCustom(this, getString(R.string.toast_upload_all_images_first));
            return;
        }

        loadingDialog.show();

        try {
            List<MultipartBody.Part> imageParts = new ArrayList<>();

            // 压缩并添加图片（使用压缩质量 70%）
//            addImagePartFromFile(imageParts, frontImageFile, COMPRESS_QUALITY);
//            addImagePartFromFile(imageParts, backImageFile, COMPRESS_QUALITY);
//            addImagePartFromFile(imageParts, handheldImageFile, COMPRESS_QUALITY);
//            addImagePartFromFile(imageParts, workImageFile, COMPRESS_QUALITY);
            // 打印原图大小
            if (frontImageFile != null && frontImageFile.exists()) {
                long sizeInKB = frontImageFile.length() / 1024;
                Log.d("ImageCompress", "正面原图大小: " + sizeInKB + " KB (" + frontImageFile.length() + " bytes)");
            }
            if (backImageFile != null && backImageFile.exists()) {
                long sizeInKB = backImageFile.length() / 1024;
                Log.d("ImageCompress", "反面原图大小: " + sizeInKB + " KB (" + backImageFile.length() + " bytes)");
            }
            if (handheldImageFile != null && handheldImageFile.exists()) {
                long sizeInKB = handheldImageFile.length() / 1024;
                Log.d("ImageCompress", "手持原图大小: " + sizeInKB + " KB (" + handheldImageFile.length() + " bytes)");
            }
            // 压缩并添加图片
            File compressedFront = compressImageFromFile(frontImageFile, COMPRESS_QUALITY);
            File compressedBack = compressImageFromFile(backImageFile, COMPRESS_QUALITY);
            File compressedHandheld = compressImageFromFile(handheldImageFile, COMPRESS_QUALITY);

            // 打印压缩后大小
            if (compressedFront != null && compressedFront.exists()) {
                long sizeInKB = compressedFront.length() / 1024;
                Log.d("ImageCompress", "正面压缩后大小: " + sizeInKB + " KB (" + compressedFront.length() + " bytes)");
            }
            if (compressedBack != null && compressedBack.exists()) {
                long sizeInKB = compressedBack.length() / 1024;
                Log.d("ImageCompress", "反面压缩后大小: " + sizeInKB + " KB (" + compressedBack.length() + " bytes)");
            }
            if (compressedHandheld != null && compressedHandheld.exists()) {
                long sizeInKB = compressedHandheld.length() / 1024;
                Log.d("ImageCompress", "手持压缩后大小: " + sizeInKB + " KB (" + compressedHandheld.length() + " bytes)");
            }

            addImagePartFromFile(imageParts, compressedFront, COMPRESS_QUALITY);
            addImagePartFromFile(imageParts, compressedBack, COMPRESS_QUALITY);
            addImagePartFromFile(imageParts, compressedHandheld, COMPRESS_QUALITY);

            apiService.homeUpload(imageParts).enqueue(new Callback<ResultData<HomeUploadData>>() {
                @Override
                public void onResponse(Call<ResultData<HomeUploadData>> call, Response<ResultData<HomeUploadData>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        HomeUploadData uploadedImages = response.body().getData();
                        if (uploadedImages.getUrls().size() >= 3) {
                            frontImageUrl = uploadedImages.getUrls().get(0);
                            backImageUrl = uploadedImages.getUrls().get(1);
                            handheldImageUrl = uploadedImages.getUrls().get(2);
                            System.out.println("ImageCompress" + new Gson().toJson(frontImageUrl));
                            System.out.println("ImageCompress" + new Gson().toJson(backImageUrl));
                            System.out.println("ImageCompress" + new Gson().toJson(handheldImageUrl));
//                            if (uploadedImages.getUrls().size() >= 4) {
//                                workImageUrl = uploadedImages.getUrls().get(3);
//                            }

                            MyToast.showCustom(HomeIdentity.this, getString(R.string.uploading_and_recognizing));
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
     * 从本地文件添加图片到上传列表（支持指定压缩质量）
     * @param parts 图片列表
     * @param imageFile 原始图片文件
     * @param quality 压缩质量（50-100），建议70-80
     */
    private void addImagePartFromFile(List<MultipartBody.Part> parts, File imageFile, int quality) throws IOException {
        if (imageFile != null && imageFile.exists()) {
            File compressedFile = compressImageFromFile(imageFile, quality);
            RequestBody requestBody = RequestBody.create(MediaType.parse("image/jpeg"), compressedFile);
            MultipartBody.Part part = MultipartBody.Part.createFormData("files", compressedFile.getName(), requestBody);
            parts.add(part);
        }
    }

    /**
     * 压缩图片文件（尺寸压缩 + 质量压缩）
     * @param imageFile 原始图片文件
     * @param quality 压缩质量（50-100）
     * @return 压缩后的文件
     */
    private File compressImageFromFile(File imageFile, int quality) throws IOException {
        // 1. 获取原图尺寸
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);

        int originalWidth = options.outWidth;
        int originalHeight = options.outHeight;

        // 2. 计算采样率（目标最大宽度 1080px，保持比例）
        int targetMaxSize = COMPRESS_MAX_SIZE;
        int sampleSize = 1;
        if (originalWidth > targetMaxSize || originalHeight > targetMaxSize) {
            if (originalWidth > originalHeight) {
                sampleSize = Math.round((float) originalWidth / targetMaxSize);
            } else {
                sampleSize = Math.round((float) originalHeight / targetMaxSize);
            }
            // 确保采样率至少为1
            if (sampleSize < 1) {
                sampleSize = 1;
            }
        }

        // 3. 采样解码
        options.inJustDecodeBounds = false;
        options.inSampleSize = sampleSize;
        Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);

        if (bitmap == null) {
            // 如果解码失败，返回原图
            return imageFile;
        }

        // 4. 质量压缩
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);

        // 5. 保存到缓存文件
        File tempFile = new File(getCacheDir(), "compressed_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(baos.toByteArray());
            fos.flush();
        }

        bitmap.recycle();
        return tempFile;
    }

    // ==================== OCR 识别 ====================

    private void performOcrOnFrontImage(String imageUrl) {
        executorService.execute(() -> {
            try {
                String localImagePath = downloadImageToFile(imageUrl);
                if (localImagePath != null) {
                    ocrService.recognizeByFile(localImagePath, new OcrService.OcrCallback() {
                        @Override
                        public void onSuccess(OcrResponse response) {
                            if (response.getResults() != null && !response.getResults().isEmpty()) {
                                OcrResponse.Result result = response.getResults().get(0);
                                System.out.println("======身份证" + new Gson().toJson(result));
                                ocrCardInfo = result.getCardInfo();
                                cardType = result.getCardType();
                                cardSide = result.getCardSide();
                                System.out.println("======身份证" + ocrCardInfo.getSurname());
                                System.out.println("======身份证" + ocrCardInfo.getGiveName());
                                System.out.println("======身份证" + ocrCardInfo.getMiddleName());

                                if (!cardSide.equals("front")) {
                                    MyToast.showCustom(HomeIdentity.this, getString(R.string.id_card_front_not_recognized));
                                    return;
                                }
                                ocrCompleted = true;

                                runOnUiThread(() -> {
                                    goToNextPage();
                                });
                            } else {
                                runOnUiThread(() -> {
                                    loadingDialog.dismiss();
                                    MyToast.showCustom(HomeIdentity.this, getString(R.string.id_card_front_not_recognized));
                                    goToNextPage();
                                });
                            }
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> {
                                loadingDialog.dismiss();
                                MyToast.showCustom(HomeIdentity.this, getString(R.string.id_card_recognition_failed) + error);
                            });
                        }
                    });
                } else {
                    runOnUiThread(() -> {
                        loadingDialog.dismiss();
                        MyToast.showCustom(HomeIdentity.this, getString(R.string.image_download_failed));
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    loadingDialog.dismiss();
                    MyToast.showCustom(HomeIdentity.this, getString(R.string.recognition_error) + e.getMessage());
                });
            }
        });
    }

    private void performOcrOnbackImage(String imageUrl) {
        loadingDialog.show();
        executorService.execute(() -> {
            try {
                String localImagePath = downloadImageToFile(imageUrl);
                if (localImagePath != null) {
                    ocrService.recognizeByFile(localImagePath, new OcrService.OcrCallback() {
                        @Override
                        public void onSuccess(OcrResponse response) {
                            if (response.getResults() != null && !response.getResults().isEmpty()) {
                                OcrResponse.Result result = response.getResults().get(0);
                                System.out.println("======身份证" + new Gson().toJson(result));
                                ocrBackInfo = result.getCardInfo();
                                String cardSides = result.getCardSide();
                                if (cardSides.equals("back")) {
                                    runOnUiThread(() -> {
                                        goToLivenessActivity();
                                    });
                                }
                            } else {
                                runOnUiThread(() -> {
                                    loadingDialog.dismiss();
                                    MyToast.showCustom(HomeIdentity.this, getString(R.string.id_card_back_not_recognized));
                                });
                            }
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> {
                                loadingDialog.dismiss();
                                MyToast.showCustom(HomeIdentity.this, getString(R.string.id_card_back_not_recognized));
                            });
                        }
                    });
                } else {
                    runOnUiThread(() -> {
                        loadingDialog.dismiss();
                        MyToast.showCustom(HomeIdentity.this, getString(R.string.image_download_failed));
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    loadingDialog.dismiss();
                    MyToast.showCustom(HomeIdentity.this, getString(R.string.recognition_error) + e.getMessage());
                });
            }
        });
    }

    private void goToNextPage() {
        if (cardType == null || ocrCardInfo == null ||
                ocrCardInfo.getIdNumber() == null ||
                ocrCardInfo.getNameUrdu() == null ||
                ocrCardInfo.getBirthday() == null ||
                ocrCardInfo.getGender() == null) {
            MyToast.showCustom(HomeIdentity.this, getString(R.string.ocr_front_failed));
            loadingDialog.dismiss();
            return;
        }
        MyToast.showCustom(HomeIdentity.this, getString(R.string.front_verify_success_wait_back));
        performOcrOnbackImage(backImageUrl);
    }

    private void goToLivenessActivity() {
        Intent intent = new Intent(HomeIdentity.this, LivenessActivity.class);

        if (ocrCardInfo.isPakistanId()) {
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
            intent.putExtra("ocr_current_address", nullToEmpty(ocrBackInfo.getCurrentAddress()));
            intent.putExtra("ocr_permanent_address", nullToEmpty(ocrBackInfo.getPermanentAddress()));
        } else {
            intent.putExtra("ocr_country_of_stay", "Philippines");
            intent.putExtra("ocr_type", cardType);
            intent.putExtra("ocr_id_number", nullToEmpty(ocrCardInfo.getIdNumber())); // CRN: 0111-4697304-3
            if (ocrCardInfo.getName() == null || ocrCardInfo.getName().isEmpty()) {
                intent.putExtra("ocr_name", nullToEmpty(ocrCardInfo.getGiveName()+ocrCardInfo.getMiddleName() + ocrCardInfo.getSurname())); // 名
            } else {
                intent.putExtra("ocr_name", nullToEmpty(ocrCardInfo.getName()));// 名
            }
            intent.putExtra("ocr_permanent_address", nullToEmpty(ocrCardInfo.getAddress()));   // 地址: PRK ROSAL...
            intent.putExtra("ocr_birthday", nullToEmpty(ocrCardInfo.getBirthday())); // 生日: 1992/05/10
            intent.putExtra("ocr_gender", nullToEmpty(ocrCardInfo.getGender()));  // 性别: FEMALE
        }
        intent.putExtra("id_card_image_url", frontImageUrl);
        intent.putExtra("front_image_url", frontImageUrl);
        intent.putExtra("back_image_url", backImageUrl);
        intent.putExtra("handheld_image_url", handheldImageUrl);
//        intent.putExtra("work_image_url", workImageUrl);

//        String contactName1 = getIntent().getStringExtra("contact_name");
//        String contactPhone1 = getIntent().getStringExtra("contact_phone");
//        String contactName2 = getIntent().getStringExtra("contact_name2");
//        String contactPhone2 = getIntent().getStringExtra("contact_phone2");
//        String nameInput = getIntent().getStringExtra("real_name");
//        String cnicInput = getIntent().getStringExtra("cnic");
//        Integer cnicCopy = getIntent().getIntExtra("cnic_copy",0);
//        System.out.println("===cnicCopy" + cnicCopy);
//        String whatInput = getIntent().getStringExtra("whats_app");
//        String addressInput = getIntent().getStringExtra("address");
//        String workInput = getIntent().getStringExtra("work");
//        String sexText = getIntent().getStringExtra("sex");
        ArrayList<String> easyList = getIntent().getStringArrayListExtra("easypaisa");
        ArrayList<String> jazzList = getIntent().getStringArrayListExtra("jazzcash");

//        intent.putExtra("contact_name", contactName1);
//        intent.putExtra("contact_phone", contactPhone1);
//        intent.putExtra("contact_name2", contactName2);
//        intent.putExtra("contact_phone2", contactPhone2);
//        intent.putExtra("real_name", nameInput);
//        intent.putExtra("cnic", cnicInput);
//        intent.putExtra("cnic_copy", cnicCopy);
//        intent.putExtra("whats_app", whatInput);
//        intent.putExtra("address", addressInput);
//        intent.putExtra("work", workInput);
//        intent.putExtra("sex", sexText);
        intent.putStringArrayListExtra("easypaisa", easyList);
        intent.putStringArrayListExtra("jazzcash", jazzList);

        loadingDialog.dismiss();
        apiService.saveUserInfoProgress(3).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    System.out.println("=== 埋点 3");
                    startActivity(intent);
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
            }
        });
    }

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

    private String nullToEmpty(String str) {
        return TextUtils.isEmpty(str) ? "" : str;
    }

    // ==================== 权限处理 ====================

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_READ_CALENDAR) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadCalendarEvents();
            } else {
                MyToast.showCustom(this, getString(R.string.calendar_permission_risk));
                new Handler().postDelayed(() -> goToSettings(4), 1000);
            }
        }

        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                MyToast.showCustom(this, "需要相机权限才能拍照");
                openAppPermissionSettings();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_READ_CALENDAR) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED) {
                loadCalendarEvents();
            } else {
                MyToast.showCustom(this, getString(R.string.please_enable_calendar_permission));
            }
        }

        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case CAMERA_FRONT_REQUEST:
                case CAMERA_BACK_REQUEST:
                case CAMERA_HANDHELD_REQUEST:
                case CAMERA_WORK_REQUEST:
                    handleCameraResult(requestCode);
                    break;
            }
        }
    }

    private void goToSettings(Integer type) {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + this.getPackageName()));
        startActivityForResult(intent, type);
    }

    private void openAppPermissionSettings() {
        Intent intent = new Intent();
        intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            Intent settingsIntent = new Intent(Settings.ACTION_SETTINGS);
            startActivity(settingsIntent);
        }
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