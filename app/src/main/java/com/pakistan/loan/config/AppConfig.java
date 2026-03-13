package com.pakistan.loan.config;

public class AppConfig {

    /*正式*/
    public final static String PRO = "PRO";

    /*测试*/
    public final static String DEV = "DEV";

    /*APP_ID -> 巴基斯坦-UpStart*/
    public final static Integer APP_ID = 1000001;

    /**
     * 获取接口URL
     * @param env PRO（正式） ｜ DEV (测试)
     * @return 接口地址
     */
    public static String getBaseUrl(String env){
//        return env.equals(DEV) ? "https://a851-185-135-77-237.ngrok-free.app/api/" : "";
        return env.equals(DEV) ? "http://192.168.9.104:9090/api/" : "";
//        return env.equals(DEV) ? "https://f72d-185-135-76-78.ngrok-free.app/api/" : "";
    }

}
