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
import android.provider.OpenableColumns;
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

import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.databinding.ActivityMyInfoBinding;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.HomeUploadData;
import com.pakistan.loan.model.PUserWallet;
import com.pakistan.loan.model.UpdateAvatarQo;
import com.pakistan.loan.model.payChannelData;
import com.pakistan.loan.model.SaveIDCardInfoQo;
import com.pakistan.loan.pages.componments.DialogOrbitLoading;
import com.pakistan.loan.utils.Base64RequestHandler;
import com.pakistan.loan.utils.ClickUtils;
import com.pakistan.loan.utils.Common;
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

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyInfo extends AppCompatActivity {
    private ActivityMyInfoBinding binding;
    private GetUserInfoData myInfo = null;
    private GetUserInfoData originalInfo;
    private DialogOrbitLoading loadingDialog;
    private Picasso picasso;
    String whatInput;
    private List<PUserWallet> easyList = new ArrayList<>();
    private List<PUserWallet> jazzList = new ArrayList<>();
    private List<PUserWallet> gcashList = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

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
        initComponents();
        getInfo();
        binding.btnSave.setOnClickListener(v -> {
            if (ClickUtils.isFastClick(1000)) {
                return;
            }
            updateInfo();
        });
    }

    /**
     * 初始化组件
     */
    private void initComponents() {
        picasso = new Picasso.Builder(this)
                .addRequestHandler(new Base64RequestHandler())
                .build();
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
    private void getInfo() {
        myInfo = PrefsUtil.getUserInfo(MyInfo.this);
        apiService.getInfo().enqueue(new Callback<ResultData<GetUserInfoData>>() {
            @Override
            public void onResponse(Call<ResultData<GetUserInfoData>> call, Response<ResultData<GetUserInfoData>> response) {
                if (Common.isValidReq(response)) {
                    myInfo = response.body().getData();
                    // 保存原始数据用于比较
                    originalInfo = myInfo;
                    if (myInfo != null) {
                        // 设置姓名
                        if (myInfo.getRealName() != null && !myInfo.getRealName().trim().isEmpty()) {
                            binding.memberName.setText(myInfo.getRealName().trim());
                        }

                        // 设置邮箱
                        if (myInfo.getEmail() != null) {
                            binding.memberEmail.setText(myInfo.getEmail());
                        }

                        // 设置手机号
                        if (myInfo.getPhone() != null) {
                            binding.memberPhone.setText(myInfo.getPhone());
                            binding.memberPhone.setVisibility(View.VISIBLE);
                            binding.textPhone.setVisibility(View.VISIBLE);
                        }
                        // whatsapp
                        if (myInfo.getWhatsApp() != null) {
                            binding.whatInput.setText(myInfo.getWhatsApp());
                        }
                        // Jazzcash
                        if (myInfo.getJazzcashArr() != null && !myInfo.getJazzcashArr().isEmpty()) {
                            jazzList = myInfo.getJazzcashArr();
                            binding.pakistanCash.setVisibility(View.VISIBLE);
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
                        // Easypaisa
                        if (myInfo.getEasypaisaArr() != null && !myInfo.getEasypaisaArr().isEmpty()) {
                            easyList = myInfo.getEasypaisaArr();
                            binding.pakistanCash.setVisibility(View.VISIBLE);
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
                        // GCash
                        if (myInfo.getGcashArr() != null && !myInfo.getGcashArr().isEmpty()) {
                            gcashList = myInfo.getGcashArr();
                            binding.philippinesCash.setVisibility(View.VISIBLE);
                            for (int i = 0; i < gcashList.size(); i++) {
                                if (i == 0) {
                                    binding.gcashInput1.setText(gcashList.get(0).getAccount());
                                }
                                if (i == 1) {
                                    binding.gcashInput2.setText(gcashList.get(1).getAccount());
                                    binding.gcash2.setVisibility(View.VISIBLE);
                                }
                                if (i == 2) {
                                    binding.gcashInput3.setText(gcashList.get(2).getAccount());
                                    binding.gcash3.setVisibility(View.VISIBLE);
                                }
                            }
                        } else {
                            gcashList.add(new PUserWallet());
                        }
                        // 设置身份证号
                        if (myInfo.getCnic() != null && !myInfo.getCnic().trim().isEmpty()) {
                            binding.memberCnic.setText(myInfo.getCnic());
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
                    MyToast.showCustom(MyInfo.this, response.body() != null ? response.body().getMsg() : getString(R.string.get_info_failed));
                }
            }

            @Override
            public void onFailure(Call<ResultData<GetUserInfoData>> call, Throwable t) {
                MyToast.showCustom(MyInfo.this, getString(R.string.network_connection_failed));
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }
    private void updateInfo() {
        whatInput = binding.whatInput.getText().toString().trim();
        String memberName = binding.memberName.getText().toString().trim();
        String memberCnic = binding.memberCnic.getText().toString().trim();
        if (memberName.isEmpty()) {
            MyToast.showCustom(this, getString(R.string.error_name_required));
            return;
        }
        if (memberCnic.isEmpty()) {
            MyToast.showCustom(this, getString(R.string.error_cnic_required));
            return;
        }
        if (memberCnic.length() != 13) {
            MyToast.showCustom(this, getString(R.string.error_cnic_invalid));
            return;
        }

        loadingDialog.show();
        SaveIDCardInfoQo data = SaveIDCardInfoQo.builder()
                .realName(memberName)
                .cnic(memberCnic)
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
                        myInfo.setCnic(memberCnic);
                        myInfo.setWhatsApp(whatInput);
                        myInfo.setEasypaisaArr(easyList);
                        myInfo.setJazzcashArr(jazzList);
                        // 修改完成后，重新保存回 SharedPreferences
                        PrefsUtil.saveUserInfo(MyInfo.this, myInfo);
                    }
                } else {
                    MyToast.showCustom(MyInfo.this, getString(R.string.update_failed));
                }
            }

            @Override
            public void onFailure(Call<ResultData<Object>> call, Throwable t) {
                loadingDialog.dismiss();
                runOnUiThread(() -> {
                    MyToast.showCustom(MyInfo.this, getString(R.string.network_request_failed));
                });
            }
        });
    }
}