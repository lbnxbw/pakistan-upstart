package com.pakistan.loan.pages.liveDetection;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.dfsdk.liveness.DFLivenessSDK;
import com.google.android.material.appbar.MaterialToolbar;
import com.liveness.dflivenesslibrary.DFProductResult;
import com.liveness.dflivenesslibrary.liveness.DFActionLivenessActivity;
import com.pakistan.loan.MyApp;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.SaveIDCardInfoQo;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.home.NumberLoans;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.FaceVerifyResponse;
import com.pakistan.loan.utils.FaceVerifyService;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LivenessActivity extends AppCompatActivity {

    private static final String TAG = "LivenessActivity";
    private static final int REQUEST_CODE = 1001;

    private TextView tvStatus;
    private ImageView ivFace;
    private Button btnStart;

    private FaceVerifyService faceVerifyService;
    private byte[] capturedFaceData;
    private String idCardImageUrl;  // 身份证图片URL
    private String localIdCardPath; // 下载到本地的身份证图片路径
    DialogOrbitLoading loadingDialog;
    private ExecutorService executorService;
    private Handler mainHandler;
    private float score;
    private GetUserInfoData myInfo = new GetUserInfoData();
    private static final int REQUEST_CAMERA_PERMISSION = 223;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liveness);

        tvStatus = findViewById(R.id.tv_status);
        ivFace = findViewById(R.id.iv_face);
        btnStart = findViewById(R.id.btn_start);

        faceVerifyService = new FaceVerifyService();
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        loadingDialog = new DialogOrbitLoading(this);
        // 从Intent接收身份证图片URL
        idCardImageUrl = getIntent().getStringExtra("id_card_image_url");
        System.out.println("接收到的身份证图片URL: " + idCardImageUrl);
        saveUserInfoProgress();
        if (idCardImageUrl == null || idCardImageUrl.isEmpty()) {
            // 错误：未获取到身份证照片
            tvStatus.setText(getString(R.string.error_no_id_photo));
            // 请返回重新上传身份证
            MyToast.showCustom(LivenessActivity.this, getString(R.string.reupload_id_card));
            btnStart.setEnabled(false);
        } else {
            // 预先下载身份证图片
            downloadIdCardImage();
            // 点击开始人脸验证
            tvStatus.setText(getString(R.string.start_face_verification));
            btnStart.setEnabled(true);
        }

        btnStart.setOnClickListener(v -> {
        if (checkCameraPermission()) {
                // 已有权限，直接启动
                startLiveness();
            } else {
                // 没有权限，请求权限
                requestCameraPermission();
            }
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        // 返回按钮
        toolbar.setOnClickListener(v -> finish());
    }
    private void saveUserInfoProgress() {
        apiService.saveUserInfoProgress(4).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    System.out.println("=== 埋点 4");
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
            }
        });
    }
    // 检查相机权限
    private boolean checkCameraPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return checkSelfPermission(Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    // 请求相机权限
    private void requestCameraPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION
            );
        }
    }
    // 处理权限请求结果
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 权限授予，启动活体检测
                startLiveness();
            } else {
                // 权限拒绝，提示用户
//                Toast.makeText(this, "需要相机权限才能进行活体检测", Toast.LENGTH_SHORT).show();
                MyToast.showCustom(LivenessActivity.this, getString(R.string.camera_permission_required_for_liveness));
            }
        }
    }
    /**
     * 下载身份证图片到本地
     */
    private void downloadIdCardImage() {
        executorService.execute(() -> {
            try {
                URL url = new URL(idCardImageUrl);
                InputStream inputStream = url.openStream();
                File tempFile = new File(getCacheDir(), "id_card_" + System.currentTimeMillis() + ".jpg");
                FileOutputStream fos = new FileOutputStream(tempFile);
                byte[] buffer = new byte[4096];
                int len;
                while ((len = inputStream.read(buffer)) != -1) {
                    fos.write(buffer, 0, len);
                }
                fos.close();
                inputStream.close();
                localIdCardPath = tempFile.getAbsolutePath();
                System.out.println("身份证图片下载成功: " + localIdCardPath);
            } catch (Exception e) {
                System.out.println("下载身份证图片失败: " + e.getMessage());
            }
        });
    }

    private void startLiveness() {

        apiService.getAuthenticationLimit().enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    System.out.println("===getAuthenticationLimit111" + response.body().getMsg());
                    Bundle bundle = new Bundle();
                    bundle.putString(DFActionLivenessActivity.OUTTYPE, "MULTIIMG");
                    bundle.putString(DFActionLivenessActivity.EXTRA_MOTION_SEQUENCE, "STILL BLINK MOUTH");

                    Intent intent = new Intent(LivenessActivity.this, DFActionLivenessActivity.class);
                    intent.putExtras(bundle);
                    intent.putExtra(DFActionLivenessActivity.KEY_DETECT_IMAGE_RESULT, true);

                    startActivityForResult(intent, REQUEST_CODE);
                } else {
                    System.out.println("===getAuthenticationLimit333" + response.body().getMsg());
                    String errorMsg = response.body() != null ? response.body().getMsg() : getString(R.string.msg_submit_failed);
                    MyToast.showCustom(LivenessActivity.this, errorMsg);
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                DFProductResult result = ((MyApp) getApplication()).getResult();

                if (result != null) {
                    // 活体检测成功！正在比对人脸...
                    tvStatus.setText(getString(R.string.liveness_success_comparing));
                    saveCapturedFace(result);
                } else {
                    // 活体检测结果为空
                    tvStatus.setText(getString(R.string.liveness_result_empty));
                }
            } else {
                // 活体检测失败
                tvStatus.setText(getString(R.string.liveness_failed));

                if (data != null) {
                    int errorCode = data.getIntExtra(
                            DFActionLivenessActivity.KEY_RESULT_ERROR_CODE, -1);
                    // 活体检测失败，错误码：
                    MyToast.showCustom(LivenessActivity.this, getString(R.string.liveness_failed_code) + errorCode);
                }
            }
        }
    }

    /**
     * 保存活体检测捕获的人脸数据
     */
    private void saveCapturedFace(DFProductResult result) {
        try {
            DFLivenessSDK.DFLivenessImageResult[] images = result.getLivenessImageResults();

            if (images != null && images.length > 0) {
                capturedFaceData = images[0].image;

                // 显示人脸图片
                Bitmap bitmap = BitmapFactory.decodeByteArray(
                        capturedFaceData, 0, capturedFaceData.length);
                if (bitmap != null) {
                    ivFace.setImageBitmap(bitmap);
                }

                // 等待身份证图片下载完成
                waitForIdCardImageAndVerify();
            } else {
                // 未获取到人脸图片
                tvStatus.setText(getString(R.string.face_image_not_obtained));
            }
        } catch (Exception e) {
            // 保存人脸图片失败
            tvStatus.setText(getString(R.string.save_face_image_failed));
        }
    }

    /**
     * 等待身份证图片下载完成，然后进行人脸比对
     */
    private void waitForIdCardImageAndVerify() {
        // 正在准备比对...
        tvStatus.setText(getString(R.string.preparing_compare));

        executorService.execute(() -> {
            int retryCount = 0;
            while (localIdCardPath == null && retryCount < 30) {
                try {
                    Thread.sleep(500);
                    retryCount++;
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            if (localIdCardPath != null) {
                // 保存活体人脸图片并比对
                String facePath = saveTempImage(capturedFaceData);
                if (facePath != null) {
                    performFaceVerification(facePath, localIdCardPath);
                } else {
                    mainHandler.post(() -> {
                        // 保存人脸图片失败
                        tvStatus.setText(getString(R.string.save_face_image_failed));
                        MyToast.showCustom(LivenessActivity.this, getString(R.string.save_face_image_failed));
                    });
                }
            } else {
                mainHandler.post(() -> {
                    // 身份证图片下载失败
                    tvStatus.setText(getString(R.string.id_image_download_failed));
                    MyToast.showCustom(LivenessActivity.this, getString(R.string.id_image_download_failed_network));
                });
            }
        });
    }

    /**
     * 执行人脸比对
     */
    private void performFaceVerification(String facePath, String idCardPath) {
        mainHandler.post(() -> {
            if (loadingDialog != null && !loadingDialog.isShowing()) {
                loadingDialog.show();
            }
        });
        faceVerifyService.verifyByFiles(facePath, idCardPath, new FaceVerifyService.VerifyCallback() {
            @Override
            public void onSuccess(FaceVerifyResponse response) {
                mainHandler.post(() -> handleVerifyResult(response));
            }

            @Override
            public void onError(String error) {
                mainHandler.post(() -> {
                    // 人脸比对失败
                    tvStatus.setText(getString(R.string.face_compare_failed_short) + ": " + error);
                    MyToast.showCustom(LivenessActivity.this, getString(R.string.face_compare_failed_short) + ": " + error);
                });
            }
        });
    }

    /**
     * 处理人脸比对结果
     */
    private void handleVerifyResult(FaceVerifyResponse response) {
        score = response.getScore();
        boolean isIdentical = response.isIdentical();

        System.out.println("比对结果 - 是否同一人: " + isIdentical + ", 相似度: " + score);
        loadingDialog.dismiss();

        goToNextPage();
//        if (isIdentical && score >= 0.8) {
//            // 身份验证通过
//            tvStatus.setText(getString(R.string.identity_verify_success_exclamation));
//            MyToast.showCustom(LivenessActivity.this, getString(R.string.identity_verify_success_exclamation));
//            // 跳转到下一个页面
//            goToNextPage();
//        } else {
//            // 身份验证失败，请重试
//            tvStatus.setText(getString(R.string.auth_failed));
//            MyToast.showCustom(LivenessActivity.this, getString(R.string.auth_failed));
//        }
    }

    /**
     * 临时保存人脸图片到文件
     */
    private String saveTempImage(byte[] imageData) {
        try {
            File tempFile = new File(getCacheDir(), "temp_face_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream fos = new FileOutputStream(tempFile);
            fos.write(imageData);
            fos.close();
            return tempFile.getAbsolutePath();
        } catch (Exception e) {
            System.out.println("保存临时图片失败: " + e.getMessage());
            return null;
        }
    }

    private void goToNextPage() {
        String frontUrl = getIntent().getStringExtra("front_image_url");
        String backUrl = getIntent().getStringExtra("back_image_url");
        String handheldUrl = getIntent().getStringExtra("handheld_image_url");
//        String workUrl = getIntent().getStringExtra("work_image_url");

        String cardType = getIntent().getStringExtra("ocr_type");
        String idNumber = getIntent().getStringExtra("ocr_id_number");
        String name = getIntent().getStringExtra("ocr_name");
        String nameUr = getIntent().getStringExtra("ocr_name_ur");
        String fatherName = getIntent().getStringExtra("ocr_father_name");
        String birthday = getIntent().getStringExtra("ocr_birthday");
        String gender = getIntent().getStringExtra("ocr_gender");
        String issueDate = getIntent().getStringExtra("ocr_issue_date");
        String expiryDate = getIntent().getStringExtra("ocr_expiry_date");
        String countryOfStay = getIntent().getStringExtra("ocr_country_of_stay");
        String currentAddress = getIntent().getStringExtra("ocr_current_address");
        String permanentAddress = getIntent().getStringExtra("ocr_permanent_address");

//        String contactName = getIntent().getStringExtra("contact_name");
//        String contactPhone = getIntent().getStringExtra("contact_phone");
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

        //身份证信息
        System.out.println("==提交个人信息 正面照片" + frontUrl);
        System.out.println("==提交个人信息 背面照片" + backUrl);
        System.out.println("==提交个人信息 手持身份证照片" + handheldUrl);
//        System.out.println("==提交个人信息 工作证" + workUrl);
        System.out.println("==提交个人信息 卡片类型" + cardType);
        System.out.println("==提交个人信息 身份证号" + idNumber);
        System.out.println("==提交个人信息 英文名" + name);
        System.out.println("==提交个人信息 乌尔都名" + nameUr);
        System.out.println("==提交个人信息 父亲名" + fatherName);
        System.out.println("==提交个人信息 生日" + birthday);
        System.out.println("==提交个人信息 性别" + gender);
        System.out.println("==提交个人信息 身份证的签发日期" + issueDate);
        System.out.println("==提交个人信息 有效期截止日期" + expiryDate);
        System.out.println("==提交个人信息 居住国" + countryOfStay);
//        System.out.println("==提交个人信息 紧急联系人1" + contactName);
//        System.out.println("==提交个人信息 紧急联系人1手机号" + contactPhone);
//        System.out.println("==提交个人信息 紧急联系人2" + contactName2);
//        System.out.println("==提交个人信息 紧急联系人2手机号" + contactPhone2);
//        System.out.println("==提交个人信息 姓名" + nameInput);
//        System.out.println("==提交个人信息 cnic" + cnicInput);
//        System.out.println("==提交个人信息 whatsapp" + whatInput);
        System.out.println("==提交个人信息 easy钱包号" + easyList);
        System.out.println("==提交个人信息 jazz钱包号" + jazzList);
//        System.out.println("==提交个人信息 居家地址" + addressInput);
//        System.out.println("==提交个人信息 公共地址" + workInput);

        SaveIDCardInfoQo CardInfo = SaveIDCardInfoQo.builder()
//                .realName(nameInput)
                .ocrCardType(cardType)
                .ocrCnic(idNumber)
                .ocrName(name)
                .ocrNameUrdu(nameUr)
                .ocrFatherName(fatherName)
                .ocrBirthday(birthday)
                .ocrGerder(gender)
                .ocrActivationDate(issueDate)
                .ocrExpiryDate(expiryDate)
                .ocrPermanentAddress(permanentAddress)
                .ocrCurrentAddress(currentAddress)
                .ocrCountry(countryOfStay)
                .idCardFront(frontUrl)
                .idCardReverse(backUrl)
                .idCardHandheld(handheldUrl)
//                .residentialAddress(addressInput)
//                .workAddress(workInput)
//                .sex(sexText)
//                .workProof(workUrl)
                .ocrScore(score)
//                .cnic(cnicInput)
//                .cnicCopy(cnicCopy)
//                .whatsApp(whatInput)
                .easypaisa(easyList)
                .jazzcash(jazzList)
//                .contactName(contactName)
//                .contactPhone(contactPhone)
//                .contactName2(contactName2)
//                .contactPhone2(contactPhone2)
                .build();
        apiService.saveIDCardInfo(CardInfo).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response) && response.body() != null) {
                    apiService.saveUserInfoProgress(5).enqueue(new Callback<ResultData<Object>>() {
                        @Override
                        public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                            if (Common.isValidReq(response)) {
                                System.out.println("=== 埋点 5");
                                Intent intents = new Intent(LivenessActivity.this, NumberLoans.class);
                                MyToast.showCustom(LivenessActivity.this, getString(R.string.msg_submit_success));
                                // 修改字段值
//                                myInfo.setRealName(nameInput);
                                myInfo.setIdCardFront(frontUrl);
                                myInfo.setIdCardReverse(backUrl);
                                myInfo.setIdCardHandheld(handheldUrl);
//                                myInfo.setWhatsApp(whatInput);
//                                myInfo.setCnic(cnicInput);
                                myInfo.setEasypaisa(easyList);
                                myInfo.setJazzcash(jazzList);
//                                myInfo.setContactName(contactName);
//                                myInfo.setContactPhone(contactPhone);
//                                myInfo.setContactName2(contactName2);
//                                myInfo.setContactPhone2(contactPhone2);
                                // 修改完成后，重新保存回 SharedPreferences
                                PrefsUtil.saveUserInfo(LivenessActivity.this, myInfo);
                                startActivity(intents);
                                finish();
                            }
                        }
                        @Override
                        public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                        }
                    });
                } else {
                    String errorMsg = response.body() != null ? response.body().getMsg() : getString(R.string.msg_submit_failed);
                    MyToast.showCustom(LivenessActivity.this, errorMsg);
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                MyToast.showCustom(LivenessActivity.this, getString(R.string.error_network_timeout));
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}