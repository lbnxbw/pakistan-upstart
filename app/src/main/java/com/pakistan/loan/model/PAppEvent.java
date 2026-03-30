package com.pakistan.loan.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PAppEvent {
    private String email;
    private String device;
    private String deviceSdk;
    private String eventName;
    private Integer eventCode;
    private String content;
}
