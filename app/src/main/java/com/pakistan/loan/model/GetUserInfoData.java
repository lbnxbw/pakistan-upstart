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
public class  GetUserInfoData {
    private String id;
    private String email; // 邮箱
    private String avatar; // 头像
    private String password; // 密码
    private String phoneModel; // 手机类型
    private String phone; // 手机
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
    private List<String> easypaisa;
    private List<String> jazzcash;
    private List<String> gcash;
    private List<PUserWallet> easypaisaArr;
    private List<PUserWallet> jazzcashArr;
    private List<PUserWallet> gcashArr;
    private String whatsApp;
    private String contactName;
    private String contactPhone;
    private String contactName2;
    private String contactPhone2;
}