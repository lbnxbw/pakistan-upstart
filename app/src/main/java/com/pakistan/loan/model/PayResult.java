package com.pakistan.loan.model;

import lombok.Data;

@Data
public class PayResult<T> {
    private Boolean success;
    private Integer code;
    private String message;
    private T data;
}