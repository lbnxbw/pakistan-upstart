package com.pakistan.loan.pages.tabbar;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.pakistan.loan.R;
import com.pakistan.loan.pages.home.HomeFragment;
import com.pakistan.loan.pages.login.LoginActivity;
import com.pakistan.loan.pages.my.MyFragment;
import com.pakistan.loan.pages.order.OrderFragment;
import com.pakistan.loan.utils.MyToast;
import com.pakistan.loan.utils.PrefsUtil;

public class TabBar extends AppCompatActivity {

    private long lastBackTime = 0;
    private LinearLayout tabHome, tabOrder, tabMy;
    private ImageView iconHome, iconOrder, iconMy;
    private TextView textHome, textOrder, textMy;
    private Fragment activeFragment;
    private Fragment homeFragment, orderFragment, myFragment;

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