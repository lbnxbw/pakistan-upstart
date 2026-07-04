package com.pakistan.loan.pages.home;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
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
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.ActivityHomeInformationBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.IsAppAuthQo;
import com.pakistan.loan.model.ReportPermissionQo;
import com.pakistan.loan.model.SaveIDCardInfoQo;
import com.pakistan.loan.pages.my.changeBank;
import com.pakistan.loan.pages.my.changeGcash;
import com.pakistan.loan.utils.AppInfo;
import com.pakistan.loan.utils.AppListHelper;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.LocationHelper;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PasteDetectEditText;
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
    private List<String> easyList = new ArrayList<>();
    private List<String> jazzList = new ArrayList<>();
    private List<String> gcashList = new ArrayList<>();  // 新增 GCash 列表
    private GetUserInfoData myInfo = new GetUserInfoData();

//    String nameInput;
//    String cnicInput;
//    String whatInput;
    String easyInput1;
    String easyInput2;
    String easyInput3;
    String jazzInput1;
    String jazzInput2;
    String jazzInput3;
    String gcashInput1;  // 新增 GCash 输入
    String gcashInput2;  // 新增 GCash 输入
    String gcashInput3;  // 新增 GCash 输入
//    String addressInput;
//    String workInput;
//    String emailInput;
//    private int cnicCopy = 0;
//    private String sexText = "M";
    private IsAppAuthQo isAppAuthData;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int REQUEST_SETTINGS_CODE = 200;
    private static final int REQUEST_SMS_CODE = 201;
    private BigDecimal lat = BigDecimal.ZERO;
    private BigDecimal lon = BigDecimal.ZERO;

    private LocationHelper locationHelper;
    private final ActivityResultLauncher<String> requestPermissionLauncher2 =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    System.out.println("==================xx 同意了 获取经纬度");
                    getSingleLocation();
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
        saveUserInfoProgress();
        isAppAuth();
        binding.GoLoan.setOnClickListener(v -> {
            if (ClickUtils.isFastClick(1000)) {
                return;
            }
            callRegisterApi();
        });
        if (AppConfig.COUNTRY.equals("PK")) {
            binding.pakistanCash.setVisibility(View.VISIBLE);
        } else {
            binding.philippinesCash.setVisibility(View.VISIBLE);
        }
//        PasteDetectEditText etInput = findViewById(R.id.cnic_input);

//        etInput.setOnPasteListener(content -> {
//            cnicCopy = 1;
//            // 内容是通过粘贴输入的
//            System.out.println("===粘贴了");
//        });

        locationHelper = LocationHelper.getInstance(this);
        getcheckPermissionAndGetLocation();
        dataCreate();
    }
    private void saveUserInfoProgress() {
        apiService.saveUserInfoProgress(0).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    System.out.println("=== 埋点 0");
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
            }
        });
    }
    private void isAppAuth() {
        apiService.isAppAuth().enqueue(new Callback<ResultData<IsAppAuthQo>>() {
            @Override
            public void onResponse(Call<ResultData<IsAppAuthQo>> call, Response<ResultData<IsAppAuthQo>> response) {
                isAppAuthData = response.body().getData();
                System.out.println("=== 当前位置" +  isAppAuthData.getIsReportLocation());
                if (isAppAuthData.getIsReportLocation() == 0) {
                    System.out.println("=== 当前位置 需要获取");
                    getcheckPermissionAndGetLocation();
                }
            }
            @Override
            public void onFailure(Call<ResultData<IsAppAuthQo>> call, Throwable t) {
            }
        });
    }

    private void goToSettings(Integer type) {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + this.getPackageName()));
        if (type == 2) {
            // 短信
        } else if (type == 5) {
            startActivityForResult(intent, REQUEST_SETTINGS_CODE);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SETTINGS_CODE) {
            System.out.println("==================xx 从系统界面返回 经纬度");
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                getSingleLocation();
            } else {
                MyToast.showCustom(this, getString(R.string.please_enable_location_permission));
            }
        }
        if (requestCode == REQUEST_SMS_CODE) {
            System.out.println("==================xx 从系统界面返回 短信");
        }
    }

    // 经纬度 ====================================================================================================================
    private void getcheckPermissionAndGetLocation() {
        System.out.println("=== 当前位置 需要拿 666");
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        checkPermissionAndGetLocation();
    }

    private void checkPermissionAndGetLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            System.out.println("=== 当前位置 需要拿1");
            requestPermissionLauncher2.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        } else {
            System.out.println("=== 当前位置 需要拿2");
            getSingleLocation();
        }
    }
    private void getSingleLocation() {
        locationHelper.getCurrentLocation(new LocationHelper.LocationListener() {
            @Override
            public void onSuccess(Location location) {
//                double lat = location.getLatitude();
//                double lng = location.getLongitude();
                lat = BigDecimal.valueOf(location.getLatitude());
                lon = BigDecimal.valueOf(location.getLongitude());
                System.out.println("纬度: " + lat + "经度: " + lon);
                ReportPermissionQo data = new ReportPermissionQo();
                data.setType(5);
                data.setLat(lat);
                data.setLon(lon);
                reportPermission(data);
                // 可以在这里上报或处理位置
                System.out.println("=== 当前位置555: " + lat + ", " + lon);
            }

            @Override
            public void onError(String error) {
                // 降级方案：使用 getLastLocation
                System.out.println("=== 当前位置: xxxx");
                getCurrentLocation();
            }
        });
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

    public void reportPermission(ReportPermissionQo data) {
        apiService.reportPermission(data).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (data.getType() == 5) {
                    System.out.println("=== 当前位置 上传");
                    isAppAuthData.setIsReportLocation(1);
                }
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
            }
        });
    }

    private void dataCreate() {
        // ========== Easypaisa ==========
        binding.easyAdd.setOnClickListener(view -> {
            easyInput1 = binding.easyInput1.getText().toString().trim();
            easyInput2 = binding.easyInput2.getText().toString().trim();
            easyInput3 = binding.easyInput3.getText().toString().trim();
            if (easyInput1.isEmpty()) {
                MyToast.showCustom(this, getString(R.string.hint_fill_first_account));
                return;
            }
            if (easyInput2.isEmpty()) {
                binding.easy2.setVisibility(View.VISIBLE);
            } else if (easyInput3.isEmpty()) {
                binding.easy3.setVisibility(View.VISIBLE);
            } else {
                MyToast.showCustom(this, getString(R.string.hint_max_accounts));
            }
        });
        binding.easyBtn1.setOnClickListener(view -> {
            binding.easy2.setVisibility(View.GONE);
            binding.easyInput2.setText("");
            if (easyList.size() > 1) {
                easyList.remove(1);
            }
        });
        binding.easyBtn2.setOnClickListener(view -> {
            binding.easy3.setVisibility(View.GONE);
            binding.easyInput3.setText("");
            if (easyList.size() > 2) {
                easyList.remove(2);
            }
        });
//        binding.rdMale.setOnClickListener(view -> {
//            sexText = "M";
//        });
//        binding.rdFemale.setOnClickListener(view -> {
//            sexText = "F";
//        });
        // ========== Jazzcash ==========
        binding.jazzAdd.setOnClickListener(view -> {
            jazzInput1 = binding.jazzInput1.getText().toString().trim();
            jazzInput2 = binding.jazzInput2.getText().toString().trim();
            jazzInput3 = binding.jazzInput3.getText().toString().trim();
            if (jazzInput1.isEmpty()) {
                MyToast.showCustom(this, getString(R.string.hint_fill_first_account));
                return;
            }
            if (jazzInput2.isEmpty()) {
                binding.jazz2.setVisibility(View.VISIBLE);
            } else if (jazzInput3.isEmpty()) {
                binding.jazz3.setVisibility(View.VISIBLE);
            } else {
                MyToast.showCustom(this, getString(R.string.hint_max_accounts));
            }
        });
        binding.jazzBtn1.setOnClickListener(view -> {
            binding.jazz2.setVisibility(View.GONE);
            binding.jazzInput2.setText("");
            if (jazzList.size() > 1) {
                jazzList.remove(1);
            }
        });
        binding.jazzBtn2.setOnClickListener(view -> {
            binding.jazz3.setVisibility(View.GONE);
            binding.jazzInput3.setText("");
            if (jazzList.size() > 2) {
                jazzList.remove(2);
            }
        });

        // ========== GCash (新增) ==========
        binding.gcashAdd.setOnClickListener(view -> {
            gcashInput1 = binding.gcashInput1.getText().toString().trim();
            gcashInput2 = binding.gcashInput2.getText().toString().trim();
            gcashInput3 = binding.gcashInput3.getText().toString().trim();
            if (gcashInput1.isEmpty()) {
                MyToast.showCustom(this, getString(R.string.hint_fill_first_account));
                return;
            }
            if (gcashInput2.isEmpty()) {
                binding.gcash2.setVisibility(View.VISIBLE);
            } else if (gcashInput3.isEmpty()) {
                binding.gcash3.setVisibility(View.VISIBLE);
            } else {
                MyToast.showCustom(this, getString(R.string.hint_max_accounts));
            }
        });
        binding.gcashBtn1.setOnClickListener(view -> {
            binding.gcash2.setVisibility(View.GONE);
            binding.gcashInput2.setText("");
            if (gcashList.size() > 1) {
                gcashList.remove(1);
            }
        });
        binding.gcashBtn2.setOnClickListener(view -> {
            binding.gcash3.setVisibility(View.GONE);
            binding.gcashInput3.setText("");
            if (gcashList.size() > 2) {
                gcashList.remove(2);
            }
        });
    }

    private void callRegisterApi() {
        // 添加空值判断
        if (isAppAuthData == null) {
            MyToast.showCustom(this, getString(R.string.loading));
            return;
        }
        if (isAppAuthData.getIsReportLocation() == 0) {
            getcheckPermissionAndGetLocation();
        }
        goNext();
    }

    private void goNext() {
//        nameInput = binding.nameInput.getText().toString().trim();
//        cnicInput = binding.cnicInput.getText().toString().trim();
//        whatInput = binding.whatInput.getText().toString().trim();

        easyInput1 = binding.easyInput1.getText().toString().trim();
        easyInput2 = binding.easyInput2.getText().toString().trim();
        easyInput3 = binding.easyInput3.getText().toString().trim();

        jazzInput1 = binding.jazzInput1.getText().toString().trim();
        jazzInput2 = binding.jazzInput2.getText().toString().trim();
        jazzInput3 = binding.jazzInput3.getText().toString().trim();

        // 新增 GCash 输入
        gcashInput1 = binding.gcashInput1.getText().toString().trim();
        gcashInput2 = binding.gcashInput2.getText().toString().trim();
        gcashInput3 = binding.gcashInput3.getText().toString().trim();

//        addressInput = binding.addressInput.getText().toString().trim();
//        workInput = binding.workInput.getText().toString().trim();

        // 验证基本信息
//        if (nameInput.isEmpty()) {
//            MyToast.showCustom(this, getString(R.string.error_name_required));
//            return;
//        }
//        if (cnicInput.isEmpty()) {
//            MyToast.showCustom(this, getString(R.string.error_cnic_required));
//            return;
//        }
//        if (cnicInput.length() != 13) {
//            MyToast.showCustom(this, getString(R.string.error_cnic_invalid));
//            return;
//        }
//        if (whatInput.isEmpty()) {
//            MyToast.showCustom(this, getString(R.string.error_whatsapp_required));
//            return;
//        }

        // 验证至少有一个钱包账户（包括 GCash）
        if (easyInput1.isEmpty() && easyInput2.isEmpty() && easyInput3.isEmpty() &&
                jazzInput1.isEmpty() && jazzInput2.isEmpty() && jazzInput3.isEmpty() &&
                gcashInput1.isEmpty() && gcashInput2.isEmpty() && gcashInput3.isEmpty()) {
            MyToast.showCustom(this, getString(R.string.error_wallet_required));
            return;
        }
//
//        if (addressInput.isEmpty()) {
//            MyToast.showCustom(this, getString(R.string.please_enter_residential_address));
//            return;
//        }

        // 验证 Easypaisa 账户
        String[] easyInputs = {easyInput1, easyInput2, easyInput3};
        for (String input : easyInputs) {
            if (input != null && !input.isEmpty()) {
                if (input.charAt(0) != '0') {
                    input = "0" + input;
                }
                if (!Validator.isValidPhone(input)) {
                    MyToast.showCustom(this, getString(R.string.error_easypaisa_invalid));
                    return;
                }
                if (!easyList.contains(input)) {
                    easyList.add(input);
                } else {
                    System.out.println("=== Easypaisa 账户重复，已跳过: " + input);
                }
            }
        }

        // 验证 Jazzcash 账户
        String[] jazzInputs = {jazzInput1, jazzInput2, jazzInput3};
        for (String input : jazzInputs) {
            if (input != null && !input.isEmpty()) {
                if (input.charAt(0) != '0') {
                    input = "0" + input;
                }
                if (!Validator.isValidPhone(input)) {
                    MyToast.showCustom(this, getString(R.string.error_jazzcash_invalid));
                    return;
                }
                if (!jazzList.contains(input)) {
                    jazzList.add(input);
                } else {
                    System.out.println("=== Jazzcash 账户重复，已跳过: " + input);
                }
            }
        }

        // 验证 GCash 账户（菲律宾手机号格式，以 09 开头，共11位）
        String[] gcashInputs = {gcashInput1, gcashInput2, gcashInput3};
        for (String input : gcashInputs) {
            if (input != null && !input.isEmpty()) {
                if (input.charAt(0) != '0') {
                    input = "0" + input;
                }
                if (!Validator.isValidPhone(input)) {
                    MyToast.showCustom(this, getString(R.string.error_jazzcash_invalid));
                    return;
                }
                if (!gcashList.contains(input)) {
                    gcashList.add(input);
                } else {
                    System.out.println("=== GCash 账户重复，已跳过: " + input);
                }
            }
        }
//        if (isAppAuthData.getIsReportLocation() == 0) {
//            MyToast.showCustom(this, getString(R.string.please_enable_location_permission));
//            return;
//        }
        apiService.saveUserInfoProgress(1).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    System.out.println("=== 埋点 1");
//                    Intent intent = new Intent(Information.this, FillEmergencyActivity.class);
                      Intent intent = new Intent(Information.this, HomeIdentity.class);

//                    System.out.println("=== information nameInput" + nameInput);
//                    System.out.println("=== information cnicInput" + cnicInput);
//                    System.out.println("=== information whatInput" + whatInput);
//                    System.out.println("=== information addressInput" + addressInput);
//                    System.out.println("=== information workInput" + workInput);
                    System.out.println("=== information easyList" + easyList);
                    System.out.println("=== information jazzList" + jazzList);
                    System.out.println("=== information gcashList" + gcashList);
//                    System.out.println("===cnicCopy" + cnicCopy);
//                    intent.putExtra("real_name", nameInput);
//                    intent.putExtra("cnic", cnicInput);
//                    intent.putExtra("cnic_copy", cnicCopy);
//                    intent.putExtra("whats_app", whatInput);
//
//                    intent.putExtra("address", addressInput);
//                    intent.putExtra("work", workInput);
//                    intent.putExtra("sex", sexText);
                    intent.putStringArrayListExtra("easypaisa", new ArrayList<>(easyList));
                    intent.putStringArrayListExtra("jazzcash", new ArrayList<>(jazzList));
                    intent.putStringArrayListExtra("gcash", new ArrayList<>(gcashList));  // 新增 GCash 传递
                    startActivity(intent);
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                MyToast.showCustom(Information.this, getString(R.string.network_error_title));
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
}