package com.pakistan.loan.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class retrievePasswordQo {
    private String email;
    private String password;
    private String passwordConfirm;
    private String code;
}
