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
public class SaveIDCardInfoQo {
    //三张照片
    private String idCardFront;
    private String idCardReverse;
    private String idCardHandheld;
    // 个人信息
    private String realName;
    private String cnic;
    private Integer cnicCopy;
    private String whatsApp;
    private String walletAccount;
    private List<String> easypaisa;
    private String sex;
    private List<String> jazzcash;
    private List<PUserWallet> easypaisaArr;
    private List<PUserWallet> jazzcashArr;
    // 紧急联系人
    private String contactName;
    private String contactPhone;
    private String contactName2;
    private String contactPhone2;
    private String residentialAddress;
    private String workAddress;
    private String workProof;
    // 身份证信息
    private String ocrCardType; //'卡类型',
    private String ocrCnic; // '身份证号',
    private String ocrName; // '名字',
    private String ocrNameUrdu; // '名字',
    private String ocrFatherName; // '父亲名字',
    private String ocrBirthday; // '出生日期',
    private String ocrGerder; // '性别',
    private String ocrActivationDate; //激活日期',
    private String ocrExpiryDate; //有效日期',
    private String ocrCountry; // '国家',
    private Float ocrScore; // 活体识别 相识度
    private String ocrCurrentAddress; // 当前居住地址
    private String ocrPermanentAddress; // 永久地址
}