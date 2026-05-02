package com.pakistan.loan.base;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.pakistan.loan.base.BaseActivity;

public abstract class BaseFragment extends Fragment {

    // 显示全局通知
    protected void showGlobalMessage() {
        if (getActivity() instanceof BaseActivity) {
            ((BaseActivity) getActivity()).showGlobalMessage();
        }
    }

    // 显示全局通知（自动隐藏）
    protected void showGlobalMessage(long delayMillis) {
        if (getActivity() instanceof BaseActivity) {
            ((BaseActivity) getActivity()).showGlobalMessage(delayMillis);
        }
    }

    // 隐藏全局通知
    protected void hideGlobalMessage() {
        if (getActivity() instanceof BaseActivity) {
            ((BaseActivity) getActivity()).hideGlobalMessage();
        }
    }
}