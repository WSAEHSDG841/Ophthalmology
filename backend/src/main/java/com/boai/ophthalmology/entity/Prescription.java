package com.boai.ophthalmology.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 处方实体类
 *
 * @author Boai
 * @since 2024
 */
@Data
@TableName("prescription")
public class Prescription implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 处方ID
     */
    @TableId(value = "prescription_id", type = IdType.AUTO)
    private Long prescriptionId;

    /**
     * 处方编号
     */
    private String prescriptionNo;

    /**
     * 预约ID
     */
    private Long appointmentId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 诊断
     */
    private String diagnosis;

    /**
     * 处方类型：1-西药，2-中药
     */
    private Integer prescriptionType;

    /**
     * 处方总金额
     */
    private BigDecimal totalAmount;

    /**
     * 用药注意事项
     */
    private String notes;

    /**
     * 处方状态：0-待缴费，1-待取药，2-已完成
     */
    private Integer status;

    /**
     * 缴费状态：0-未缴费，1-已缴费
     */
    private Integer paymentStatus;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

}
