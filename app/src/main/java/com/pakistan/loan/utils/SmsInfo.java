package com.pakistan.loan.utils;
// 获取手机短信

public class SmsInfo {
    private String address;   // 发送方/接收方号码
    private String body;      // 短信内容
    private long date;        // 时间戳
    private int type;         // 1=接收, 2=发送
    private int read;        // 是否已读：0=未读，1=已读
    private int protocol;    // 协议：0=短信，1=彩信

    public SmsInfo(String address, String body, long date, int type,int read,int protocol) {
        this.address = address;
        this.body = body;
        this.date = date;
        this.type = type;
        this.read = read;
        this.protocol = protocol;
    }

    public String getAddress() { return address; }
    public String getBody() { return body; }
    public long getDate() { return date; }
    public int getType() { return type; }
    public long getRead() { return read; }
    public int getProtocol() { return protocol; }
}