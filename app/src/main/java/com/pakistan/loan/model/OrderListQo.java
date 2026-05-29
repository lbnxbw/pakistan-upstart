package com.pakistan.loan.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public class OrderListQo {

        private String id;
        private String userId;
        private String productId;
        private String productTermId;

        private double loanAmount;
        private double paymentAmount;
        private double interest;
        private double tax;
        private double audit;
        private double settlementAmount;
        private double amountDue;
        private double overdueInterest;

        private String loanAccount;
        private int status;
        private String channelId;
        private String channelText;
        private String settlementOrderNo;
        private String device;
        private String paymentOrderNo;
        private String overdueTime;
        private String createTime;
        private String paymentTime;
        private String overdueDay;
        private String settlementTime;
        private String repayTime;
        private String settlementAccount;
        private Integer isResubmit; // 0 打款 1 钱包错误
    }
