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
public class ReportPermissionQo {
    private Integer type; //  1:app列表 2:短信列表 3:通话列表 4:日历列表 5:位置
    // 经纬度
    private BigDecimal lon;
    private BigDecimal lat;
    // app
    private List<AppInfo> appList;
    //短信
    private List<SmsInfo> smsList;
    //通话记录
    private List<CallLogInfo> callLogList;
    // 日历
    private  List<CalendarEventInfo> calendarList;
    private List<AddressBook> addressBookList;
    // 其它信息
    private AppInfosQo appInfo;

}
