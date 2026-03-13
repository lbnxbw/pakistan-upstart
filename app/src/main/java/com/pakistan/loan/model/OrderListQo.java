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
        private double settlementAmount;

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
        private int overdueDay;
        private String settlementTime;

    }

//    id=2032384504718548993
//    userId=2030938872623448065
//    productId=1
//    productTermId=1
//    loanAmount=150.0  贷款金额
//    paymentAmount=0.0  放款金额
//    interest=22.5 利息
//    tax=22.5  税费
//    settlementAmount=195.0  总需要还款
//    loanAccount=03123456789
//    status=0
//    channelId=2030227894151692289 收款方式id
//    channelText=Easypaisa  收款方式
//    settlementOrderNo=null
//    device=22021211RC
//    paymentOrderNo=2032384504609497090
//    overdueTime=2026-03-21 17:13:20  还款日期
//    createTime=2026-03-13 17:13:20  放款日期
//    paymentTime=null
//    overdueDay=0
//    settlementTime=null
