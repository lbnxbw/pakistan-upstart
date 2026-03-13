package com.pakistan.loan.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class userMoneyData {
    private int id;
    private double limitAmount;
    private double keepPromises;
    private String productTerms;
    private String createTime;
}
