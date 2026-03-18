package com.pakistan.loan.pages.my;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
import android.annotation.SuppressLint;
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
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityMyInfoBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.HomeUploadData;
import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.PUserWallet;
import com.pakistan.loan.model.UpdateAvatarQo;
import com.pakistan.loan.model.payChannelData;
import com.pakistan.loan.model.saveIDCardInfoQo;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.home.NumberLoans;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.utils.Base64RequestHandler;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.LoadingDialog;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.utils.Validator;
import com.squareup.picasso.Picasso;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyInfo extends AppCompatActivity {

    private Picasso picasso;
    private ActivityMyInfoBinding binding;
    private static final int CAPTCHA_IMAGE_WIDTH = 109;
    private static final int CAPTCHA_IMAGE_HEIGHT = 109;
    private GetUserInfoData myInfo = null;
    private GetUserInfoData originalInfo; // 保存原始数据用于比较

    // 三个独立的请求码
    private static final int PICK_POSITIVE_IMAGE_REQUEST = 1;  // 正面
    private static final int PICK_BACK_IMAGE_REQUEST = 2;      // 反面
    private static final int PICK_HANDHELD_IMAGE_REQUEST = 3;  // 手持
    private static final int PICK_AVATAR_IMAGE_REQUEST = 4;    // 头像
    private static final int PERMISSION_REQUEST_CODE = 100;

    // 三张图片的URI
    private Uri positiveImageUri;   // 正面
    private Uri backImageUri;       // 反面
    private Uri handheldImageUri;   // 手持
    private Uri avatarImageUri;     // 头像

    // 三张图片的上传结果URL
    private String positiveImageUrl;
    private String backImageUrl;
    private String handheldImageUrl;
    private String avatarImageUrl;  // 头像URL

    // 原始图片URL，用于判断是否变化
    private String originalPositiveImageUrl;
    private String originalBackImageUrl;
    private String originalHandheldImageUrl;
    private String originalAvatarUrl;  // 原始头像URL

    private DialogOrbitLoading loadingDialog;
    private int currentUploadType = 0; // 0:正面, 1:反面, 2:手持, 3:头像
    String whatInput;
    String easyInput1;
    String easyInput2;
    String easyInput3;
    String jazzInput1;
    String jazzInput2;
    String jazzInput3;
    private List<PUserWallet> easyList = new ArrayList<>();
    private List<PUserWallet> jazzList = new ArrayList<>();
    private List<payChannelData> payChannelList;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 初始化加载对话框
//        loadingDialog = new LoadingDialog(this, "上传中...");
        loadingDialog = new DialogOrbitLoading(this);
        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );

        binding.toolbar.setOnClickListener(view -> {
            finish();
        });

        getpayChannel();
        dataCreate();
        initComponents();
        getInfo();
        setupButtonClickListeners();
    }

    /**
     * 初始化组件
     */
    private void initComponents() {
        picasso = new Picasso.Builder(this)
                .addRequestHandler(new Base64RequestHandler())
                .build();
    }

    /**
     * 设置三个按钮的点击事件
     */
    private void setupButtonClickListeners() {
        // 上传正面按钮 - 点击后替换 positive_identity
        binding.uploadPositive.setOnClickListener(v -> {
            currentUploadType = 0;
            checkPermissionAndSelectImage(PICK_POSITIVE_IMAGE_REQUEST);
        });

        // 上传反面按钮 - 点击后替换 reverse_side
        binding.uploadBack.setOnClickListener(v -> {
            currentUploadType = 1;
            checkPermissionAndSelectImage(PICK_BACK_IMAGE_REQUEST);
        });

        // 上传手持按钮 - 点击后替换 handheld
        binding.uploadHandheld.setOnClickListener(v -> {
            currentUploadType = 2;
            checkPermissionAndSelectImage(PICK_HANDHELD_IMAGE_REQUEST);
        });

        // 上传头像按钮
        binding.upheaderImg.setOnClickListener(v -> {
            currentUploadType = 3;
            checkPermissionAndSelectImage(PICK_AVATAR_IMAGE_REQUEST);
        });

        // 保存按钮
        binding.btnSave.setOnClickListener(v -> {
            // 先上传图片，再更新信息
            uploadAllImages();
        });
    }

    /**
     * 更新ImageView显示选中的图片
     */
    private void updateCardImage(int cardType, Uri imageUri) {
        switch (cardType) {
            case 0: // 正面 - 替换 positive_identity
                if (binding.positiveIdentity != null) {
                    binding.positiveIdentity.setImageURI(imageUri);
                    binding.positiveIdentity.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }
                break;
            case 1: // 反面 - 替换 reverse_side
                if (binding.reverseSide != null) {
                    binding.reverseSide.setImageURI(imageUri);
                    binding.reverseSide.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }
                break;
            case 2: // 手持 - 替换 handheld
                if (binding.handheld != null) {
                    binding.handheld.setImageURI(imageUri);
                    binding.handheld.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }
                break;
            case 3: // 头像
                if (binding.memberImg != null) {
                    binding.memberImg.setImageURI(imageUri);
                    binding.memberImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }
                break;
        }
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
                switch (currentUploadType) {
                    case 0:
                        openImagePicker(PICK_POSITIVE_IMAGE_REQUEST);
                        break;
                    case 1:
                        openImagePicker(PICK_BACK_IMAGE_REQUEST);
                        break;
                    case 2:
                        openImagePicker(PICK_HANDHELD_IMAGE_REQUEST);
                        break;
                    case 3:
                        openImagePicker(PICK_AVATAR_IMAGE_REQUEST);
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
                    case PICK_POSITIVE_IMAGE_REQUEST:
                        positiveImageUri = selectedImageUri;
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
                    case PICK_AVATAR_IMAGE_REQUEST:
                        avatarImageUri = selectedImageUri;
                        updateCardImage(3, selectedImageUri);
                        // 选择后立即上传头像
                        goUpheaderImg();
                        break;
                }
            }
        }
    }

    /**
     * 上传所有已选择的图片（支持1-3张）
     */
    private void uploadAllImages() {
        // 检查是否至少选择了一张图片
        if (positiveImageUri == null && backImageUri == null && handheldImageUri == null) {
            // 没有新图片，直接更新信息
            updateInfo();
            return;
        }
        loadingDialog.show();

        try {
            List<MultipartBody.Part> imageParts = new ArrayList<>();

            // 记录每个图片在列表中的位置
            final int positiveIndex = positiveImageUri != null ? imageParts.size() : -1;
            if (positiveImageUri != null) {
                addImagePart(imageParts, positiveImageUri);
            }

            final int backIndex = backImageUri != null ? imageParts.size() : -1;
            if (backImageUri != null) {
                addImagePart(imageParts, backImageUri);
            }

            final int handheldIndex = handheldImageUri != null ? imageParts.size() : -1;
            if (handheldImageUri != null) {
                addImagePart(imageParts, handheldImageUri);
            }

            apiService.homeUpload(imageParts).enqueue(new Callback<ResultData<HomeUploadData>>() {
                @Override
                public void onResponse(Call<ResultData<HomeUploadData>> call, Response<ResultData<HomeUploadData>> response) {
                    loadingDialog.dismiss();

                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        HomeUploadData uploadedImages = response.body().getData();

                        if (uploadedImages.getUrls() != null) {
                            List<String> urls = uploadedImages.getUrls();

                            // 根据之前记录的位置，把URL赋值给对应的变量
                            StringBuilder uploadedInfo = new StringBuilder("上传成功：");

                            // 正面图片
                            if (positiveIndex >= 0 && positiveIndex < urls.size()) {
                                positiveImageUrl = urls.get(positiveIndex);
                                uploadedInfo.append("正面、");
                            }

                            // 反面图片
                            if (backIndex >= 0 && backIndex < urls.size()) {
                                backImageUrl = urls.get(backIndex);
                                uploadedInfo.append("反面、");
                            }

                            // 手持图片
                            if (handheldIndex >= 0 && handheldIndex < urls.size()) {
                                handheldImageUrl = urls.get(handheldIndex);
                                uploadedInfo.append("手持、");
                            }

                            // 去掉最后的顿号
                            String result = uploadedInfo.toString().replaceAll("、$", "");
//                            MyToast.showCustom(MyInfo.this, result);

                            // 打印详细信息
//                            System.out.println("正面URL: " + positiveImageUrl);
//                            System.out.println("反面URL: " + backImageUrl);
//                            System.out.println("手持URL: " + handheldImageUrl);

                            // 图片上传成功后更新信息
                            updateInfo();
                        }
                    } else {
                        String errorMsg = response.body() != null ? response.body().getMsg() : "上传失败";
                        MyToast.showCustom(MyInfo.this, errorMsg);
                    }
                }

                @Override
                public void onFailure(Call<ResultData<HomeUploadData>> call, Throwable t) {
                    loadingDialog.dismiss();
                    MyToast.showCustom(MyInfo.this, "网络连接失败");
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            loadingDialog.dismiss();
            MyToast.showCustom(this, "处理图片失败: " + e.getMessage());
        }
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
    private void dataCreate() {
        binding.easyAdd.setOnClickListener(view -> {
            easyInput1 = binding.easyInput1.getText().toString().trim();
            easyInput2 = binding.easyInput2.getText().toString().trim();
            easyInput3 = binding.easyInput3.getText().toString().trim();
            if (easyInput1.isEmpty()) {
                return;
            }
            if (easyInput2.isEmpty()) {
                easyList.add(new PUserWallet());
                binding.easy2.setVisibility(View.VISIBLE);
            } else if (easyInput3.isEmpty()) {
                easyList.add(new PUserWallet());
                binding.easy3.setVisibility(View.VISIBLE);
            }
        });

        binding.easyBtn1.setOnClickListener(view -> {
            binding.easy2.setVisibility(View.GONE);
            binding.easyInput2.setText("");
            easyList.remove(1);
        });

        binding.easyBtn2.setOnClickListener(view -> {
            binding.easy3.setVisibility(View.GONE);
            binding.easyInput3.setText("");
            easyList.remove(2);
        });

        binding.jazzAdd.setOnClickListener(view -> {
            jazzInput1 = binding.jazzInput1.getText().toString().trim();
            jazzInput2 = binding.jazzInput2.getText().toString().trim();
            jazzInput3 = binding.jazzInput3.getText().toString().trim();
            if (jazzInput1.isEmpty()) {
                return;
            }
            if (jazzInput2.isEmpty()) {
                jazzList.add(new PUserWallet());
                binding.jazz2.setVisibility(View.VISIBLE);
            } else if (jazzInput3.isEmpty()) {
                jazzList.add(new PUserWallet());
                binding.jazz3.setVisibility(View.VISIBLE);
            }
        });
        binding.jazzBtn1.setOnClickListener(view -> {
            binding.jazz2.setVisibility(View.GONE);
            binding.jazzInput2.setText("");
            jazzList.remove(1);
        });
        binding.jazzBtn2.setOnClickListener(view -> {
            binding.jazz3.setVisibility(View.GONE);
            binding.jazzInput3.setText("");
            jazzList.remove(2);
        });
    }
    private void getpayChannel() {
        apiService.payChannel().enqueue(new Callback<ResultData<List<payChannelData>>>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(Call<ResultData<List<payChannelData>>> call, Response<ResultData<List<payChannelData>>> response) {
                if (Common.isValidReq(response)) {
                    payChannelList = response.body().getData();
                } else {
                    MyToast.showCustom(MyInfo.this, response.body().getMsg());
                }
            }

            @Override
            public void onFailure(Call<ResultData<List<payChannelData>>> call, Throwable t) {
                MyToast.showCustom(MyInfo.this, "网络超时");
            }
        });
    }
    private void getInfo() {
        myInfo = PrefsUtil.getUserInfo(MyInfo.this);
//        originalInfo = myInfo;
//        if (myInfo != null) {
//            // 加载头像 - 保存原始头像URL
//            if (myInfo.getAvatar() != null && !myInfo.getAvatar().isEmpty()) {
//                originalAvatarUrl = myInfo.getAvatar();
//                picasso.load(myInfo.getAvatar())
//                        .resize(CAPTCHA_IMAGE_WIDTH, CAPTCHA_IMAGE_HEIGHT)
//                        .into(binding.memberImg);
//            }
//
//            // 设置姓名
//            if (myInfo.getRealName() != null && !myInfo.getRealName().trim().isEmpty()) {
//                binding.memberName.setText(myInfo.getRealName().trim());
//            }
//
//            // 设置邮箱
//            if (myInfo.getEmail() != null) {
//                binding.memberEmail.setText(myInfo.getEmail());
//            }
//
//            // 设置银行账户
//            if (myInfo.getWalletAccount() != null && !myInfo.getWalletAccount().trim().isEmpty()) {
////                binding.memberBank.setText(myInfo.getWalletAccount());
//            }
//
//            if (myInfo.getWhatsApp() != null && !myInfo.getWhatsApp().trim().isEmpty()) {
//                binding.whatInput.setText(myInfo.getWhatsApp());
//            }
//            if (myInfo.getJazzcashArr() != null && !myInfo.getJazzcashArr().isEmpty()) {
//                List<PUserWallet> jazzList = myInfo.getJazzcashArr();
//                if (jazzList.size() > 0) {
//                    binding.jazzInput1.setText(jazzList.get(0).getAccount());
//                }
//                if (jazzList.size() > 1) {
//                    binding.jazzInput2.setText(jazzList.get(1).getAccount());
//                    binding.jazz2.setVisibility(View.VISIBLE);
//                }
//                if (jazzList.size() > 2) {
//                    binding.jazzInput3.setText(jazzList.get(2).getAccount());
//                    binding.jazz3.setVisibility(View.VISIBLE);
//                }
//            }
//            if (myInfo.getEasypaisaArr() != null && !myInfo.getEasypaisaArr().isEmpty()) {
//                List<PUserWallet> easyList = myInfo.getEasypaisaArr();
//                if (easyList.size() > 0) {
//                    binding.easyInput1.setText(easyList.get(0).getAccount());
//                }
//                if (easyList.size() > 1) {
//                    binding.easyInput2.setText(easyList.get(1).getAccount());
//                    binding.easy2.setVisibility(View.VISIBLE);
//                }
//                if (easyList.size() > 2) {
//                    binding.easyInput3.setText(easyList.get(2).getAccount());
//                    binding.easy3.setVisibility(View.VISIBLE);
//                }
//            }
//            // 设置身份证号
//            if (myInfo.getCnic() != null && !myInfo.getCnic().trim().isEmpty()) {
//                binding.memberCnic.setText(myInfo.getCnic());
//            }
//
//            // 保存原始图片URL
//            if (myInfo.getIdCardFront() != null) {
//                originalPositiveImageUrl = myInfo.getIdCardFront();
//            }
//            if (myInfo.getIdCardReverse() != null) {
//                originalBackImageUrl = myInfo.getIdCardReverse();
//            }
//            if (myInfo.getIdCardHandheld() != null) {
//                originalHandheldImageUrl = myInfo.getIdCardHandheld();
//            }
//
//            // 加载身份证图片（如果有）
//            if (myInfo.getIdCardFront()!= null && !myInfo.getIdCardFront().isEmpty()) {
//                picasso.load(myInfo.getIdCardFront())
//                        .resize(200, 150)
//                        .into(binding.positiveIdentity);
//            }
//
//            if (myInfo.getIdCardReverse() != null && !myInfo.getIdCardReverse().isEmpty()) {
//                picasso.load(myInfo.getIdCardReverse())
//                        .resize(200, 150)
//                        .into(binding.reverseSide);
//            }
//
//            if (myInfo.getIdCardHandheld() != null && !myInfo.getIdCardHandheld().isEmpty()) {
//                picasso.load(myInfo.getIdCardHandheld())
//                        .resize(200, 150)
//                        .into(binding.handheld);
//            }
//        } else {
            apiService.getInfo().enqueue(new Callback<ResultData<GetUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetUserInfoData>> call, Response<ResultData<GetUserInfoData>> response) {
                if (Common.isValidReq(response)) {
                    myInfo = response.body().getData();
                    // 保存原始数据用于比较
                    originalInfo = myInfo;
                    if (myInfo != null) {
                        // 加载头像 - 保存原始头像URL
                        if (myInfo.getAvatar() != null && !myInfo.getAvatar().isEmpty()) {
                            originalAvatarUrl = myInfo.getAvatar();
                            picasso.load(myInfo.getAvatar())
                                    .resize(CAPTCHA_IMAGE_WIDTH, CAPTCHA_IMAGE_HEIGHT)
                                    .into(binding.memberImg);
                        }

                        // 设置姓名
                        if (myInfo.getRealName() != null && !myInfo.getRealName().trim().isEmpty()) {
                            binding.memberName.setText(myInfo.getRealName().trim());
                        }

                        // 设置邮箱
                        if (myInfo.getEmail() != null) {
                            binding.memberEmail.setText(myInfo.getEmail());
                        }

                        // 设置银行账户
                        if (myInfo.getWalletAccount() != null && !myInfo.getWalletAccount().trim().isEmpty()) {
//                            binding.memberBank.setText(myInfo.getWalletAccount());
                        }

                        // whatsapp
                        if (myInfo.getWhatsApp() != null) {
                            binding.whatInput.setText(myInfo.getWhatsApp());
                        }
                        if (myInfo.getJazzcashArr() != null && !myInfo.getJazzcashArr().isEmpty()) {
                            jazzList = myInfo.getJazzcashArr();
                            for (int i = 0; i < jazzList.size(); i++) {
                                if (i == 0) {
                                    binding.jazzInput1.setText(jazzList.get(0).getAccount());
                                }
                                if (i == 1) {
                                    binding.jazzInput2.setText(jazzList.get(1).getAccount());
                                    binding.jazz2.setVisibility(View.VISIBLE);
                                }
                                if (i == 2) {
                                    binding.jazzInput3.setText(jazzList.get(2).getAccount());
                                    binding.jazz3.setVisibility(View.VISIBLE);
                                }
                            }
                        } else {
                            jazzList.add(new PUserWallet());
                        }
                        if (myInfo.getEasypaisaArr() != null && !myInfo.getEasypaisaArr().isEmpty()) {
                            easyList = myInfo.getEasypaisaArr();

                            for (int i = 0; i < easyList.size(); i++) {
                                if (i == 0) {
                                   binding.easyInput1.setText(easyList.get(0).getAccount());
                                }
                                if (i == 1) {
                                    binding.easyInput2.setText(easyList.get(1).getAccount());
                                    binding.easy2.setVisibility(View.VISIBLE);
                                }
                                if (i == 2) {
                                    binding.easyInput3.setText(easyList.get(2).getAccount());
                                    binding.easy3.setVisibility(View.VISIBLE);
                                }
                            }
                        } else {
                            easyList.add(new PUserWallet());
                        }
                        // 设置身份证号
                        if (myInfo.getCnic() != null && !myInfo.getCnic().trim().isEmpty()) {
                            binding.memberCnic.setText(myInfo.getCnic());
                        }

                        // 保存原始图片URL
                        if (myInfo.getIdCardFront() != null) {
                            originalPositiveImageUrl = myInfo.getIdCardFront();
                        }
                        if (myInfo.getIdCardReverse() != null) {
                            originalBackImageUrl = myInfo.getIdCardReverse();
                        }
                        if (myInfo.getIdCardHandheld() != null) {
                            originalHandheldImageUrl = myInfo.getIdCardHandheld();
                        }

                        // 加载身份证图片（如果有）
                        if (myInfo.getIdCardFront()!= null && !myInfo.getIdCardFront().isEmpty()) {
                            picasso.load(myInfo.getIdCardFront())
                                    .resize(200, 150)
                                    .into(binding.positiveIdentity);
                        }

                        if (myInfo.getIdCardReverse() != null && !myInfo.getIdCardReverse().isEmpty()) {
                            picasso.load(myInfo.getIdCardReverse())
                                    .resize(200, 150)
                                    .into(binding.reverseSide);
                        }

                        if (myInfo.getIdCardHandheld() != null && !myInfo.getIdCardHandheld().isEmpty()) {
                            picasso.load(myInfo.getIdCardHandheld())
                                    .resize(200, 150)
                                    .into(binding.handheld);
                        }
                    }
                } else {
                    MyToast.showCustom(MyInfo.this, response.body() != null ? response.body().getMsg() : "获取信息失败");
                }
            }

            @Override
            public void onFailure(Call<ResultData<GetUserInfoData>> call, Throwable t) {
                MyToast.showCustom(MyInfo.this, "网络连接失败");
            }
        });
//        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }

    /**
     * 判断数据是否有变化（包含头像）
     */
//    private boolean hasDataChanged() {
//        String currentName = binding.memberName.getText().toString().trim();
//        String currentCnic = binding.memberCnic.getText().toString().trim();
////        String currentBank = binding.currentBank.getText().toString().trim();
//        whatInput = binding.whatInput.getText().toString().trim();
//        easyInput1 = binding.easyInput1.getText().toString().trim();
//        easyInput2 = binding.easyInput2.getText().toString().trim();
//        easyInput3 = binding.easyInput3.getText().toString().trim();
//        jazzInput1 = binding.jazzInput1.getText().toString().trim();
//        jazzInput2 = binding.jazzInput2.getText().toString().trim();
//        jazzInput3 = binding.jazzInput3.getText().toString().trim();
//
//        boolean nameChanged = originalInfo != null && !Objects.equals(currentName, originalInfo.getRealName());
//        boolean whatChanged = originalInfo != null && !Objects.equals(whatInput, originalInfo.getWhatsApp());
//        boolean cnicChanged = originalInfo != null && !Objects.equals(currentCnic, originalInfo.getCnic());
////        boolean easyListChanged = originalInfo != null && !Objects.equals(easyList, originalInfo.getEasypaisaArr());
////        boolean jazzListChanged = originalInfo != null && !Objects.equals(jazzList, originalInfo.getJazzcashArr());
//        boolean easyShow1 = false;
//        boolean easyShow2 = false;
//        boolean easyShow3 = false;
//        boolean jazzShow1 = false;
//        boolean jazzShow2 = false;
//        boolean jazzShow3 = false;
//
//// 检查 Easypaisa 列表
//        List<PUserWallet> easyList = originalInfo.getEasypaisaArr();
//        System.out.println("z;;;aau" + easyList.get(0) + "<><>" +binding.easyInput1.getText().toString().trim());
//        if (easyList != null) {
//            easyShow1 = easyList.size() > 0 ? Objects.equals(easyList.get(0).getAccount(), binding.easyInput1.getText().toString().trim()) : false;
//            easyShow2 = easyList.size() > 1 ? Objects.equals(easyList.get(1).getAccount(), binding.easyInput2.getText().toString().trim()) : false;
//            easyShow3 = easyList.size() > 2 ? Objects.equals(easyList.get(2).getAccount(), binding.easyInput3.getText().toString().trim()) : false;
//        }
//
//// 检查 Jazzcash 列表
//        List<PUserWallet> jazzList = originalInfo.getJazzcashArr();
//        if (jazzList != null) {
//            jazzShow1 = jazzList.size() > 0 ? Objects.equals(jazzList.get(0).getAccount(), binding.jazzInput1.getText().toString().trim()) : false;
//            jazzShow2 = jazzList.size() > 1 ? Objects.equals(jazzList.get(1).getAccount(), binding.jazzInput2.getText().toString().trim()) : false;
//            jazzShow3 = jazzList.size() > 2 ? Objects.equals(jazzList.get(2).getAccount(), binding.jazzInput3.getText().toString().trim()) : false;
//        }
//        // 图片URL是否有变化（新上传的图片）
//        boolean frontImageChanged = positiveImageUrl != null && !positiveImageUrl.isEmpty() && !positiveImageUrl.equals(originalPositiveImageUrl);
//        boolean backImageChanged = backImageUrl != null && !backImageUrl.isEmpty() && !backImageUrl.equals(originalBackImageUrl);
//        boolean handheldImageChanged = handheldImageUrl != null && !handheldImageUrl.isEmpty() && !handheldImageUrl.equals(originalHandheldImageUrl);
//
//        // 头像是否有变化
//        boolean avatarChanged = avatarImageUrl != null && !avatarImageUrl.isEmpty() && !avatarImageUrl.equals(originalAvatarUrl);
//
//        System.out.println("wzaaaa" + nameChanged  + "||" + cnicChanged  + "||" + whatChanged  + "||" +  easyShow1 + "||" + easyShow2  + "||" + easyShow3  + "||" +  jazzShow1  + "||" +  jazzShow2  + "||" +  jazzShow3  + "||" +
//                frontImageChanged  + "||" +  backImageChanged  + "||" +  handheldImageChanged + "||" +
//                avatarChanged);
//        // || bankChanged
//        return nameChanged  || cnicChanged || whatChanged || easyShow1 || easyShow2 || easyShow3 || jazzShow1 || jazzShow2 || jazzShow3 ||
//                frontImageChanged || backImageChanged || handheldImageChanged ||
//                avatarChanged;
//
//    }

    private void updateInfo() {
        whatInput = binding.whatInput.getText().toString().trim();
        easyInput1 = binding.easyInput1.getText().toString().trim();
        easyInput2 = binding.easyInput2.getText().toString().trim();
        easyInput3 = binding.easyInput3.getText().toString().trim();
        jazzInput1 = binding.jazzInput1.getText().toString().trim();
        jazzInput2 = binding.jazzInput2.getText().toString().trim();
        jazzInput3 = binding.jazzInput3.getText().toString().trim();
            if ((easyInput1 == null || easyInput1.isEmpty()) &&
                    (easyInput2 == null || easyInput2.isEmpty()) &&
                    (easyInput3 == null || easyInput3.isEmpty()) &&
                    (jazzInput1 == null || jazzInput1.isEmpty()) &&
                    (jazzInput2 == null || jazzInput2.isEmpty()) &&
                    (jazzInput3 == null || jazzInput3.isEmpty())) {
            MyToast.showCustom(this, "至少填写一个钱包账户");
            return;
        }

        String[] easyInputs = {easyInput1, easyInput2, easyInput3};

        String[] jazzInputs = {jazzInput1, jazzInput2, jazzInput3};

        // Easypaisa
        int easySort = 0;
        for (PUserWallet data : easyList) {
            data.setAccount(easyInputs[easySort]);
            if (data.getAccount() != null && !data.getAccount().isEmpty()) {
                if (data.getAccount().charAt(0) != '0') {
                    data.setAccount("0" + data.getAccount());
                }
                if (!Validator.isValidPhone(data.getAccount())) {
                    MyToast.showCustom(this, "Easypaisa账户格式错误");
                    return;
                }
            }
            easySort++;
        }

        // Jazzcash
        int jszzSort = 0;
        for (PUserWallet data : jazzList) {
            data.setAccount(jazzInputs[jszzSort]);
            if (data.getAccount() != null && !data.getAccount().isEmpty()) {
                if (data.getAccount().charAt(0) != '0') {
                    data.setAccount("0" + data.getAccount());
                }
                if (!Validator.isValidPhone(data.getAccount())) {
                    MyToast.showCustom(this, "Easypaisa账户格式错误");
                    return;
                }
            }
            jszzSort++;
        }

        String memberName = binding.memberName.getText().toString().trim();
        String memberCnic = binding.memberCnic.getText().toString().trim();

        // 如果没有新上传的图片，使用原有的图片URL
        String finalFrontImageUrl = positiveImageUrl != null ? positiveImageUrl : originalPositiveImageUrl;
        String finalBackImageUrl = backImageUrl != null ? backImageUrl : originalBackImageUrl;
        String finalHandheldImageUrl = handheldImageUrl != null ? handheldImageUrl : originalHandheldImageUrl;

        // 判断数据是否有变化
//        if (!hasDataChanged()) {
//            MyToast.showCustom(this, "数据未发生变化");
//            return;
//        }

        loadingDialog.show();
        saveIDCardInfoQo data = saveIDCardInfoQo.builder()
                .realName(memberName)
                .idCardFront(finalFrontImageUrl)
                .idCardReverse(finalBackImageUrl)
                .idCardHandheld(finalHandheldImageUrl)
                .cnic(memberCnic)
//                .walletAccount(memberBank)
                .whatsApp(whatInput)
                .easypaisaArr(easyList)
                .jazzcashArr(jazzList)
                .build();
        apiService.updateInfo(data).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                loadingDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    MyToast.showCustom(MyInfo.this, response.body().getMsg());
                    if (myInfo != null) {
                        // 修改字段值
                        myInfo.setRealName(memberName);
                        myInfo.setIdCardFront(finalFrontImageUrl);
                        myInfo.setIdCardReverse(finalBackImageUrl);
                        myInfo.setIdCardHandheld(finalHandheldImageUrl);
                        myInfo.setCnic(memberCnic);
                        myInfo.setWhatsApp(whatInput);
                        myInfo.setEasypaisaArr(easyList);
                        myInfo.setJazzcashArr(jazzList);
//                        myInfo.setWalletAccount(memberBank);
                        // 修改完成后，重新保存回 SharedPreferences
                        PrefsUtil.saveUserInfo(MyInfo.this, myInfo);
                    }
                } else {
                    MyToast.showCustom(MyInfo.this, "更新失败");
                }
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                loadingDialog.dismiss();
                runOnUiThread(() -> {
                    MyToast.showCustom(MyInfo.this, "网络请求失败");
                });
            }
        });
    }

    /**
     * 上传头像图片
     */
    private void goUpheaderImg() {
        if (avatarImageUri == null) {
            MyToast.showCustom(this, "请先选择头像图片");
            return;
        }

        loadingDialog.show();

        try {
            List<MultipartBody.Part> imageParts = new ArrayList<>();
            addImagePart(imageParts, avatarImageUri);
            apiService.homeUpload(imageParts).enqueue(new Callback<ResultData<HomeUploadData>>() {
                @Override
                public void onResponse(Call<ResultData<HomeUploadData>> call, Response<ResultData<HomeUploadData>> response) {
                    loadingDialog.dismiss();

                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        HomeUploadData uploadedImages = response.body().getData();

                        if (uploadedImages.getUrls() != null && !uploadedImages.getUrls().isEmpty()) {
                            avatarImageUrl = uploadedImages.getUrls().get(0);
                            // 可选：上传成功后直接更新信息
                            updateAvatar();
                        }
                    } else {
                        String errorMsg = response.body() != null ? response.body().getMsg() : "上传失败";
                        MyToast.showCustom(MyInfo.this, errorMsg);
                    }
                }

                @Override
                public void onFailure(Call<ResultData<HomeUploadData>> call, Throwable t) {
                    loadingDialog.dismiss();
                    MyToast.showCustom(MyInfo.this, "网络连接失败");
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            loadingDialog.dismiss();
            MyToast.showCustom(this, "处理图片失败: " + e.getMessage());
        }
    }

    private void updateAvatar() {
        String finalAvatarUrl = avatarImageUrl != null ? avatarImageUrl : originalAvatarUrl;
        UpdateAvatarQo data = UpdateAvatarQo.builder().avatar(finalAvatarUrl).build();
        apiService.updateAvatar(data).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if(Common.isValidReq(response)){
                    MyToast.showCustom(MyInfo.this, "头像上传成功");
                    if (myInfo != null) {
                        // 修改字段值
                        myInfo.setAvatar(finalAvatarUrl);
                        // 修改完成后，重新保存回 SharedPreferences
                        PrefsUtil.saveUserInfo(MyInfo.this, myInfo);
                    }
                } else {
                    MyToast.showCustom(getBaseContext(), response.body().getMsg());
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                MyToast.showCustom(getBaseContext(), "网络超时");
            }
        });
    }
}