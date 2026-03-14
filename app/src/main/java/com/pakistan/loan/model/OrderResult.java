package com.pakistan.loan.model;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class OrderResult {
    /**
     * 账单id
     */
    private String id;

    /**
     * 用户id
     */
    private String userId;

    /**
     * 产品id
     */
    private String productId;

    /**
     * 产品期数id
     */
    private String productTermId;

    /**
     * 贷款金额
     */
    private BigDecimal loanAmount;

    /**
     * 放款金额
     */
    private BigDecimal paymentAmount;

    /**
     * 利息金额
     */
    private BigDecimal interest;

    /**
     * 税收
     */
    private BigDecimal tax;

    /**
     * 还款金额
     */
    private BigDecimal settlementAmount;

    /**
     * 贷款账户
     */
    private String loanAccount;

    /**
     * 状态
     0打款审核中
     1条件不符 打款失败
     2支付通道打款中
     3支付通道打款失败
     4借贷中
     5守约还款
     6提前还款
     7客服手动还款
     8逾期pin码还款
     9逾期还款
     */
    private Integer status;

    /**
     * 通道id
     */
    private String channelId;

    /**
     * 订单错误描述
     */
    private String errorMsg;

    /**
     * 放款通道
     */
    private String channelText;

    /**
     * 放款单号
     */
    private String paymentOrderNo;

    /**
     * 还款单号
     */
    private String settlementOrderNo;

    /**
     * 质押设备
     */
    private String device;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 名字
     */
    private String name;

    /**
     * 身份证号
     */
    private String idCardNumber;

    /**
     * 逾期天数
     */
    private Integer overdueDay;

    /**
     * 逾期时间
     */
    private Date overdueTime;

    private Date createTime;

    /**
     * 放款时间
     */
    private Date paymentTime;

    /**
     * 还款时间
     */
    private Date settlementTime;
}
