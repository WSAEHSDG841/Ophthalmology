package com.boai.ophthalmology.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 病历 VO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class MedicalRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 病历ID
     */
    private Long recordId;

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
     * 科室名称
     */
    private String deptName;

    /**
     * 主诉
     */
    private String chiefComplaint;

    /**
     * 现病史
     */
    private String presentIllness;

    /**
     * 体格检查
     */
    private String physicalExam;

    /**
     * 诊断结果
     */
    private String diagnosis;

    /**
     * 治疗方案
     */
    private String treatmentPlan;

    /**
     * 医嘱
     */
    private String doctorAdvice;

    /**
     * 就诊时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime visitTime;

}
