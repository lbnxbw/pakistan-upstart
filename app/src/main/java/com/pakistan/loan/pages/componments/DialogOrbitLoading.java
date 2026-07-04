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

import com.bumptech.glide.Glide;
import com.pakistan.loan.R;

import pl.droidsonroids.gif.GifDrawable;
import pl.droidsonroids.gif.GifImageView;

public class DialogOrbitLoading extends Dialog {

    private GifImageView gifImageView;

    public DialogOrbitLoading(Context context) {
        super(context, android.R.style.Theme_Translucent_NoTitleBar);
        setContentView(R.layout.dialog_loading_orbit);
        setCancelable(false);
        setCanceledOnTouchOutside(false);
        gifImageView = findViewById(R.id.gifImageView);
    }
    @Override
    public void show() {
        super.show();
        // 每次显示时，重新加载 GIF 从头播放
        resetAndStartGif();
    }

    @Override
    public void dismiss() {
        super.dismiss();
        // 可选：停止 GIF 播放，释放资源
        stopGif();
    }

    private void resetAndStartGif() {
        if (gifImageView == null) return;

        try {
            // 获取当前的 GifDrawable
            GifDrawable gifDrawable = (GifDrawable) gifImageView.getDrawable();
            if (gifDrawable != null) {
                // 重置到第一帧
                gifDrawable.reset();
                // 开始播放
                gifDrawable.start();
            } else {
                // 如果 Drawable 为空，重新设置资源
                gifImageView.setImageResource(R.drawable.logo_gif);
                GifDrawable newDrawable = (GifDrawable) gifImageView.getDrawable();
                if (newDrawable != null) {
                    newDrawable.start();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 降级方案：重新设置资源
            gifImageView.setImageResource(R.drawable.logo_gif);
        }
    }

    private void stopGif() {
        if (gifImageView == null) return;

        try {
            GifDrawable gifDrawable = (GifDrawable) gifImageView.getDrawable();
            if (gifDrawable != null) {
                gifDrawable.stop();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
