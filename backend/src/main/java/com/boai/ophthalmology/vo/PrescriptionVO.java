package com.boai.ophthalmology.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 处方 VO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class PrescriptionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 处方ID
     */
    private Long prescriptionId;

    /**
     * 处方编号
     */
    private String prescriptionNo;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 诊断结果
     */
    private String diagnosis;

    /**
     * 处方类型：1-西药，2-中药
     */
    private Integer prescriptionType;

    /**
     * 状态：1-待缴费，2-已缴费待取药，3-已取药
     */
    private Integer status;

    /**
     * 缴费状态：0-未缴费，1-已缴费
     */
    private Integer paymentStatus;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 处方明细列表
     */
    private List<PrescriptionDetailVO> details;

}
