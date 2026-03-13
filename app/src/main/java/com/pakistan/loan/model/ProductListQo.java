package com.pakistan.loan.model;

import java.security.Key;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductListQo {
    private String id;
    private int limitAmount;
    private int keepPromises;
    private String createTime;
}
