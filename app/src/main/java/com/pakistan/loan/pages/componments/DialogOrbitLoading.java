package com.pakistan.loan.pages.componments;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;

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
        try {
            // 检查 Activity 是否有效
            if (getContext() != null && getContext() instanceof Activity) {
                Activity activity = (Activity) getContext();
                if (activity.isFinishing() || activity.isDestroyed()) {
                    // Activity 已销毁，直接释放资源
                    stopGif();
                    return;
                }
            }

            // 检查 Dialog 是否正在显示
            if (isShowing()) {
                super.dismiss();
            }
            // 停止 GIF 播放，释放资源
            stopGif();
        } catch (IllegalArgumentException e) {
            // View not attached to window manager
            e.printStackTrace();
            stopGif();
        } catch (Exception e) {
            e.printStackTrace();
            stopGif();
        }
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
