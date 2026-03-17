package com.pakistan.loan.model;

import java.security.Key;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PUserWallet {
    private String id;
    private String userId;
    private String type;
    private String account;
    private Integer sort;
    private String createTime;
    public PUserWallet(String id, String userId, String type, String account, int sort) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.account = account;
        this.sort = sort;
    }
}


