package com.pakistan.loan.config;

import com.pakistan.loan.BuildConfig;

public class AppConfig {

    /*正式*/
    public final static String PRO = "PRO";
    /*打包测试*/
    public final static String DEVPLUS = "DEVPLUS";
    /*本地测试*/
    public final static String DEV = "DEV";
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
    /*APP_ID -> 巴基斯坦-UpStart 1000001 菲律宾 1000002*/
    public final static Integer APP_ID = Integer.parseInt(BuildConfig.APP_ID);
//    public final static Integer APP_ID = 1000001;
    /* 菲律宾 PHP 巴基斯坦 PKR */
    public final static String CURRENCY_CODE = BuildConfig.CURRENCY_CODE;
    /* 菲律宾 ₱ 巴基斯坦 Rs.  */
    public final static String CURRENCY_SYMBOL = BuildConfig.CURRENCY_SYMBOL;
    /* 支付渠道 */
    public final static  String PAYMENT_ONE = BuildConfig.PAYMENT_ONE;
    public final static  String PAYMENT_TWO = BuildConfig.PAYMENT_TWO;
    /* 手机号开头 */
    public final static String MOBILE_PHONE = BuildConfig.MOBILE_PHONE;
    public final static String CHANNEL = BuildConfig.CHANNEL;
    public final static String COUNTRY_PHONE = BuildConfig.COUNTRY_PHONE;
    public final static String COUNTRY_MONEY = BuildConfig.COUNTRY_MONEY;
    /**
     * 获取接口URL
     * @param env PRO（正式） ｜ DEV (测试) http://192.168.10.14:9090/api/ /  打包测试 https://testloanapi.upstart.fit/api/
     * @return 接口地址
     */
    public static String getBaseUrl(String env){
        String url = env.equals(DEV) ? "http://192.168.10.20:9090/api/" : "https://loanapi.upstart.fit/api/";
        System.out.println("当前环境--------" + url);
        return url;
    }

}
