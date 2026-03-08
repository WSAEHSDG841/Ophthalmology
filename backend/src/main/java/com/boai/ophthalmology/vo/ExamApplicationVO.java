package com.boai.ophthalmology.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 检查申请 VO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class ExamApplicationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 检查申请ID
     */
    private Long applicationId;

    /**
     * 申请单号
     */
    private String applicationNo;

    /**
     * 预约号
     */
    private String appointmentNo;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 检查项目名称
     */
    private String examItemName;

    /**
     * 检查项目费用
     */
    private BigDecimal examFee;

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
     * 状态名称
     */
    private String statusName;

    /**
     * 缴费状态：0-未缴费，1-已缴费
     */
    private Integer paymentStatus;

    /**
     * 缴费状态名称
     */
    private String paymentStatusName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
