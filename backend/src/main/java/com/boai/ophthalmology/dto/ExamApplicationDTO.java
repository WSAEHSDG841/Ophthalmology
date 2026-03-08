package com.boai.ophthalmology.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 检查申请 DTO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class ExamApplicationDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 预约ID
     */
    @NotNull(message = "预约ID不能为空")
    private Long appointmentId;

    /**
     * 患者ID
     */
    @NotNull(message = "患者ID不能为空")
    private Long patientId;

    /**
     * 检查项目ID
     */
    @NotNull(message = "检查项目ID不能为空")
    private Long examItemId;

    /**
     * 临床诊断
     */
    @NotBlank(message = "临床诊断不能为空")
    private String clinicalDiagnosis;

    /**
     * 检查目的
     */
    @NotBlank(message = "检查目的不能为空")
    private String examPurpose;

}
