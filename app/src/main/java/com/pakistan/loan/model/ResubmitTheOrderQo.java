package com.pakistan.loan.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResubmitTheOrderQo {
    private String id; // 原来的订单id
    private String loanAccount; // 钱包号
    private String channelText; // 收款渠道 Jazzcash ｜ Easypaisa
}
