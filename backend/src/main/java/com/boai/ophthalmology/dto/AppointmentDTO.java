package com.boai.ophthalmology.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 预约挂号 DTO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class AppointmentDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 患者ID（前台挂号时使用）
     */
    private Long patientId;

    /**
     * 科室ID
     */
    @NotNull(message = "科室ID不能为空")
    private Long deptId;

    /**
     * 医生ID
     */
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;

    /**
     * 预约日期（格式：yyyy-MM-dd）
     */
    @NotBlank(message = "预约日期不能为空")
    private String appointmentDate;

    /**
     * 预约时段（如：09:00-09:30）
     */
    @NotBlank(message = "预约时段不能为空")
    private String appointmentTime;

    /**
     * 症状描述
     */
    private String symptomDesc;

}
