package com.pakistan.loan.pages.home;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.support.annotation.Nullable;
import android.text.TextUtils;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityFillEmergencyBinding;
import com.pakistan.loan.databinding.ActivityNumberLoansBinding;
import com.pakistan.loan.model.AddressBook;
import com.pakistan.loan.model.IsAppAuthQo;
import com.pakistan.loan.model.ReportPermissionQo;
import com.pakistan.loan.utils.CallLogHelper;
import com.pakistan.loan.utils.CallLogInfo;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.Validator;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FillEmergencyActivity extends AppCompatActivity {

    private static final int REQUEST_SELECT_CONTACT = 1001;
    private ActivityFillEmergencyBinding binding;
    private Integer personId = 0;
    private IsAppAuthQo isAppAuthData;
    private static final int REQUEST_CALL_CODE = 202; // 通话记录
    private static final int READ_CONTACTS_PERMISSION_CODE = 220;
    private final ActivityResultLauncher<String> requestPermissionLauncher1 =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    System.out.println("==================xx 同意了 通话记录");
                    readCallLogs();
                } else {
                    System.out.println("==================xx 不同意了 通话记录");
                    MyToast.showCustom(this, getString(R.string.call_permission_risk));
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            goToSettings(3);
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
                    MyToast.showCustom(this, getString(R.string.contacts_permission_risk));
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            goToSettings(7);
                        }
                    }, 1000);
                }
            });
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityFillEmergencyBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());

        binding.contact1But.setOnClickListener(view -> {
            personId = 0;
            selectEmergencyContact();
        });
        binding.contact1Name.setOnClickListener(view -> {
            personId = 0;
            selectEmergencyContact();
        });
        binding.contact1Phone.setOnClickListener(view -> {
            personId = 0;
            selectEmergencyContact();
        });
        // ============
        binding.contact2But.setOnClickListener(view -> {
            personId = 1;
            selectEmergencyContact();
        });
        binding.contact2Name.setOnClickListener(view -> {
            personId = 1;
            selectEmergencyContact();
        });
        binding.contact2Phone.setOnClickListener(view -> {
            personId = 1;
            selectEmergencyContact();
        });
        binding.toolbar.setOnClickListener(view -> {
            finish();
        });
        binding.GoLoan.setOnClickListener(view -> {
            goNext();
        });

        isAppAuth();
    }
    private void isAppAuth() {
        apiService.isAppAuth().enqueue(new Callback<ResultData<IsAppAuthQo>>() {
            @Override
            public void onResponse(Call<ResultData<IsAppAuthQo>> call, Response<ResultData<IsAppAuthQo>> response) {
                isAppAuthData = response.body().getData();
                System.out.println("scsccss" +  isAppAuthData);
                if (isAppAuthData.getIsReportCall() == 0) {
                    // 通话记录
                    requestContactsPermission();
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
        if (type == 3) {
            startActivityForResult(intent, REQUEST_CALL_CODE); // 通话记录
        } else if (type == 7) {
            startActivityForResult(intent, READ_CONTACTS_PERMISSION_CODE); // 通讯录
        }
    }

    // 通过记录 =================================================================================================================
    private void checkPermissionAndReadCallLogs() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED) {
            System.out.println("=========11111");
            readCallLogs();
        } else {
            System.out.println("=========111112");
            requestPermissionLauncher1.launch(Manifest.permission.READ_CALL_LOG);
        }
    }

    private void readCallLogs() {
        List<CallLogInfo> callLogs = CallLogHelper.getAllCallLogs(this);
        ReportPermissionQo data = new ReportPermissionQo();
        data.setType(3);
        System.out.println("====" + new Gson().toJson(callLogs));
        data.setCallLogList(callLogs);
        reportPermission(data);
    }
    //通讯录 ==========================================================================================================
    private void requestContactsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            requestContactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS);
        } else {
            getAllContacts();
        }
    }

    private void getAllContacts() {
        new Thread(() -> {
            List<AddressBook> contacts = new ArrayList<>();
            ContentResolver cr = this.getContentResolver();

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
    }
    // 上传接口 ======================================================================
    public void reportPermission(ReportPermissionQo data) {
        apiService.reportPermission(data).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (data.getType() == 3) {
                    // 通话记录
                    System.out.println("==================xx 通话记录 6666666666666666666666");
                    isAppAuthData.setIsReportCall(1);
                    goNext();
                } else if (data.getType() == 7) {
                    System.out.println("==================xx 通讯录 6666666666666666666666");
                    isAppAuthData.setIsReportAddressBook(1);
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
            }
        });
    }
    // 打开系统通讯录选择紧急联系人 ===========================================================================================
    private void selectEmergencyContact() {
        try {
            // 直接选择电话号码，而不是先选联系人再选号码
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType(ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);
            startActivityForResult(intent, REQUEST_SELECT_CONTACT);
        } catch (Exception e) {
            e.printStackTrace();
            MyToast.showCustom(this, getString(R.string.cannot_open_contacts));
        }
    }
    private void getPhoneNumber(Uri phoneUri) {
        System.out.println("==phoneUri" + new Gson().toJson(phoneUri));
        String name = "";
        String phoneNumber = "";

        ContentResolver cr = this.getContentResolver();
        Cursor cursor = null;

        try {
            // 直接查询电话号码
            cursor = cr.query(phoneUri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                // 获取电话号码
                int phoneIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                System.out.println("==phoneIndex" +  cursor.getString(phoneIndex));
                if (phoneIndex != -1) {
                    phoneNumber = cursor.getString(phoneIndex);
                }

                // 获取联系人姓名
                int nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
                if (nameIndex != -1) {
                    name = cursor.getString(nameIndex);
                }
                System.out.println("==phoneNumber" + phoneNumber);
                phoneNumber = removeCountryCode(phoneNumber);

                if (phoneNumber.charAt(0) != '0') {
                    phoneNumber = "0" + phoneNumber;
                }

                if (!Validator.isValidPhone(phoneNumber)) {
                    MyToast.showCustom(this, getString(R.string.phone_number_format_error));
                    return;
                }
                System.out.println("===x 姓名: " + name + ", 手机号: " + phoneNumber);
                if (personId == 0) {
                    binding.contact1Name.setText(name);
                    binding.contact1Phone.setText(phoneNumber);
                } else {
                    binding.contact2Name.setText(name);
                    binding.contact2Phone.setText(phoneNumber);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        if (!TextUtils.isEmpty(name) && !TextUtils.isEmpty(phoneNumber)) {
        } else {
            MyToast.showCustom(this, getString(R.string.please_select_contact_with_phone));
        }
    }
    public String removeCountryCode(String phoneNumber) {
        if (TextUtils.isEmpty(phoneNumber)) {
            return phoneNumber;
        }

        String trimmed = phoneNumber.trim();

        // 如果以 +92 开头，去掉前3个字符
        if (trimmed.startsWith("+92")) {
            return trimmed.substring(3);
        }

        // 如果以 92 开头，去掉前2个字符
        if (trimmed.startsWith("92")) {
            return trimmed.substring(2);
        }

        // 如果没有前缀，直接返回原号码
        return trimmed;
    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CALL_CODE) {
            System.out.println("==================xx 从系统界面返回 通话记录");
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED) {
                readCallLogs();
            } else {
                MyToast.showCustom(this, getString(R.string.please_enable_call_log_permission));
            }
        }
        if (requestCode == READ_CONTACTS_PERMISSION_CODE) {
            System.out.println("==================xx 从系统界面返回 通讯录");
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                getAllContacts();
            } else {
                MyToast.showCustom(this, getString(R.string.please_enable_contacts_permission));
            }
        }
        if (requestCode == REQUEST_SELECT_CONTACT && resultCode == RESULT_OK) {
            if (data != null && data.getData() != null) {
                Uri contactUri = data.getData();
                getPhoneNumber(contactUri);
            } else {
                MyToast.showCustom(this, getString(R.string.no_contact_selected));
            }
        }
    }
    private void goNext() {
        if (isAppAuthData.getIsReportAddressBook() == 0) {
            requestContactsPermission();
            return;
        }
        if (isAppAuthData.getIsReportCall() == 0) {
            checkPermissionAndReadCallLogs();
            return;
        }
        String contactName1 = binding.contact1Name.getText().toString().trim();
        String contactPhone1 = binding.contact1Phone.getText().toString().trim();
        String contactName2 = binding.contact2Name.getText().toString().trim();
        String contactPhone2 = binding.contact2Phone.getText().toString().trim();

        if (!contactPhone1.equals("") && !contactPhone2.equals("") && contactPhone1.equals(contactPhone2)) {
            MyToast.showCustom(this, getString(R.string.no_contact_selected));
            return;
        }
        // 判断四个字段不能为空
        if (TextUtils.isEmpty(contactName1)) {
            MyToast.showCustom(this, getString(R.string.both_emergency_contacts_required));
            return;
        }

        if (TextUtils.isEmpty(contactPhone1)) {
            MyToast.showCustom(this, getString(R.string.both_emergency_contacts_required));
            return;
        }

        if (TextUtils.isEmpty(contactName2)) {
            MyToast.showCustom(this, getString(R.string.both_emergency_contacts_required));
            return;
        }

        if (TextUtils.isEmpty(contactPhone2)) {
            MyToast.showCustom(this, getString(R.string.both_emergency_contacts_required));
            return;
        }

        Intent intents = new Intent(FillEmergencyActivity.this, HomeIdentity.class);

//        String frontUrl = getIntent().getStringExtra("front_image_url");
//        String backUrl = getIntent().getStringExtra("back_image_url");
//        String handheldUrl = getIntent().getStringExtra("handheld_image_url");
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

        String nameInput = getIntent().getStringExtra("real_name");
        String cnicInput = getIntent().getStringExtra("cnic");
        String whatInput = getIntent().getStringExtra("whats_app");
        String addressInput = getIntent().getStringExtra("address");
        String workInput = getIntent().getStringExtra("work");
        String sexText = getIntent().getStringExtra("sex");
        Integer cnicCopy = getIntent().getIntExtra("cnic_copy",0);
        System.out.println("===cnicCopy" + cnicCopy);
        ArrayList<String> easyList = getIntent().getStringArrayListExtra("easypaisa");
        ArrayList<String> jazzList = getIntent().getStringArrayListExtra("jazzcash");

        intents.putExtra("contact_name",  contactName1); // '紧急联系人1'
        intents.putExtra("contact_phone", contactPhone1); // '紧急联系人手机号1'
        intents.putExtra("contact_name2", contactName2); // '紧急联系人2'
        intents.putExtra("contact_phone2", contactPhone2); // '紧急联系人手机号2'
        intents.putExtra("real_name", nameInput); // '紧急联系人手机号2'
        intents.putExtra("cnic", cnicInput); // '紧急联系人手机号2'
        intents.putExtra("cnic_copy", cnicCopy); // cnic是否是粘贴的
        intents.putExtra("whats_app", whatInput); // '紧急联系人手机号2'
        intents.putExtra("address", addressInput); // '紧急联系人手机号2'
        intents.putExtra("work", workInput); // '紧急联系人手机号2'
        intents.putExtra("sex", sexText);
        intents.putStringArrayListExtra("easypaisa", easyList); // '紧急联系人手机号2'
        intents.putStringArrayListExtra("jazzcash", jazzList); // '紧急联系人手机号2'

        startActivity(intents);
    }
}