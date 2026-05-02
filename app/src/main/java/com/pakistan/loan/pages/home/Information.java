package com.pakistan.loan.pages.home;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityHomeInformationBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.SaveIDCardInfoQo;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;
import com.pakistan.loan.utils.Validator;


import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Information extends AppCompatActivity {

    private ActivityHomeInformationBinding binding;
    private String frontUrl;
    private String backUrl;
    private String handheldUrl;
    private String contactName;
    private String contactPhone;
    private String contactName2;
    private String contactPhone2;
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
        Intent intent = getIntent();

        // 接收基本类型
        frontUrl = intent.getStringExtra("front_image_url");
        backUrl = intent.getStringExtra("back_image_url");
        handheldUrl = intent.getStringExtra("handheld_image_url");

        contactName = intent.getStringExtra("contact_name");
        contactPhone = intent.getStringExtra("contact_phone");
        contactName2 = intent.getStringExtra("contact_name2");
        contactPhone2 = intent.getStringExtra("contact_phone2");

        binding.GoLoan.setOnClickListener(v -> {
            if (ClickUtils.isFastClick(1000)) {
                return;
            }
            callRegisterApi();
        });
        dataCreate();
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
        nameInput = binding.nameInput.getText().toString().trim();
        cnicInput = binding.cnicInput.getText().toString().trim();
        whatInput = binding.whatInput.getText().toString().trim();
        easyInput1 = binding.easyInput1.getText().toString().trim();
        easyInput2 = binding.easyInput2.getText().toString().trim();
        easyInput3 = binding.easyInput3.getText().toString().trim();
        jazzInput1 = binding.jazzInput1.getText().toString().trim();
        jazzInput2 = binding.jazzInput2.getText().toString().trim();
        jazzInput3 = binding.jazzInput3.getText().toString().trim();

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
        System.out.println("xxxx==xxxx4" + cardType);
        System.out.println("xxxx==xxxx4" + idNumber);
        System.out.println("xxxx==xxxx4" + name);
        System.out.println("xxxx==xxxx4" + nameUr);
        System.out.println("xxxx==xxxx4" + birthday);
        System.out.println("xxxx==xxxx4" + score);
        System.out.println("xxxx==xxxx4" + frontUrl);
        System.out.println("xxxx==xxxx4" + backUrl);
        System.out.println("xxxx==xxxx4" + handheldUrl);
        SaveIDCardInfoQo CardInfo = SaveIDCardInfoQo.builder()
                .realName(nameInput)
                .ocrCardType(cardType)
                .ocrCnic(idNumber)
                .ocrName(name)
                .ocrNameUrdu(nameUr)
                .ocrFatherName(fatherName)
                .ocrBirthday(birthday)
                .ocrGerder(gender)
                .ocrActivationDate(issueDate)
                .ocrExpiryDate(expiryDate)
                .ocrCountry(countryOfStay)
                .idCardFront(frontUrl)
                .idCardReverse(backUrl)
                .idCardHandheld(handheldUrl)
                .ocrScore(score)
                .cnic(cnicInput)
                .whatsApp(whatInput)
                .easypaisa(easyList)
                .jazzcash(jazzList)
                .contactName(contactName)
                .contactPhone(contactPhone)
                .contactName2(contactName2)
                .contactPhone2(contactPhone2)
                .build();
        apiService.saveIDCardInfo(CardInfo).enqueue(new Callback<ResultData<Object>>() {
            @Override
            public void onResponse(Call<ResultData<Object>> call, Response<ResultData<Object>> response) {
                if (Common.isValidReq(response) && response.body() != null) {
                    Intent intents = new Intent(Information.this, NumberLoans.class);
                    MyToast.showCustom(Information.this, getString(R.string.msg_submit_success));
                    // 修改字段值
                    myInfo.setRealName(nameInput);
                    myInfo.setIdCardFront(frontUrl);
                    myInfo.setIdCardReverse(backUrl);
                    myInfo.setIdCardHandheld(handheldUrl);
                    myInfo.setWhatsApp(whatInput);
                    myInfo.setCnic(cnicInput);
                    myInfo.setEasypaisa(easyList);
                    myInfo.setJazzcash(jazzList);
                    myInfo.setContactName(contactName);
                    myInfo.setContactPhone(contactPhone);
                    myInfo.setContactName2(contactName2);
                    myInfo.setContactPhone2(contactPhone2);
                    // 修改完成后，重新保存回 SharedPreferences
                    PrefsUtil.saveUserInfo(Information.this, myInfo);
                    startActivity(intents);
                    System.out.println("intentsintentsintentsintents" + intents);
                } else {
                    String errorMsg = response.body() != null ? response.body().getMsg() : getString(R.string.msg_submit_failed);
                    MyToast.showCustom(Information.this, errorMsg);
                }
            }
            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                MyToast.showCustom(Information.this, getString(R.string.error_network_timeout));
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