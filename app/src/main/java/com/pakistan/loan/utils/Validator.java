package com.pakistan.loan.utils;

import android.text.TextUtils;

import com.pakistan.loan.config.AppConfig;

import java.util.regex.Pattern;

public class Validator {

    // 邮箱正则
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

    // 密码正则：至少1个大写，1个小写，1个数字，最少8位
    private static final String PASSWORD_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$";

    // 巴基斯坦手机号正则
    private static final String PHONE_BJST = "^" + AppConfig.MOBILE_PHONE + "\\d{9}$";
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
     * 校验手机号
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        String phones = phone;
        phones = phones.replaceAll("\\s", "");
        return Pattern.matches(PHONE_BJST, phones);
    }

    public static class PakistaniCNICValidator {

        // CNIC 正则表达式（带连字符）
        private static final String CNIC_PATTERN_WITH_DASH = "^[0-9]{5}-[0-9]{7}-[0-9]{1}$";

        // CNIC 正则表达式（不带连字符）
        private static final String CNIC_PATTERN_WITHOUT_DASH = "^[0-9]{13}$";

        // 地区代码范围（根据巴基斯坦实际地区代码，这里列出部分）
        private static final int MIN_DISTRICT_CODE = 10000;
        private static final int MAX_DISTRICT_CODE = 99999;

        /**
         * 校验巴基斯坦身份证号（主方法）
         * @param cnic 身份证号（可带连字符或不带）
         * @return 校验结果
         */
        public static ValidationResult validateCNIC(String cnic) {
            ValidationResult result = new ValidationResult();

            if (TextUtils.isEmpty(cnic)) {
                result.setValid(false);
                result.setErrorMessage("CNIC cannot be empty");
                return result;
            }

            // 移除空格
            cnic = cnic.trim();

            // 检查格式
            if (!isValidFormat(cnic)) {
                result.setValid(false);
                result.setErrorMessage("Invalid CNIC format. Should be 12345-1234567-1 or 13 digits");
                return result;
            }

            // 标准化格式（移除连字符）
            String cleanCNIC = cnic.replace("-", "");

            // 检查长度
            if (cleanCNIC.length() != 13) {
                result.setValid(false);
                result.setErrorMessage("CNIC must be 13 digits");
                return result;
            }

            // 检查是否全为数字
            if (!TextUtils.isDigitsOnly(cleanCNIC)) {
                result.setValid(false);
                result.setErrorMessage("CNIC must contain only digits");
                return result;
            }

            // 校验地区代码
            String districtCode = cleanCNIC.substring(0, 5);
            if (!isValidDistrictCode(districtCode)) {
                result.setValid(false);
                result.setErrorMessage("Invalid district code");
                return result;
            }

            // 校验性别位（第13位）
            String genderDigit = cleanCNIC.substring(12);
            int genderNumber = Integer.parseInt(genderDigit);
            if (!isValidGenderDigit(genderNumber)) {
                result.setValid(false);
                result.setErrorMessage("Invalid gender digit (must be 1-7 for male, 2-8 for female)");
                return result;
            }

            // 校验个人编号（不能全为0）
            String personalNumber = cleanCNIC.substring(5, 12);
            if (personalNumber.equals("0000000")) {
                result.setValid(false);
                result.setErrorMessage("Invalid personal number");
                return result;
            }

            // Luhn算法校验（可选，提高准确性）
            if (!luhnCheck(cleanCNIC)) {
                result.setValid(false);
                result.setErrorMessage("Invalid CNIC checksum");
                return result;
            }

            result.setValid(true);
            result.setGender(getGender(genderNumber));
            result.setFormattedCNIC(formatCNIC(cleanCNIC));
            result.setErrorMessage(null);

            return result;
        }

        /**
         * 检查格式是否正确
         */
        private static boolean isValidFormat(String cnic) {
            if (cnic.contains("-")) {
                return Pattern.matches(CNIC_PATTERN_WITH_DASH, cnic);
            } else {
                return Pattern.matches(CNIC_PATTERN_WITHOUT_DASH, cnic);
            }
        }

        /**
         * 校验地区代码是否有效
         */
        private static boolean isValidDistrictCode(String code) {
            try {
                int districtCode = Integer.parseInt(code);
                // 地区代码应该在有效范围内
                // 这里可以根据实际需求添加具体的地区代码列表
                return districtCode >= MIN_DISTRICT_CODE && districtCode <= MAX_DISTRICT_CODE;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        /**
         * 校验性别位
         * 男性：奇数（1,3,5,7）
         * 女性：偶数（2,4,6,8）
         */
        private static boolean isValidGenderDigit(int digit) {
            return digit >= 1 && digit <= 8;
        }

        /**
         * 获取性别
         */
        private static String getGender(int digit) {
            if (digit % 2 == 0) {
                return "Female";
            } else {
                return "Male";
            }
        }

        /**
         * Luhn算法校验（可选）
         * 用于提高校验准确性
         */
        private static boolean luhnCheck(String cnic) {
            if (cnic == null || cnic.length() != 13) {
                return false;
            }

            int sum = 0;
            boolean alternate = false;

            for (int i = cnic.length() - 1; i >= 0; i--) {
                int n = Integer.parseInt(cnic.substring(i, i + 1));
                if (alternate) {
                    n *= 2;
                    if (n > 9) {
                        n = (n % 10) + 1;
                    }
                }
                sum += n;
                alternate = !alternate;
            }

            return (sum % 10 == 0);
        }

        /**
         * 格式化CNIC为标准格式：12345-1234567-1
         */
        public static String formatCNIC(String cnic) {
            if (TextUtils.isEmpty(cnic)) {
                return "";
            }

            // 移除所有非数字字符
            String clean = cnic.replaceAll("[^0-9]", "");

            if (clean.length() != 13) {
                return cnic; // 返回原始输入
            }

            return clean.substring(0, 5) + "-" +
                    clean.substring(5, 12) + "-" +
                    clean.substring(12);
        }

        /**
         * 移除格式，只保留数字
         */
        public static String cleanCNIC(String cnic) {
            if (TextUtils.isEmpty(cnic)) {
                return "";
            }
            return cnic.replaceAll("[^0-9]", "");
        }

        /**
         * 验证结果类
         */
        public static class ValidationResult {
            private boolean isValid;
            private String errorMessage;
            private String gender;
            private String formattedCNIC;

            public boolean isValid() {
                return isValid;
            }

            public void setValid(boolean valid) {
                isValid = valid;
            }

            public String getErrorMessage() {
                return errorMessage;
            }

            public void setErrorMessage(String errorMessage) {
                this.errorMessage = errorMessage;
            }

            public String getGender() {
                return gender;
            }

            public void setGender(String gender) {
                this.gender = gender;
            }

            public String getFormattedCNIC() {
                return formattedCNIC;
            }

            public void setFormattedCNIC(String formattedCNIC) {
                this.formattedCNIC = formattedCNIC;
            }
        }
    }



}
