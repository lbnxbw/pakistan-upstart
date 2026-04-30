package com.pakistan.loan.utils;
public class CalendarEventInfo {
    private String title;       // 事件标题
    private String description; // 事件描述/备注 (你需要的字段)
    private long startTime;     // 开始时间 (毫秒)
    private long endTime;       // 结束时间 (毫秒)
    private String location;    // 事件地点

    // 构造方法和Getter/Setter
    public CalendarEventInfo(String title, String description, long startTime, long endTime, String location) {
        this.title = title;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public long getStartTime() { return startTime; }
    public long getEndTime() { return endTime; }
    public String getLocation() { return location; }
}