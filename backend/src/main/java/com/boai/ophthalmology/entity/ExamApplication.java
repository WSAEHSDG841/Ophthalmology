package com.boai.ophthalmology.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 检查申请实体类
 *
 * @author Boai
 * @since 2024
 */
@Data
@TableName("exam_application")
public class ExamApplication implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 检查申请ID
     */
    @TableId(value = "application_id", type = IdType.AUTO)
    private Long applicationId;

    /**
     * 申请单号
     */
    private String applicationNo;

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
     * 检查项目ID
     */
    private Long examItemId;

    /**
     * 临床诊断
     */
    private String clinicalDiagnosis;

    /**
     * 检查目的
     */
    private String examPurpose;

    /**
     * 申请状态：0-待缴费，1-待检查，2-检查中，3-已完成
     */
    private Integer status;

    /**
     * 缴费状态：0-未缴费，1-已缴费
     */
    private Integer paymentStatus;

    /**
     * 检查报告ID
     */
    private Long reportId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

}
