package com.pakistan.loan.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IsAppAuthQo {
    private Integer isReportLocation; // 位置
    private Integer isReportSms; // 短信
    private Integer isReportCall; // 通话记录
    private Integer isReportApp; // app
    private Integer isReportCalendar; // 日历
    private Integer isReportAppInfo;// 其他
    private Boolean isPopup; // 弹窗是否开启
    private Integer isReportAddressBook; // 通讯录
}