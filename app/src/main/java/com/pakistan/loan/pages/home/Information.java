package com.pakistan.loan.pages.home;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.support.annotation.Nullable;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.gson.Gson;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityHomeInformationBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.IsAppAuthQo;
import com.pakistan.loan.model.ReportPermissionQo;
import com.pakistan.loan.model.SaveIDCardInfoQo;
import com.pakistan.loan.utils.AppInfo;
import com.pakistan.loan.utils.AppListHelper;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.utils.SmsHelper;
import com.pakistan.loan.utils.SmsInfo;
import com.pakistan.loan.utils.Validator;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Information extends AppCompatActivity {

    private ActivityHomeInformationBinding binding;
//    private String frontUrl;
//    private String backUrl;
//    private String handheldUrl;
//    private String contactName;
//    private String contactPhone;
//    private String contactName2;
//    private String contactPhone2;
    private List<String> easyList = new ArrayList<>();
    private List<String> jazzList = new ArrayList<>();
    private GetUserInfoData myInfo = new GetUserInfoData();

    String nameInput;
    String cnicInput;
    String whatInput;
    String easyInput1;
    String easyInput2;
    String easyInput3;
    String jazzInput1;
    String jazzInput2;
    String jazzInput3;
    String addressInput;
    String workInput;
    private IsAppAuthQo isAppAuthData;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int REQUEST_SETTINGS_CODE = 200; // 经纬度
    private static final int REQUEST_SMS_CODE = 201; // 短信
    private BigDecimal lat = BigDecimal.ZERO;
    private BigDecimal lon = BigDecimal.ZERO;
    private final ActivityResultLauncher<String> requestPermissionLauncher2 =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    System.out.println("==================xx 同意了 获取经纬度");
                    getCurrentLocation();
                } else {
                    System.out.println("==================xx 不同意 获取经纬度");
                    MyToast.showCustom(this, getString(R.string.location_permission_risk));
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            goToSettings(5);
                        }
                    }, 1000);
                }
            });

    // 权限回调
//    private final ActivityResultLauncher<String> requestPermissionLauncher =
//            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
//                if (isGranted) {
//                    boolean hasPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
//                            == PackageManager.PERMISSION_GRANTED;
//
//                    System.out.println("==回调参数 isGranted: " + isGranted);
//                    System.out.println("==实际权限状态 hasPermission: " + hasPermission);
//                    System.out.println("==================xx 同意了 短信");
//                    checkPermissionAndReadSms(2);
//                } else {
//                    System.out.println("==================xx 不同意了 短信");
//                    MyToast.showCustom(this, getString(R.string.sms_permission_risk));
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            goToSettings(2);
//                        }
//                    }, 1000);
//                }
//            });
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHomeInformationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Common.transparentStatusBar(this);
        int statusBarHeight = Common.getStatusBarHeight(this);

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );
        binding.toolbar.setOnClickListener(v -> {
            finish();
        });
//        Intent intent = getIntent();
//
//        // 接收基本类型
//        frontUrl = intent.getStringExtra("front_image_url");
//        backUrl = intent.getStringExtra("back_image_url");
//        handheldUrl = intent.getStringExtra("handheld_image_url");
//
//        contactName = intent.getStringExtra("contact_name");
//        contactPhone = intent.getStringExtra("contact_phone");
//        contactName2 = intent.getStringExtra("contact_name2");
//        contactPhone2 = intent.getStringExtra("contact_phone2");

        isAppAuth();

        binding.GoLoan.setOnClickListener(v -> {
            if (ClickUtils.isFastClick(1000)) {
                return;
            }
            callRegisterApi();
        });
        dataCreate();
    }
    private void isAppAuth() {
        apiService.isAppAuth().enqueue(new Callback<ResultData<IsAppAuthQo>>() {
            @Override
            public void onResponse(Call<ResultData<IsAppAuthQo>> call, Response<ResultData<IsAppAuthQo>> response) {
                isAppAuthData = response.body().getData();
                System.out.println("scsccss" +  isAppAuthData);
                if (isAppAuthData.getIsReportLocation() == 0) {
                    // 经纬度
                    getcheckPermissionAndGetLocation();
                }
            }
            @Override
            public void onFailure(Call<ResultData<IsAppAuthQo>> call, Throwable t) {
            }
        });
    }
    // 拉起系统界面 ================================================================================================================
    private void goToSettings(Integer type) {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + this.getPackageName()));
        if (type == 2) {
//            startActivityForResult(intent, REQUEST_SMS_CODE); // 短信
        } else if (type == 5) {
            startActivityForResult(intent, REQUEST_SETTINGS_CODE); // 经纬度
        }
    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SETTINGS_CODE) {
            System.out.println("==================xx 从系统界面返回 经纬度");
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                MyToast.showCustom(this, getString(R.string.please_enable_location_permission));
            }
        }
        if (requestCode == REQUEST_SMS_CODE) {
            System.out.println("==================xx 从系统界面返回 短信");
//            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED) {
//                readSms();
//            } else {
//                MyToast.showCustom(this, getString(R.string.please_enable_sms_permission));
//            }
        }
    }
    // 经纬度 ====================================================================================================================
    private void getcheckPermissionAndGetLocation() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        checkPermissionAndGetLocation();
    }
    private void checkPermissionAndGetLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher2.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        } else {
            getCurrentLocation();
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                lat = BigDecimal.valueOf(location.getLatitude());
                lon = BigDecimal.valueOf(location.getLongitude());
                System.out.println("纬度: " + lat + "经度: " + lon);
                ReportPermissionQo data = new ReportPermissionQo();
                data.setType(5);
                data.setLat(lat);
                data.setLon(lon);
                reportPermission(data);
            } else {
                System.out.println("无法获取位置，请检查GPS是否开启");
                ReportPermissionQo data = new ReportPermissionQo();
                data.setType(5);
                data.setLat(lat);
                data.setLon(lon);
                reportPermission(data);
            }
        });
    }
//    private void checkPermissionAndReadSms(Integer type) {
//        // 正常权限检查
//        int permissionStatus = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS);
//        if (permissionStatus == PackageManager.PERMISSION_GRANTED) {
//            System.out.println("=======有权限了吗");
//            readSms();
//        } else {
//            if (type == 1) {
//                requestPermissionLauncher.launch(Manifest.permission.READ_SMS);
//            } else {
//                MyToast.showCustom(this, getString(R.string.sms_permission_risk));
//                new Handler().postDelayed(() -> goToSettings(2), 1000);
//            }
//        }
//    }
//    private void readSms() {
//        new Thread(() -> {
//            List<SmsInfo> smsList = SmsHelper.getAllSms(this);
//            System.out.println("====短信" + new Gson().toJson(smsList));
//            runOnUiThread(() -> {
//                ReportPermissionQo data = new ReportPermissionQo();
//                data.setType(2);
//                data.setSmsList(smsList);
//                reportPermission(data);
//            });
//        }).start();
//    }
    public void reportPermission(ReportPermissionQo data) {
        apiService.reportPermission(data).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (data.getType() == 5) {
                    // 经纬度
                    System.out.println("==================xx 经纬度 6666666666666666666666");
                    isAppAuthData.setIsReportLocation(1);
                } else if (data.getType() == 2) {
                    // 短信
                    System.out.println("==================xx 短信 6666666666666666666666" + new Gson().toJson(data.getSmsList()));
//                    isAppAuthData.setIsReportSms(1);
                    goNext();
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
            }
        });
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
                binding.easy2.setVisibility(View.VISIBLE);
            } else if (easyInput3.isEmpty()) {
                binding.easy3.setVisibility(View.VISIBLE);
            }
        });
        binding.easyBtn1.setOnClickListener(view -> {
            binding.easy2.setVisibility(View.GONE);
            binding.easyInput2.setText("");
        });
        binding.easyBtn2.setOnClickListener(view -> {
            binding.easy3.setVisibility(View.GONE);
            binding.easyInput3.setText("");
        });
        binding.jazzAdd.setOnClickListener(view -> {
            jazzInput1 = binding.jazzInput1.getText().toString().trim();
            jazzInput2 = binding.jazzInput2.getText().toString().trim();
            jazzInput3 = binding.jazzInput3.getText().toString().trim();
            if (jazzInput1.isEmpty()) {
                return;
            }
            if (jazzInput2.isEmpty()) {
                binding.jazz2.setVisibility(View.VISIBLE);
            } else if (jazzInput3.isEmpty()) {
                binding.jazz3.setVisibility(View.VISIBLE);
            }
        });
        binding.jazzBtn1.setOnClickListener(view -> {
            binding.jazz2.setVisibility(View.GONE);
            binding.jazzInput2.setText("");
        });
        binding.jazzBtn2.setOnClickListener(view -> {
            binding.jazz3.setVisibility(View.GONE);
            binding.jazzInput3.setText("");
        });
    }
    private void callRegisterApi() {
//        System.out.println("==权限" + isAppAuthData.getIsReportLocation() + isAppAuthData.getIsReportSms());
        if (isAppAuthData.getIsReportLocation() == 0) {
            getcheckPermissionAndGetLocation();
        }
//        else if (isAppAuthData.getIsReportSms() == 0) {
//            checkPermissionAndReadSms(1);
//        }
        else {
            goNext();
        }
    }
    private void goNext() {
        nameInput = binding.nameInput.getText().toString().trim();
        cnicInput = binding.cnicInput.getText().toString().trim();
        whatInput = binding.whatInput.getText().toString().trim();
        easyInput1 = binding.easyInput1.getText().toString().trim();
        easyInput2 = binding.easyInput2.getText().toString().trim();
        easyInput3 = binding.easyInput3.getText().toString().trim();
        jazzInput1 = binding.jazzInput1.getText().toString().trim();
        jazzInput2 = binding.jazzInput2.getText().toString().trim();
        jazzInput3 = binding.jazzInput3.getText().toString().trim();

        addressInput = binding.addressInput.getText().toString().trim();
        workInput = binding.workInput.getText().toString().trim();

        if (nameInput.isEmpty()) {
            MyToast.showCustom(this, getString(R.string.error_name_required));
            return;
        }
        if (cnicInput.isEmpty()) {
            MyToast.showCustom(this, getString(R.string.error_cnic_required));
            return;
        }
        if (cnicInput.length() != 13) {
            MyToast.showCustom(this, getString(R.string.error_cnic_invalid));
            return;
        }
        if (whatInput.isEmpty()) {
            MyToast.showCustom(this, getString(R.string.error_whatsapp_required));
            return;
        }
        if (easyInput1.isEmpty() && jazzInput2.isEmpty() && jazzInput3.isEmpty() && jazzInput1.isEmpty() && easyInput2.isEmpty() && easyInput3.isEmpty()) {
            MyToast.showCustom(this, getString(R.string.error_wallet_required));
            return;
        }
        if (addressInput.isEmpty()) {
            MyToast.showCustom(this, getString(R.string.please_enter_residential_address));
            return;
        }
        String[] easyInputs = {easyInput1, easyInput2, easyInput3};
        String[] jazzInputs = {jazzInput1, jazzInput2, jazzInput3};
        // Easypaisa
        for (String input : easyInputs) {
            if (input != null && !input.isEmpty()) {
                if (input.charAt(0) != '0') {
                    input = "0" + input;
                }
                if (!Validator.isValidPhone(input)) {
                    MyToast.showCustom(this, getString(R.string.error_easypaisa_invalid));
                    return;
                }
                easyList.add(input);
            }
        }
        // Jazzcash
        for (String input : jazzInputs) {
            if (input != null && !input.isEmpty()) {
                if (input.charAt(0) != '0') {
                    input = "0" + input;
                }
                if (!Validator.isValidPhone(input)) {
                    MyToast.showCustom(this, getString(R.string.error_jazzcash_invalid));
                    return;
                }
                jazzList.add(input);
            }
        }
        if (isAppAuthData.getIsReportLocation() == 0) {
            MyToast.showCustom(this, getString(R.string.please_enable_location_permission));
            return;
        }
//        if (isAppAuthData.getIsReportSms() == 0) {
//            MyToast.showCustom(this, getString(R.string.please_enable_sms_permission));
//            return;
//        }
        Intent intent = new Intent(Information.this, FillEmergencyActivity.class);
        intent.putExtra("real_name", nameInput);
        intent.putExtra("cnic", cnicInput);
        intent.putExtra("whats_app", whatInput);
        intent.putExtra("address", addressInput);
        intent.putExtra("work", workInput);
        intent.putStringArrayListExtra("easypaisa", new ArrayList<>(easyList));
        intent.putStringArrayListExtra("jazzcash", new ArrayList<>(jazzList));
        startActivity(intent);
//        String cardType = getIntent().getStringExtra("ocr_type");
//        String idNumber = getIntent().getStringExtra("ocr_id_number");
//        String name = getIntent().getStringExtra("ocr_name");
//        String nameUr = getIntent().getStringExtra("ocr_name_ur");
//        String fatherName = getIntent().getStringExtra("ocr_father_name");
//        String birthday = getIntent().getStringExtra("ocr_birthday");
//        String gender = getIntent().getStringExtra("ocr_gender");
//        String issueDate = getIntent().getStringExtra("ocr_issue_date");
//        String expiryDate = getIntent().getStringExtra("ocr_expiry_date");
//        String countryOfStay = getIntent().getStringExtra("ocr_country_of_stay");
//        float score = getIntent().getFloatExtra("live_score", 0.0f);
//        System.out.println("xxxx==xxxx4" + cardType);
//        System.out.println("xxxx==xxxx4" + idNumber);
//        System.out.println("xxxx==xxxx4" + name);
//        System.out.println("xxxx==xxxx4" + nameUr);
//        System.out.println("xxxx==xxxx4" + birthday);
//        System.out.println("xxxx==xxxx4" + score);
//        System.out.println("xxxx==xxxx4" + frontUrl);
//        System.out.println("xxxx==xxxx4" + backUrl);
//        System.out.println("xxxx==xxxx4" + handheldUrl);
//        SaveIDCardInfoQo CardInfo = SaveIDCardInfoQo.builder()
//                .ocrCardType(cardType)
//                .ocrCnic(idNumber)
//                .ocrName(name)
//                .ocrNameUrdu(nameUr)
//                .ocrFatherName(fatherName)
//                .ocrBirthday(birthday)
//                .ocrGerder(gender)
//                .ocrActivationDate(issueDate)
//                .ocrExpiryDate(expiryDate)
//                .ocrCountry(countryOfStay)
//                .idCardFront(frontUrl)
//                .idCardReverse(backUrl)
//                .idCardHandheld(handheldUrl)
//                .ocrScore(score)
//                .contactName(contactName)
//                .contactPhone(contactPhone)
//                .contactName2(contactName2)
//                .contactPhone2(contactPhone2)
//                .realName(nameInput)
//                .cnic(cnicInput)
//                .whatsApp(whatInput)
//                .easypaisa(easyList)
//                .jazzcash(jazzList)
//                .build();
//        apiService.saveIDCardInfo(CardInfo).enqueue(new Callback<ResultData<Object>>() {
//            @Override
//            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
//                if (Common.isValidReq(response) && response.body() != null) {
//                    Intent intents = new Intent(Information.this, NumberLoans.class);
//                    MyToast.showCustom(Information.this, getString(R.string.msg_submit_success));
//                    // 修改字段值
//                    myInfo.setRealName(nameInput);
//                    myInfo.setIdCardFront(frontUrl);
//                    myInfo.setIdCardReverse(backUrl);
//                    myInfo.setIdCardHandheld(handheldUrl);
//                    myInfo.setWhatsApp(whatInput);
//                    myInfo.setCnic(cnicInput);
//                    myInfo.setEasypaisa(easyList);
//                    myInfo.setJazzcash(jazzList);
//                    myInfo.setContactName(contactName);
//                    myInfo.setContactPhone(contactPhone);
//                    myInfo.setContactName2(contactName2);
//                    myInfo.setContactPhone2(contactPhone2);
//                    // 修改完成后，重新保存回 SharedPreferences
//                    PrefsUtil.saveUserInfo(Information.this, myInfo);
//                    startActivity(intents);
//                    System.out.println("intentsintentsintentsintents" + intents);
//                } else {
//                    String errorMsg = response.body() != null ? response.body().getMsg() : getString(R.string.msg_submit_failed);
//                    MyToast.showCustom(Information.this, errorMsg);
//                }
//            }
//            @Override
//            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
//                MyToast.showCustom(Information.this, getString(R.string.error_network_timeout));
//            }
//        });
    }
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (v != null && (v instanceof EditText)) {
                int[] location = new int[2];
                v.getLocationOnScreen(location);
                int x = location[0], y = location[1];
                // 判断点击位置是否在 EditText 外部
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
}