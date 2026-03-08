package com.pakistan.loan.api;

import lombok.Data;

@Data
public class ResultData<T> {
    private Integer code;
    private String msg;
    private T data;
}
