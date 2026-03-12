package com.pakistan.loan.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class  GetUserInfoData {
    private String id;
    private String email; // 邮箱
    private String avatar; // 头像
    private String password; // 密码
    private String phoneModel; // 手机类型
    private Integer appId;
    private Integer status;
    private String ip;
    private String userId;
    private String realName; // 昵称
    private String idCardFront; // 身份证1
    private String idCardReverse; // 身份证2
    private String idCardHandheld; // 身份证3
    private String cnic; // 身份证
    private String walletAccount; // 钱包账户
}