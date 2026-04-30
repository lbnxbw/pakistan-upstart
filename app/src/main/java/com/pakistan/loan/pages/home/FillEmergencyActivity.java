package com.pakistan.loan.pages.home;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.support.annotation.Nullable;
import android.text.TextUtils;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pakistan.loan.R;
import com.pakistan.loan.databinding.ActivityFillEmergencyBinding;
import com.pakistan.loan.databinding.ActivityNumberLoansBinding;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.Validator;

public class FillEmergencyActivity extends AppCompatActivity {

    private static final int REQUEST_SELECT_CONTACT = 1001;
    private ActivityFillEmergencyBinding binding;
    private Integer personId = 0;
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
                if (phoneIndex != -1) {
                    phoneNumber = cursor.getString(phoneIndex);
                }

                // 获取联系人姓名
                int nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
                if (nameIndex != -1) {
                    name = cursor.getString(nameIndex);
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
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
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
        Intent intent = getIntent();
        String frontUrl = intent.getStringExtra("front_image_url");
        String backUrl = intent.getStringExtra("back_image_url");
        String handheldUrl = intent.getStringExtra("handheld_image_url");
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

        Intent intents = new Intent(FillEmergencyActivity.this, Information.class);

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
        float score = getIntent().getFloatExtra("live_score", 0.0f);
        System.out.println("xxxx==xxxx3" + cardType);
        System.out.println("xxxx==xxxx3" + idNumber);
        System.out.println("xxxx==xxxx3" + name);
        System.out.println("xxxx==xxxx3" + nameUr);
        System.out.println("xxxx==xxxx3" + birthday);
        System.out.println("xxxx==xxxx3" + frontUrl);
        System.out.println("xxxx==xxxx3" + backUrl);
        System.out.println("xxxx==xxxx3" + handheldUrl);
        System.out.println("xxxx==xxxx3" + score);

        intents.putExtra("front_image_url", frontUrl);
        intents.putExtra("back_image_url", backUrl);
        intents.putExtra("handheld_image_url", handheldUrl);

        intents.putExtra("live_score", score);
        intents.putExtra("contact_name",  contactName1); // '紧急联系人1'
        intents.putExtra("contact_phone", contactPhone1); // '紧急联系人手机号1'
        intents.putExtra("contact_name2", contactName2); // '紧急联系人2'
        intents.putExtra("contact_phone2", contactPhone2); // '紧急联系人手机号2'

        intents.putExtra("ocr_type", cardType);
        intents.putExtra("ocr_id_number", idNumber);
        intents.putExtra("ocr_name", name);
        intents.putExtra("ocr_name_ur", nameUr);
        intents.putExtra("ocr_father_name", fatherName);
        intents.putExtra("ocr_birthday", birthday);
        intents.putExtra("ocr_gender", gender);
        intents.putExtra("ocr_issue_date", issueDate);
        intents.putExtra("ocr_expiry_date", expiryDate);
        intents.putExtra("ocr_country_of_stay", countryOfStay);

        startActivity(intents);
    }
}