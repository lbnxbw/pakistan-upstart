package com.pakistan.loan.model;

import java.math.BigDecimal;
import java.math.BigInteger;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterQo {
    private String phone;
    private String email;
    private String password;
    private String passwordConfirm;
    private String phoneModel;
    private Integer appId;
    private String code;
    private String channel;
}
