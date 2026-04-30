package com.pakistan.loan.pages.liveDetection;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.github.dhaval2404.imagepicker.ImagePicker;
import com.pakistan.loan.R;
import com.pakistan.loan.utils.OcrResponse;
import com.pakistan.loan.utils.OcrService;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class IdCardScanActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE = 1001;

    private ImageView ivIdCard;
    private Button btnTakePhoto, btnPickImage, btnRecognize;
    private ProgressBar progressBar;
    private ScrollView scrollResult;
    private TextView tvResult;

    private String currentImagePath;
    private Uri currentImageUri;
    private OcrService ocrService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_id_card_scan);

        initViews();
        ocrService = new OcrService();

        btnTakePhoto.setOnClickListener(v -> openCamera());
        btnPickImage.setOnClickListener(v -> openGallery());
        btnRecognize.setOnClickListener(v -> recognizeIdCard());
    }

    private void initViews() {
        ivIdCard = findViewById(R.id.iv_id_card);
        btnTakePhoto = findViewById(R.id.btn_take_photo);
        btnPickImage = findViewById(R.id.btn_pick_image);
        btnRecognize = findViewById(R.id.btn_recognize);
        progressBar = findViewById(R.id.progress_bar);
        scrollResult = findViewById(R.id.scroll_result);
        tvResult = findViewById(R.id.tv_result);

        btnRecognize.setEnabled(false);
    }

    private void openCamera() {
        ImagePicker.with(this)
                .cameraOnly()
                .compress(1024)
                .maxResultSize(1280, 1280)
                .start(REQUEST_IMAGE);
    }

    private void openGallery() {
        ImagePicker.with(this)
                .galleryOnly()
                .compress(1024)
                .maxResultSize(1280, 1280)
                .start(REQUEST_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE) {
            if (resultCode == RESULT_OK && data != null) {
                Uri uri = data.getData();
                if (uri != null) {
                    currentImageUri = uri;
                    ivIdCard.setImageURI(uri);
                    currentImagePath = getRealPathFromUri(uri);

                    if (currentImagePath != null) {
                        btnRecognize.setEnabled(true);
                        Toast.makeText(this, "图片已选择，点击识别", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "图片已选择", Toast.LENGTH_SHORT).show();
                        btnRecognize.setEnabled(true);
                    }
                }
            } else if (resultCode == ImagePicker.RESULT_ERROR) {
                Toast.makeText(this, ImagePicker.getError(data), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "任务已取消", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String getRealPathFromUri(Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
        if (cursor != null) {
            int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            String path = cursor.getString(columnIndex);
            cursor.close();
            return path;
        }
        return null;
    }

    private void recognizeIdCard() {
        if (currentImagePath == null && currentImageUri == null) {
            Toast.makeText(this, "请先选择图片", Toast.LENGTH_SHORT).show();
            return;
        }
        System.out.println("frontImageUrlfrontImageUrlfrontImageUrl======" + currentImagePath);
        progressBar.setVisibility(android.view.View.VISIBLE);
        btnRecognize.setEnabled(false);
        tvResult.setText("识别中...");

        if (currentImagePath != null) {
            ocrService.recognizeByFile(currentImagePath, new OcrService.OcrCallback() {
                @Override
                public void onSuccess(OcrResponse response) {
                    runOnUiThread(() -> {
                        progressBar.setVisibility(android.view.View.GONE);
                        btnRecognize.setEnabled(true);
                        displayResult(response);
                        // 识别成功后跳转到活体检测，并传递身份证图片路径
                        goToLivenessDetection(currentImagePath);
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        progressBar.setVisibility(android.view.View.GONE);
                        btnRecognize.setEnabled(true);
                        tvResult.setText("识别失败: " + error);
                        Toast.makeText(IdCardScanActivity.this, "识别失败: " + error, Toast.LENGTH_LONG).show();
                    });
                }
            });
        } else if (currentImageUri != null) {
            // 如果没有文件路径，先保存 Uri 到临时文件
            String savedPath = saveUriToTempFile(currentImageUri);
            if (savedPath != null) {
                currentImagePath = savedPath;
                ocrService.recognizeByFile(currentImagePath, new OcrService.OcrCallback() {
                    @Override
                    public void onSuccess(OcrResponse response) {
                        runOnUiThread(() -> {
                            progressBar.setVisibility(android.view.View.GONE);
                            btnRecognize.setEnabled(true);
                            displayResult(response);
                            goToLivenessDetection(currentImagePath);
                        });
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            progressBar.setVisibility(android.view.View.GONE);
                            btnRecognize.setEnabled(true);
                            tvResult.setText("识别失败: " + error);
                            Toast.makeText(IdCardScanActivity.this, "识别失败: " + error, Toast.LENGTH_LONG).show();
                        });
                    }
                });
            } else {
                progressBar.setVisibility(android.view.View.GONE);
                btnRecognize.setEnabled(true);
                Toast.makeText(this, "无法保存图片", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * 将 Uri 保存为临时文件
     */
    private String saveUriToTempFile(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            File tempFile = new File(getCacheDir(), "id_card_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream fos = new FileOutputStream(tempFile);
            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                fos.write(buffer, 0, len);
            }
            fos.close();
            inputStream.close();
            return tempFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 跳转到活体检测页面，并传递身份证图片路径
     */
    private void goToLivenessDetection(String idCardImagePath) {
//        Intent intent = new Intent(this, LivenessActivity.class);
//        intent.putExtra("id_card_image_path", idCardImagePath);
//        startActivity(intent);
    }

    private void displayResult(OcrResponse response) {
        if (response.getResults() == null || response.getResults().isEmpty()) {
            tvResult.setText("未识别到身份证信息");
            return;
        }

        OcrResponse.Result result = response.getResults().get(0);
        OcrResponse.CardInfo info = result.getCardInfo();

        StringBuilder sb = new StringBuilder();
        sb.append("========== 识别结果 ==========\n\n");
        sb.append("卡片类型: ").append(nullToEmpty(result.getCardType())).append("\n");
        sb.append("卡片面: ").append(nullToEmpty(result.getCardSide())).append("\n\n");
        sb.append("========== 个人信息 ==========\n");
        sb.append("身份证号: ").append(nullToEmpty(info.getIdNumber())).append("\n");
        sb.append("姓名(英文): ").append(nullToEmpty(info.getName())).append("\n");
        sb.append("姓名(乌尔都语): ").append(nullToEmpty(info.getNameUrdu())).append("\n");
        sb.append("父亲姓名: ").append(nullToEmpty(info.getFatherName())).append("\n");
        sb.append("出生日期: ").append(nullToEmpty(info.getBirthday())).append("\n");
        sb.append("性别: ").append(nullToEmpty(info.getGender())).append("\n");

        if (!TextUtils.isEmpty(info.getIssueDate())) {
            sb.append("签发日期: ").append(info.getIssueDate()).append("\n");
        }
        if (!TextUtils.isEmpty(info.getExpiryDate())) {
            sb.append("有效期至: ").append(info.getExpiryDate()).append("\n");
        }
        if (!TextUtils.isEmpty(info.getCountryOfStay())) {
            sb.append("居住国家: ").append(info.getCountryOfStay()).append("\n");
        }

        sb.append("\n\n即将跳转到人脸验证...");
        tvResult.setText(sb.toString());
        scrollResult.setVisibility(android.view.View.VISIBLE);

        // 保存识别结果到 SharedPreferences
        saveToLoanApplication(info);
    }

    private void saveToLoanApplication(OcrResponse.CardInfo info) {
        getSharedPreferences("loan_app", MODE_PRIVATE)
                .edit()
                .putString("id_number", nullToEmpty(info.getIdNumber()))
                .putString("name", nullToEmpty(info.getName()))
                .putString("father_name", nullToEmpty(info.getFatherName()))
                .putString("birthday", nullToEmpty(info.getBirthday()))
                .putString("gender", nullToEmpty(info.getGender()))
                .apply();
    }

    private String nullToEmpty(String str) {
        return TextUtils.isEmpty(str) ? "" : str;
    }
}