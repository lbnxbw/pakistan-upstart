package com.pakistan.loan.utils;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class OcrResponse {
    private String request_id;
    private String status;
    private String reason;
    private List<Result> results;

    public String getRequestId() { return request_id; }
    public String getStatus() { return status; }
    public String getReason() { return reason; }
    public List<Result> getResults() { return results; }

    public boolean isSuccess() {
        return "OK".equals(status);
    }

    public static class Result {
        private String card_type;
        private String card_side;
        private CardInfo card_info;

        public String getCardType() { return card_type; }
        public String getCardSide() { return card_side; }
        public CardInfo getCardInfo() { return card_info; }

        // 判断是否正面
        public boolean isFrontSide() {
            return "front".equalsIgnoreCase(card_side);
        }

        // 判断是否背面
        public boolean isBackSide() {
            return "back".equalsIgnoreCase(card_side);
        }
    }

    public static class CardInfo {
        // ==================== 巴基斯坦身份证字段 ====================
        // 正面字段
        private String id_number;
        private String expiry_date;
        private String issue_date;
        private String name;
        @SerializedName("name_urdu")
        private String nameUrdu;
        private String birthday;
        private String gender;
        private String father_name;
        @SerializedName("father_name_urdu")
        private String fatherNameUrdu;
        private String identifier;
        private String country_of_stay;

        // 背面字段 - 地址信息
        @SerializedName("permanent_address")
        private String permanentAddress;
        @SerializedName("permanent_address_urdu")
        private String permanentAddressUrdu;
        @SerializedName("current_address")
        private String currentAddress;
        @SerializedName("current_address_urdu")
        private String currentAddressUrdu;

        // 地址拆分字段
        @SerializedName("house_no")
        private String houseNo;
        @SerializedName("street")
        private String street;
        @SerializedName("village")
        private String village;
        @SerializedName("tehsil")
        private String tehsil;
        @SerializedName("district")
        private String district;
        @SerializedName("city")
        private String city;
        @SerializedName("province")
        private String province;
        @SerializedName("postal_code")
        private String postalCode;

        // ==================== 菲律宾身份证字段 ====================
        // 菲律宾 PhilID 字段
        @SerializedName("philsys_card_number")
        private String philsysCardNumber;      // PCN: 16位公开卡号

        @SerializedName("philsys_number")
        private String philsysNumber;           // PSN: 12位永久识别号

        @SerializedName("full_name")
        private String fullName;                // 完整姓名

        @SerializedName("first_name")
        private String firstName;               // 名

        @SerializedName("middle_name")
        private String middleName;              // 中间名

        @SerializedName("last_name")
        private String lastName;                // 姓

        @SerializedName("birth_date")
        private String birthDate;               // 出生日期 MM/DD/YYYY

        @SerializedName("birth_place")
        private String birthPlace;              // 出生地

        @SerializedName("residence_address")
        private String residenceAddress;        // 居住地址

        @SerializedName("sex")
        private String sex;                     // 性别 Male/Female

        @SerializedName("blood_type")
        private String bloodType;               // 血型 A/B/AB/O

        @SerializedName("marital_status")
        private String maritalStatus;           // 婚姻状况

        @SerializedName("date_of_issuance")
        private String dateOfIssuance;          // 签发日期

        @SerializedName("card_expiry")
        private String cardExpiry;              // 卡片有效期

        // 菲律宾身份证正反面标识
        @SerializedName("document_type")
        private String documentType;            // PhilID, DriverLicense, etc.

        // 菲律宾特有的行政区划
        @SerializedName("region")
        private String region;                  // 大区

        @SerializedName("province_ph")
        private String provincePh;              // 省份（菲律宾）

        @SerializedName("city_municipality")
        private String cityMunicipality;        // 城市/自治市

        @SerializedName("barangay")
        private String barangay;                // 镇/区（菲律宾特有）
        // 通用字段
        @SerializedName("card_type")
        private String cardType;  // ID, UMID, DL, etc.

        @SerializedName("address")
        private String address;   // 地址（所有类型都有）

        // UMID 专用字段
        @SerializedName("surname")
        private String surname;   // 姓（UMID 用这个）

        @SerializedName("give_name")
        private String giveName;  // 名
        // ==================== 通用 Getter ====================
        // 巴基斯坦字段 Getter
        public String getIdNumber() { return id_number; }
        public String getExpiryDate() { return expiry_date; }
        public String getIssueDate() { return issue_date; }
        public String getName() { return name; }
        public String getNameUrdu() { return nameUrdu; }
        public String getBirthday() { return birthday; }
        public String getGender() { return gender; }
        public String getFatherName() { return father_name; }
        public String getFatherNameUrdu() { return fatherNameUrdu; }
        public String getIdentifier() { return identifier; }
        public String getCountryOfStay() { return country_of_stay; }

        public String getPermanentAddress() { return permanentAddress; }
        public String getPermanentAddressUrdu() { return permanentAddressUrdu; }
        public String getCurrentAddress() { return currentAddress; }
        public String getCurrentAddressUrdu() { return currentAddressUrdu; }
        public String getHouseNo() { return houseNo; }
        public String getStreet() { return street; }
        public String getVillage() { return village; }
        public String getTehsil() { return tehsil; }
        public String getDistrict() { return district; }
        public String getCity() { return city; }
        public String getProvince() { return province; }
        public String getPostalCode() { return postalCode; }

        // 菲律宾字段 Getter

        public String getPhilsysCardNumber() { return philsysCardNumber; }
        public String getPhilsysNumber() { return philsysNumber; }
        public String getFullName() { return fullName; }
        public String getFirstName() { return firstName; }
        public String getMiddleName() { return middleName; }
        public String getLastName() { return lastName; }
        public String getBirthDate() { return birthDate; }
        public String getBirthPlace() { return birthPlace; }
        public String getResidenceAddress() { return residenceAddress; }
        public String getSex() { return sex; }
        public String getBloodType() { return bloodType; }
        public String getMaritalStatus() { return maritalStatus; }
        public String getDateOfIssuance() { return dateOfIssuance; }
        public String getCardExpiry() { return cardExpiry; }
        public String getDocumentType() { return documentType; }
        public String getRegion() { return region; }
        public String getProvincePh() { return provincePh; }
        public String getCityMunicipality() { return cityMunicipality; }
        public String getBarangay() { return barangay; }
        public String getCardType() { return cardType; }
        public String getAddress() { return address; }
        public String getSurname() { return surname; }
        public String getGiveName() { return giveName; }

        // ==================== 工具方法 ====================

        // 从菲律宾身份证获取完整姓名（拼音顺序：姓+名）
        public String getFullNamePh() {
            if (fullName != null && !fullName.isEmpty()) {
                return fullName;
            }
            if (firstName != null || lastName != null) {
                return (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
            }
            return null;
        }

        // 从巴基斯坦身份证解析号码
        public void parseIdNumber() {
            if (id_number != null && id_number.matches("\\d{5}-\\d{7}-\\d")) {
                String[] parts = id_number.split("-");
                if (parts.length == 3) {
                    // 这些变量需要在类中定义，或者直接使用
                    // familyNumber = parts[0];
                    // serialNumber = parts[1];
                    // genderDigit = parts[2];
                }
            }
        }

        // 判断是否为菲律宾身份证
        public boolean isPhilippinesId() {
            return philsysCardNumber != null || philsysNumber != null;
        }

        // 判断是否为巴基斯坦身份证
        public boolean isPakistanId() {
            return id_number != null && id_number.matches("\\d{5}-\\d{7}-\\d");
        }

        // 获取菲律宾完整居住地址
        public String getFullResidenceAddress() {
            StringBuilder sb = new StringBuilder();
            if (houseNo != null) sb.append(houseNo).append(" ");
            if (street != null) sb.append(street).append(", ");
            if (barangay != null) sb.append(barangay).append(", ");
            if (cityMunicipality != null) sb.append(cityMunicipality).append(", ");
            if (provincePh != null) sb.append(provincePh).append(", ");
            if (region != null) sb.append(region);
            String result = sb.toString().trim();
            return result.isEmpty() ? residenceAddress : result;
        }
    }
}