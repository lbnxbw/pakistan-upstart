package com.pakistan.loan.model;

public class AppInfosQo {
    private String imei;
    private String phone;
    private String phoneModel;
    private Boolean isVpn;
    private Boolean isProxyUsed;
    private String inTime;  // ✅ 统一字段名
    private String adId;
    private String ip;
    private Boolean wifi;
    private String memory;

    // ========== Getter 方法 ==========
    public String getImei() {
        return imei;
    }

    public String getPhone() {
        return phone;
    }

    public String getPhoneModel() {
        return phoneModel;
    }

    public Boolean getIsVpn() {
        return isVpn;
    }

    public Boolean getIsProxyUsed() {
        return isProxyUsed;
    }

    public String getInTime() {
        return inTime;
    }

    public String getAdId() {
        return adId;
    }

    public String getIp() {
        return ip;
    }

    public Boolean getWifi() {
        return wifi;
    }

    public String getMemory() {
        return memory;
    }

    // ========== Setter 方法 ==========
    public void setImei(String imei) {
        this.imei = imei;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setPhoneModel(String phoneModel) {
        this.phoneModel = phoneModel;
    }

    public void setIsVpn(Boolean isVpn) {
        this.isVpn = isVpn;
    }

    public void setIsProxyUsed(Boolean isProxyUsed) {
        this.isProxyUsed = isProxyUsed;
    }

    // ✅ 统一方法名和字段名
    public void setInTime(String inTime) {
        this.inTime = inTime;
    }

    public void setAdId(String adId) {
        this.adId = adId;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public void setWifi(Boolean wifi) {
        this.wifi = wifi;
    }

    public void setMemory(String memory) {
        this.memory = memory;
    }
}