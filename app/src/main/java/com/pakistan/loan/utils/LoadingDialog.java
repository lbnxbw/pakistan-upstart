package com.pakistan.loan.utils;

import android.app.Dialog;
import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import com.pakistan.loan.R;

public class LoadingDialog {

    private Dialog dialog;
    private TextView tvMessage;

    public LoadingDialog(Context context) {
        this(context, "加载中...");
    }

    public LoadingDialog(Context context, String message) {
        init(context, message);
    }

    private void init(Context context, String message) {
        dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        // 加载自定义布局
        View view = LayoutInflater.from(context).inflate(R.layout.layout_custom_loading, null);
//        tvMessage = view.findViewById(R.id.tv_loading_message);
//        tvMessage.setText(message);

        dialog.setContentView(view);
        dialog.setCancelable(false);           // 不能通过返回键取消
        dialog.setCanceledOnTouchOutside(false); // 点击外部不能取消

        // 设置对话框窗口属性
        if (dialog.getWindow() != null) {
            Window window = dialog.getWindow();
            window.setBackgroundDrawableResource(android.R.color.transparent);

            WindowManager.LayoutParams params = window.getAttributes();
            params.gravity = Gravity.CENTER;    // 居中显示
            params.width = WindowManager.LayoutParams.WRAP_CONTENT;
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            window.setAttributes(params);
        }
    }

    /** 显示加载动画 */
    public void show() {
        if (dialog != null && !dialog.isShowing()) {
            dialog.show();
        }
    }

    /** 隐藏加载动画 */
    public void dismiss() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    /** 更新加载消息 */
    public void setMessage(String message) {
        if (tvMessage != null) {
            tvMessage.setText(message);
        }
    }

    /** 是否正在显示 */
    public boolean isShowing() {
        return dialog != null && dialog.isShowing();
    }
}