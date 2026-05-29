package com.pakistan.loan.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserMoneyData {
    private int id;
    private Integer limitAmount;
    private double keepPromises;
    private String productTerms;
    private String createTime;
    private int status;
    private Integer lockInFee;
    private Integer isResubmit;
}
