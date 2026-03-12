package com.pakistan.loan.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class saveIDCardInfoQo {
    private String realName;
    private String idCardFront;
    private String idCardReverse;
    private String idCardHandheld;
    private String cnic;
    private String walletAccount;
}