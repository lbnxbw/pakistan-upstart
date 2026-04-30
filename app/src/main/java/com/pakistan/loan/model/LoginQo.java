package com.pakistan.loan.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginQo {
    private String email;
    private String password;
    private String registrationId;
    private Integer appId;
    private String phoneModel;
}
