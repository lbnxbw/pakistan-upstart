package com.pakistan.loan.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class phoneLoginQo {
    private String phone;
    private String code;
    private Integer appId;
    private String phoneModel;
    private String channel;
    private String adId;
    private String sessionId;
    private String country;
    private String appsflyerId;
}
