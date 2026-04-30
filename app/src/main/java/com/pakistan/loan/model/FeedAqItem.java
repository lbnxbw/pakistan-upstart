package com.pakistan.loan.model;

public class FeedAqItem {
    private Integer index;
    private String title;      // 标题
    private String content;    // 内容
    private boolean isExpanded; // 是否展开

    public FeedAqItem(int index, String title, String content) {
        this.index = index;
        this.title = title;
        this.content = content;
        this.isExpanded = false;
    }

    public Integer getIndex() { return index; }
    public void setIndex(int index) { this.index = index; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public boolean isExpanded() { return isExpanded; }
    public void setExpanded(boolean expanded) { isExpanded = expanded; }
}