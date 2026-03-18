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
public class getDeviceInfoQo {
    private String customerDeviceTag;
    private String customerDeviceImei;
    private String customerDeviceModel;
    private Boolean isControlled;
}
