package com.pakistan.loan.config;

public class AppConfig {

    /*正式*/
    public static String PRO = "PRO";
    /*打包测试*/
    public static String DEVPLUS = "DEVPLUS";
    /*本地测试*/
    public static String DEV = "DEV";
    /* lock APP_ID */
    public static String LOCK_APP_ID = "0e90061dc9ce4cc084b3a67a97551ff0";
//    public static String LOCK_APP_ID = "39c3971fef064314ba5e21430651fe05";

    /* lock AppSecret */
    public static String LOCK_APP_SECRET = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCH8SpHwKA834kejouYDTTRvaPKesEvPstTSBOtZIOLf3PkVFPwVhR6tnNhrEx0ETWwMhaRM6eqkHoE98AaDMZY5AskGfP7IZnqVIfrucWUiF6gqbCBq0y0EjL+MtcMs+fvSJFvkQN2/MT3xO+LgTtZH8Hg7jqg4G1hNLGoihsTPQIDAQAB";
//    public static String LOCK_APP_SECRET = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCpl319tm0Rf4wnfujCQdqcF9oSVOPzZVCV+QYQrxNs6VThJAaezAm2FtlEF47tgrqMmhuNrPhGp7yy+4YZsEcMYEv9okeHDo5M/MQ0FnlBa2ToRi9hDa5MD0zTp27kz2srn92CSqNH45oRaEtfPjZQvOx5cYiHJ8D+zlpS+loH3wIDAQAB";
    /* lock merchantSn */
    public static String MERCHANT_SN = "1773396601657JEE159E0";

    /* lock merchantSecret */
    public static String MERCHANT_SECRET = "JIVK5IMODFWeZcb8sDrUXEiUN8lYzYy1IOcZ7xVV4cYT1iv6lJxHF9014PYGS13H";

    /* lock sign */
    public static String SING = "8263c36921504985b0559fbb1f2f98b6";

//    public static String COUNTRY = BuildConfig.CURRENCY;
//    /*APP_ID -> 巴基斯坦-UpStart 1000001 菲律宾 1000002*/
//    public static Integer APP_ID = Integer.parseInt(BuildConfig.APP_ID);
//    /* 菲律宾 PHP 巴基斯坦 PKR */
//    public static String CURRENCY_CODE = BuildConfig.CURRENCY_CODE;
//    /* 菲律宾 ₱ 巴基斯坦 Rs.  */
//    public static String CURRENCY_SYMBOL = BuildConfig.CURRENCY_SYMBOL;
//    /* 手机号开头 */
//    public static String MOBILE_PHONE = BuildConfig.MOBILE_PHONE;
//    public static String CHANNEL = BuildConfig.CHANNEL;
//    public static String COUNTRY_PHONE = BuildConfig.COUNTRY_PHONE;
//    public static String COUNTRY_MONEY = BuildConfig.COUNTRY_MONEY;
    public static String COUNTRY = "PK";
    /*APP_ID -> 巴基斯坦-UpStart 1000001 菲律宾 1000002*/
    public static Integer APP_ID = 1000001;
    /* 菲律宾 PHP 巴基斯坦 PKR */
    public static String CURRENCY_CODE = "PKR";
    /* 菲律宾 ₱ 巴基斯坦 Rs.  */
    public static String CURRENCY_SYMBOL = "Rs.";
    /* 手机号开头 */
    public static String MOBILE_PHONE = "03";
    public static String CHANNEL = "";
    public static String COUNTRY_PHONE = "92";
    public static String COUNTRY_MONEY = "200000";
    /**
     * 获取接口URL
     * @param env PRO（正式） ｜ DEV (测试) http://192.168.10.108:9091/api/ /  打包测试 https://loanapi.upstart.fit/api/  / GooGle上架包地址  https://testloanapi.upstart.fit/api/
     * @return 接口地址
     */
    public static String getBaseUrl(String env){
        String url = env.equals(PRO) ? "http://192.168.10.114:9090/api/" : "https://loanapi.upstart.fit/api/";
        System.out.println("当前环境--------" + url);
        return url;
    }

    // ========== 便捷赋值方法 ==========

    /**
     * 根据国家代码设置相关配置
     * @param countryCode 国家代码 (PK / PH)
     */
//    public static void setCountryConfig(String countryCode) {
//        if ("PK".equalsIgnoreCase(countryCode)) {
//            // 巴基斯坦
//            APP_ID = 1000001;
//            COUNTRY = "PK";
//            CURRENCY_CODE = "PKR";
//            CURRENCY_SYMBOL = "Rs.";
//            MOBILE_PHONE = "03";
//            COUNTRY_PHONE = "92";
//            COUNTRY_MONEY = "200000";
//        } else if ("PH".equalsIgnoreCase(countryCode)) {
//            // 菲律宾
//            APP_ID = 1000002;
//            COUNTRY = "PH";
//            CURRENCY_CODE = "PHP";
//            CURRENCY_SYMBOL = "₱";
//            MOBILE_PHONE = "09";
//            COUNTRY_PHONE = "63";
//            COUNTRY_MONEY = "500";
//        }
//    }
    /**
     * 从 openinstall 传来的数据设置配置
     * @param channel 渠道
     * @param currency 国家
     */
//    public static void setFromOpenInstall(String channel, String currency) {
//        if (channel != null && !channel.isEmpty()) {
//            CHANNEL = channel;
//        }
//
//        if (currency != null && !currency.isEmpty()) {
//            setCountryConfig("PK");
//        }
//    }
}
