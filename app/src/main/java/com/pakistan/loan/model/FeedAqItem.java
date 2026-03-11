package com.pakistan.loan.model;

public class FeedAqItem {
    private String title;      // 标题
    private String content;    // 内容
    private boolean isExpanded; // 是否展开

    public FeedAqItem(String title, String content) {
        this.title = title;
        this.content = content;
        this.isExpanded = false;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public boolean isExpanded() { return isExpanded; }
    public void setExpanded(boolean expanded) { isExpanded = expanded; }
}