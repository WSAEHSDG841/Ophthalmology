package com.boai.ophthalmology.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 缴费记录 VO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class PaymentRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 缴费ID
     */
    private Long paymentId;

    /**
     * 缴费单号
     */
    private String paymentNo;

    /**
     * 缴费类型：1-挂号费，2-检查费，3-药费
     */
    private Integer paymentType;

    /**
     * 缴费类型名称
     */
    private String paymentTypeName;

    /**
     * 关联ID（预约ID/检查申请ID/处方ID）
     */
    private Long relatedId;

    /**
     * 关联单号
     */
    private String relatedNo;

    /**
     * 缴费金额
     */
    private BigDecimal amount;

    /**
     * 支付方式：1-现金，2-支付宝，3-微信，4-银行卡
     */
    private Integer paymentMethod;

    /**
     * 支付方式名称
     */
    private String paymentMethodName;

    /**
     * 支付状态：1-已支付，2-已退款
     */
    private Integer paymentStatus;

    /**
     * 缴费时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentTime;

}
