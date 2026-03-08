package com.boai.ophthalmology.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 缴费记录实体类
 *
 * @author Boai
 * @since 2024
 */
@Data
@TableName("payment_record")
public class PaymentRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 缴费ID
     */
    @TableId(value = "payment_id", type = IdType.AUTO)
    private Long paymentId;

    /**
     * 缴费单号
     */
    private String paymentNo;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 缴费类型：1-挂号费，2-检查费，3-药费
     */
    private Integer paymentType;

    /**
     * 关联ID
     */
    private Long relatedId;

    /**
     * 缴费金额
     */
    private BigDecimal amount;

    /**
     * 支付方式：1-现金，2-支付宝，3-微信，4-银行卡
     */
    private Integer paymentMethod;

    /**
     * 支付状态：1-已支付，2-已退款
     */
    private Integer paymentStatus;

    /**
     * 操作员ID
     */
    private Long operatorId;

    /**
     * 缴费时间
     */
    private LocalDateTime paymentTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

}
