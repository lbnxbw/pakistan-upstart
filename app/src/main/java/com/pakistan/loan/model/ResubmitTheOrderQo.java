package com.pakistan.loan.model;
import com.pakistan.loan.utils.AppInfo;
import com.pakistan.loan.utils.CalendarEventInfo;
import com.pakistan.loan.utils.CallLogInfo;
import com.pakistan.loan.utils.SmsInfo;

import java.math.BigDecimal;
import java.util.List;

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
