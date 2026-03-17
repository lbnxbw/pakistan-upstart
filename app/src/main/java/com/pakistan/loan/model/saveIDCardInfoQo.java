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
public class saveIDCardInfoQo {
    private String realName;
    private String idCardFront;
    private String idCardReverse;
    private String idCardHandheld;
    private String cnic;
    private String whatsApp;
    private String walletAccount;
    private List<String> easypaisa;
    private List<String> jazzcash;
    private List<PUserWallet> easypaisaArr;
    private List<PUserWallet> jazzcashArr;
}