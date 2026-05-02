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
    }

    public static class CardInfo {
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

        // Getters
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
    }
}