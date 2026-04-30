package com.pakistan.loan.model;

public class AppInfosQo {
    private String imei;
    private String phone;
    private String phoneModel;
    private Boolean isVpn;
    private Boolean isProxyUsed;
    private String inTime;
    private String adId;
    private String ip;
    private Boolean wifi;
    private String memory;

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

    public void setInTimei(String inTime) {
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
