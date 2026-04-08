package com.pakistan.loan.model;

import java.security.Key;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductTermsQo {
    private String id;
    private String productId;
    private int day;
    private double tax;
    private double interest;
    private double audit;
    private int status;
    private double totalRepay;
    private String expire;
    private double overdueInterest;
    private String createTime;
}
