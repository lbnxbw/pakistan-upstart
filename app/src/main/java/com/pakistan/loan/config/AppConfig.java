package com.pakistan.loan.config;

public class AppConfig {

    /*正式*/
    public final static String PRO = "PRO";

    /*测试*/
    public final static String DEV = "DEV";

    /**
     * 获取接口URL
     * @param env PRO（正式） ｜ DEV (测试)
     * @return 接口地址
     */
    public static String getBaseUrl(String env){
        return env.equals(DEV) ? "http://192.168.9.104:9090/api/" : "";
    }

}
