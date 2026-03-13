package com.pakistan.loan.utils;

import java.util.regex.Pattern;

public class Validator {

    // 邮箱正则
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

    // 密码正则：至少1个大写，1个小写，1个数字，最少8位
    private static final String PASSWORD_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$";

    // 巴基斯坦手机号正则
    private static final String PHONE_BJST = "^03\\d{9}$";
    /**
     * 校验邮箱
     */
    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return Pattern.matches(EMAIL_REGEX, email);
    }

    /**
     * 校验密码
     */
    public static boolean isValidPassword(String password) {
        if (password == null) return false;
        return Pattern.matches(PASSWORD_REGEX, password);
    }
    /**
     * 校验巴基斯坦手机号
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        return Pattern.matches(PHONE_BJST, phone);
    }
}
