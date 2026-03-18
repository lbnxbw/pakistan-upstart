package com.pakistan.loan.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class getRePayMoneyQo {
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
    private String channelText;

    private String paymentOrderNo;

    private String createTime;
    private String paymentTime;
}
