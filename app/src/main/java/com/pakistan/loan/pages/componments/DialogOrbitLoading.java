package com.pakistan.loan.pages.componments;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.LinearInterpolator;

import com.pakistan.loan.R;

public class DialogOrbitLoading extends Dialog {

    public DialogOrbitLoading(Context context) {
        super(context, android.R.style.Theme_Translucent_NoTitleBar);
        setContentView(R.layout.dialog_loading_orbit);
        setCancelable(false);                // 不允许点击返回
        setCanceledOnTouchOutside(false);    // 不允许点击外部关闭
    }

}
