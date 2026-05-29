package com.pakistan.loan.utils;

import android.content.Context;
import android.util.AttributeSet;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputConnectionWrapper;

import androidx.appcompat.widget.AppCompatEditText;

public class PasteDetectEditText extends AppCompatEditText {

    private boolean isPasting = false;
    private OnPasteListener pasteListener;

    public PasteDetectEditText(Context context) {
        super(context);
    }

    public PasteDetectEditText(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public PasteDetectEditText(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public boolean onTextContextMenuItem(int id) {
        // 检测到粘贴操作（长按菜单的粘贴按钮）
        if (id == android.R.id.paste) {
            isPasting = true;
            post(() -> isPasting = false);

            // 可选：获取粘贴板内容
            String pastedText = getText().toString();
            if (pasteListener != null) {
                pasteListener.onPaste(pastedText);
            }
        }
        return super.onTextContextMenuItem(id);
    }

    @Override
    protected void onTextChanged(CharSequence text, int start, int lengthBefore, int lengthAfter) {
        super.onTextChanged(text, start, lengthBefore, lengthAfter);

        if (isPasting) {
            System.out.println("=== 内容通过粘贴输入: " + text);
        }
    }

    @Override
    public InputConnection onCreateInputConnection(EditorInfo outAttrs) {
        InputConnection inputConnection = super.onCreateInputConnection(outAttrs);
        return new InputConnectionWrapper(inputConnection, true) {
            @Override
            public boolean commitText(CharSequence text, int newCursorPosition) {
                // 检测键盘粘贴按钮（一次提交多个字符）
                if (text != null && text.length() > 3) {
                    System.out.println("=== 键盘粘贴检测到: " + text);
                    if (pasteListener != null) {
                        pasteListener.onPaste(text.toString());
                    }
                }
                return super.commitText(text, newCursorPosition);
            }
        };
    }

    /**
     * 设置粘贴监听器
     */
    public void setOnPasteListener(OnPasteListener listener) {
        this.pasteListener = listener;
    }

    /**
     * 判断当前内容是否是通过粘贴输入的
     */
    public boolean isContentPasted() {
        return isPasting;
    }

    /**
     * 粘贴监听接口
     */
    public interface OnPasteListener {
        void onPaste(String content);
    }
}