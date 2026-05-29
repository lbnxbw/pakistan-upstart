package com.pakistan.loan.model;

import java.security.Key;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuotaMoneyQo {
    private String id;
    private int limitAmount;
    private String keepPromises;
    private List<ProductTermsQo> productTerms;
    private List<ProductListQo> productList;
    private String createTime;
    private int phoneAmount;
    private Integer lockInFee;
    private List<PUserWallet> easypaisaArr;
    private List<PUserWallet> jazzcashArr;
    private List<PUserWallet> gcashArr;
}
