package com.pakistan.loan.model;

public class LiveDurationModel {
    private String displayText;  // 显示的文字（如："15秒"）
    private int seconds;         // 对应的秒数
    private boolean isSelected;  // 是否被选中

    public LiveDurationModel(String displayText, int seconds) {
        this.displayText = displayText;
        this.seconds = seconds;
        this.isSelected = false;
    }

    public String getDisplayText() { return displayText; }
    public void setDisplayText(String displayText) { this.displayText = displayText; }

    public int getSeconds() { return seconds; }
    public void setSeconds(int seconds) { this.seconds = seconds; }

    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }
}