package com.pakistan.loan.config;

public class AppConfig {

    /*正式*/
    public final static String PRO = "PRO";

    /*测试*/
    public final static String DEV = "DEV";

    /*APP_ID -> 巴基斯坦-UpStart*/
    public final static Integer APP_ID = 1000001;

    /* lock APP_ID */
    public final static String LOCK_APP_ID = "0e90061dc9ce4cc084b3a67a97551ff0";

    /* lock AppSecret */
    public final static String LOCK_APP_SECRET = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCH8SpHwKA834kejouYDTTRvaPKesEvPstTSBOtZIOLf3PkVFPwVhR6tnNhrEx0ETWwMhaRM6eqkHoE98AaDMZY5AskGfP7IZnqVIfrucWUiF6gqbCBq0y0EjL+MtcMs+fvSJFvkQN2/MT3xO+LgTtZH8Hg7jqg4G1hNLGoihsTPQIDAQAB";

    /* lock merchantSn */
    public final static String MERCHANT_SN = "1773396601657JEE159E0";

    /* lock merchantSecret */
    public final static String MERCHANT_SECRET = "JIVK5IMODFWeZcb8sDrUXEiUN8lYzYy1IOcZ7xVV4cYT1iv6lJxHF9014PYGS13H";

    /* lock sign */
    public final static String SING = "8263c36921504985b0559fbb1f2f98b6";
    public final static String COUNTRY = "PK";

    /**
     * 获取接口URL
     * @param env PRO（正式） ｜ DEV (测试)
     * @return 接口地址
     */
    public static String getBaseUrl(String env){
//        return env.equals(DEV) ? "https://e0b2-185-135-77-174.ngrok-free.app/api/" : "";
//        return env.equals(DEV) ? "http://192.168.10.11:9090/api/" : "";
//        return env.equals(DEV) ? "http://172.29.2.1:9090/api/" : "";
        return env.equals(DEV) ? "https://loanapi.upstart.fit/api/" : "";
//        return env.equals(DEV) ? "https://f72d-185-135-76-78.ngrok-free.app/api/" : "";
//        return env.equals(DEV) ? "https://f72d-185-135-76-78.ngrok-free.app/api/" : "";
    }

}
