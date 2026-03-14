package com.pakistan.loan.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceAnOrderQo {
    private String productId;
    private String channelId;
    private String channelText;
    private String device;
    private String deviceNo;
    private String orderNo;
}
