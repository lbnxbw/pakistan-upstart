package com.pakistan.loan.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.pakistan.loan.R;

public class MyToast {

    private static Toast mToast;

    /**
     * 普通短时Toast，默认底部显示
     */
    public static void show(Context context, String message) {
        show(context, message, Toast.LENGTH_SHORT, Gravity.BOTTOM, 0, 100);
    }

    /**
     * 自定义布局Toast（不带图标），默认居中显示
     */
    public static void showCustom(Context context, String message) {
        LayoutInflater inflater = LayoutInflater.from(context);
        @SuppressLint("InflateParams") View layout = inflater.inflate(R.layout.toast_custom, null);

        TextView text = layout.findViewById(R.id.toast_text);
        text.setText(message);

        if (mToast == null) {
            mToast = new Toast(context.getApplicationContext());
        }
        mToast.setView(layout);
        mToast.setDuration(Toast.LENGTH_SHORT);
        mToast.setGravity(Gravity.CENTER, 0, 0);
        mToast.show();
    }

    public static void showCustomBottom(Context context, String message) {
        LayoutInflater inflater = LayoutInflater.from(context);
        @SuppressLint("InflateParams") View layout = inflater.inflate(R.layout.toast_custom, null);

        TextView text = layout.findViewById(R.id.toast_text);
        text.setText(message);

        if (mToast == null) {
            mToast = new Toast(context.getApplicationContext());
        }
        mToast.setView(layout);
        mToast.setDuration(Toast.LENGTH_SHORT);
        mToast.setGravity(Gravity.BOTTOM, 0, 50);
        mToast.show();
    }

    /**
     * 带时长、位置的Toast
     */
    public static void show(Context context, String message, int duration, int gravity, int xOffset, int yOffset) {
        if (mToast == null) {
            mToast = Toast.makeText(context.getApplicationContext(), message, duration);
        } else {
            mToast.setText(message);
            mToast.setDuration(duration);
        }
        mToast.setGravity(gravity, xOffset, yOffset);
        mToast.show();
    }

    /**
     * 带图标的自定义Toast，默认居中显示
     */
    public static void showWithIcon(Context context, String message, int iconResId) {
//        LayoutInflater inflater = LayoutInflater.from(context);
//        View layout = inflater.inflate(R.layout.toast_with_icon, null);
//
//        TextView text = layout.findViewById(R.id.toast_text);
//        ImageView icon = layout.findViewById(R.id.toast_icon);
//
//        text.setText(message);
//        icon.setImageResource(iconResId);
//
//        if (mToast == null) {
//            mToast = new Toast(context.getApplicationContext());
//        }
//        mToast.setView(layout);
//        mToast.setDuration(Toast.LENGTH_SHORT);
//        mToast.setGravity(Gravity.CENTER, 0, 0);
//        mToast.show();
    }

    /**
     * 清空当前Toast
     */
    public static void cancel() {
        if (mToast != null) {
            mToast.cancel();
        }
    }
}

