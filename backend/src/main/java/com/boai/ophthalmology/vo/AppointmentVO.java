package com.boai.ophthalmology.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约挂号 VO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class AppointmentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 预约ID
     */
    private Long appointmentId;

    /**
     * 预约号
     */
    private String appointmentNo;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 科室ID
     */
    private Long deptId;

    /**
     * 科室名称
     */
    private String deptName;

    /**
     * 预约日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate appointmentDate;

    /**
     * 预约时段
     */
    private String appointmentTime;

    /**
     * 症状描述
     */
    private String symptomDesc;

    /**
     * 预约类型：1-在线预约，2-现场挂号
     */
    private Integer appointmentType;

    /**
     * 状态：1-待就诊，2-已就诊，3-已取消，4-已过期
     */
    private Integer status;

    /**
     * 挂号时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime registerTime;

    /**
     * 就诊时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime visitTime;

    /**
     * 是否已开具检查
     */
    private Boolean hasExam;

    /**
     * 是否已开具处方
     */
    private Boolean hasPrescription;

}
