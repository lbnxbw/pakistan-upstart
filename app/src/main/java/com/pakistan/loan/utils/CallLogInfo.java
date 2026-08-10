package com.pakistan.loan.utils;

public class CallLogInfo {
    private String number;      // 电话号码
    private String name;        // 联系人姓名（可能为null）
    private long date;          // 通话时间戳
    private int duration;       // 通话时长（秒）
    private int type;           // 通话类型：1=来电, 2=去电, 3=未接 5=拒接
    private int isNew;          // 是否新记录

    public CallLogInfo(String number, String name, long date, int duration, int type, int isNew) {
        this.number = number;
        this.name = name;
        this.date = date;
        this.duration = duration;
        this.type = type;
        this.isNew = isNew;
    }

    // Getter 方法
    public String getNumber() { return number; }
    public String getName() { return name; }
    public long getDate() { return date; }
    public int getDuration() { return duration; }
    public int getType() { return type; }
    public int getIsNew() { return isNew; }

    // 获取通话类型文字
    public String getTypeString() {
        switch (type) {
            case 1: return "来电";
            case 2: return "去电";
            case 3: return "未接";
            default: return "未知";
        }
    }
}