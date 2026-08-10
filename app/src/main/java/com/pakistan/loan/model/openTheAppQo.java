package com.pakistan.loan.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class openTheAppQo {
    private String adId; //广告id
    private String sessionId;
    private String channel; //渠道
    private String gaid;
    private String appsflyerId;
}
