package com.pakistan.loan.model;
import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateRecordQo {
 private Integer limitAmount; //贷款额度
 private Integer phoneAmount; //手机价格
 private String phoneModel; //手机型号
 private String deviceNo; //设备订单号
 private String device; //设备唯一码
 private String channel; // 支付方式
}
