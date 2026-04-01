package com.pakistan.loan.pages.tabbar;

import static androidx.core.content.ContentProviderCompat.requireContext;

import static com.pakistan.loan.api.RetrofitClient.apiService;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.pakistan.loan.R;
import com.pakistan.loan.api.ResultData;
import com.pakistan.loan.config.AppConfig;
import com.pakistan.loan.model.VersionData;
import com.pakistan.loan.pages.home.HomeFragment;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.pages.my.MyFragment;
import com.pakistan.loan.pages.order.OrderFragment;
import com.pakistan.loan.utils.Common;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TabBar extends AppCompatActivity {

    private long lastBackTime = 0;
    private LinearLayout tabHome, tabOrder, tabMy;
    private ImageView iconHome, iconOrder, iconMy;
    private TextView textHome, textOrder, textMy;
    private Fragment activeFragment;
    private Fragment homeFragment, orderFragment, myFragment;

    @Override
    protected void onRestart() {
        super.onRestart();
        checkUpdates();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tab_bar);

        initViews();
        initFragments();
        initTabClick();
        selectTab(R.id.tab_home);
    }

    private void initViews() {
        tabHome = findViewById(R.id.tab_home);
        tabOrder = findViewById(R.id.tab_order);
        tabMy = findViewById(R.id.tab_my);

        iconHome = findViewById(R.id.icon_home);
        iconOrder = findViewById(R.id.icon_order);
        iconMy = findViewById(R.id.icon_my);

        textHome = findViewById(R.id.text_home);
        textOrder = findViewById(R.id.text_order);
        textMy = findViewById(R.id.text_my);
    }

    public void initFragments() {
        homeFragment = new HomeFragment();
        orderFragment = new OrderFragment();
        myFragment = new MyFragment();

        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.add(R.id.container, homeFragment);
        ft.add(R.id.container, orderFragment).hide(orderFragment);
        ft.add(R.id.container, myFragment).hide(myFragment);
        ft.commit();

        activeFragment = homeFragment;
    }

    private void initTabClick() {
        tabHome.setOnClickListener(v -> selectTab(R.id.tab_home));
        tabOrder.setOnClickListener(v -> selectTab(R.id.tab_order));
        tabMy.setOnClickListener(v -> selectTab(R.id.tab_my));
    }

    @SuppressLint("ResourceAsColor")
    public void selectTab(int tabId) {
        Fragment target = null;

        if (tabId == R.id.tab_home) {
            target = homeFragment;
        } else if (tabId == R.id.tab_order) {
            target = orderFragment;
        } else if (tabId == R.id.tab_my) {
            target = myFragment;
        }


        if (target != null && target != activeFragment) {
            getSupportFragmentManager().beginTransaction()
                    .hide(activeFragment)
                    .show(target)
                    .commitAllowingStateLoss();
            activeFragment = target;
        }

        resetAllTabs();

        checkUpdates();

        float x = 2.5f;
        float y = 2.5f;
        float top = -40f;

        if (tabId == R.id.tab_home) {
            iconHome.setImageResource(R.drawable.ic_sy1);
            textHome.setTextColor(Color.parseColor("#FF016839"));
            textHome.setTypeface(Typeface.DEFAULT_BOLD);
            iconHome.animate().scaleX(x).scaleY(y).translationY(top).setDuration(150).start();
            ((HomeFragment) homeFragment).getUserMoney();
            if(PrefsUtil.getToken(this) != null &&  !PrefsUtil.getToken(this).isEmpty()){
                ((HomeFragment) homeFragment).getUserInfo();
                ((HomeFragment) homeFragment).getRePayMoney();
            }
        } else if (tabId == R.id.tab_order) {
            iconOrder.setImageResource(R.drawable.ic_dd1);
            textOrder.setTextColor(Color.parseColor("#FF016839"));
            textOrder.setTypeface(Typeface.DEFAULT_BOLD);
            iconOrder.animate().scaleX(x).scaleY(y).translationY(top).setDuration(150).start();
            ((OrderFragment) orderFragment).getOrderList();
        } else if (tabId == R.id.tab_my) {
            iconMy.setImageResource(R.drawable.ic_wd1);
            textMy.setTextColor(Color.parseColor("#FF016839"));
            textMy.setTypeface(Typeface.DEFAULT_BOLD);
            iconMy.animate().scaleX(x).scaleY(y).translationY(top).setDuration(150).start();
            if(PrefsUtil.getToken(this) != null &&  !PrefsUtil.getToken(this).isEmpty()){
                ((MyFragment) myFragment).onload();
            }
        }
    }

    public void checkUpdates() {
        int code = Common.getVersionCode(this);
        apiService.checkUpdates(code, AppConfig.APP_ID)
                .enqueue(new Callback<ResultData<VersionData>>() {
                    @Override
                    public void onResponse(Call<ResultData<VersionData>> call,
                                           Response<ResultData<VersionData>> response) {
                        if (Common.isValidReq(response)) {
                            VersionData versionData = response.body().getData();
                            if (versionData == null || !versionData.getNeedUpdate()) {
                                return;
                            }

                            boolean forceUpdate = versionData.getForceUpdate();
                            String url = versionData.getDownloadUrl();
                            String note = versionData.getReleaseNote();

                            // 创建自定义 Dialog
                            Dialog dialog = new Dialog(TabBar.this);
                            dialog.setContentView(R.layout.activity_updated_version);

                            // 获取控件
                            TextView textView = dialog.findViewById(R.id.text);
                            Button btnUpdate = dialog.findViewById(R.id.go_return);

                            // 设置更新内容
                            if (note == null || note.isEmpty()) {
                                note = getString(R.string.update_default_message);
                            }
                            note = note.replace("\\n", "\n");
                            textView.setText(note);

                            // 设置 Dialog 标题（可选，如果布局中有标题控件）
                            TextView titleView = dialog.findViewById(R.id.title);
                            if (titleView != null) {
                                titleView.setText(versionData.getLatestVersionName());
                            }

                            // 设置窗口属性
                            if (dialog.getWindow() != null) {
                                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                                WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
                                params.width = Common.dp2px(TabBar.this,300);
                                params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                                params.gravity = Gravity.CENTER;
                                dialog.getWindow().setAttributes(params);
                            }

                            // 设置更新按钮点击事件
                            btnUpdate.setOnClickListener(v -> {
                                try {
                                    Intent intent = new Intent(Intent.ACTION_VIEW);
                                    intent.setData(Uri.parse(url));
                                    startActivity(intent);
                                    dialog.dismiss();
                                } catch (Exception e) {
                                    MyToast.showCustom(TabBar.this, getString(R.string.cannot_open_link));
                                }
                            });

                            // 设置取消按钮（如果布局中有）
                            // Button btnCancel = dialog.findViewById(R.id.btn_cancel);
                            // if (btnCancel != null) {
                            //     btnCancel.setOnClickListener(v -> {
                            //         if (!forceUpdate) {
                            //             dialog.dismiss();
                            //         }
                            //     });
                            // }

                            // 设置对话框属性
                            dialog.setCancelable(!forceUpdate);

                            // 设置返回键监听
                            dialog.setOnKeyListener((d, keyCode, event) -> {
                                if (forceUpdate && keyCode == KeyEvent.KEYCODE_BACK) {
                                    return true;
                                }
                                return false;
                            });

                            // 显示对话框
                            dialog.show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResultData<VersionData>> call, Throwable t) {
                        // 失败处理
                    }
                });
    }

    @Override
    public void onBackPressed() {
        // 如果当前不是首页，直接切回首页
        if (activeFragment != homeFragment) {
            getSupportFragmentManager().beginTransaction()
                    .hide(activeFragment)
                    .show(homeFragment)
                    .commitAllowingStateLoss();
            selectTab(R.id.tab_home);
            return;
        }

        // 双击退出逻辑
        long now = System.currentTimeMillis();
        if (now - lastBackTime < 2000) {
            finishAffinity(); // 退出应用
        } else {
            lastBackTime = now;
            MyToast.showCustomBottom(this, getString(R.string.press_again_to_exit));
        }
    }

    @SuppressLint("ResourceAsColor")
    private void resetAllTabs() {
        textHome.setTextColor(R.color.gray);
        textOrder.setTextColor(R.color.gray);
        textMy.setTextColor(R.color.gray);

        textHome.setTypeface(Typeface.DEFAULT);
        textOrder.setTypeface(Typeface.DEFAULT);
        textMy.setTypeface(Typeface.DEFAULT);

        iconHome.setImageResource(R.drawable.ic_sy0);
        iconOrder.setImageResource(R.drawable.ic_dd0);
        iconMy.setImageResource(R.drawable.ic_wd0);

        // 恢复 icon 缩放和位置
        iconHome.animate().scaleX(1).scaleY(1).translationY(0).setDuration(150).start();
        iconOrder.animate().scaleX(1).scaleY(1).translationY(0).setDuration(150).start();
        iconMy.animate().scaleX(1).scaleY(1).translationY(0).setDuration(150).start();
    }



}