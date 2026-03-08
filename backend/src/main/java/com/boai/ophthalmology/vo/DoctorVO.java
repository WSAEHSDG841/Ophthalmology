package com.boai.ophthalmology.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 医生信息 VO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class DoctorVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 医生姓名
     */
    private String realName;

    /**
     * 所属科室ID
     */
    private Long deptId;

    /**
     * 科室名称
     */
    private String deptName;

    /**
     * 职称
     */
    private String title;

    /**
     * 专长描述
     */
    private String specialty;

    /**
     * 出诊时间
     */
    private String workSchedule;

    /**
     * 挂号费
     */
    private BigDecimal consultationFee;

    /**
     * 每日最大预约数
     */
    private Integer maxAppointments;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 性别：0-未知，1-男，2-女
     */
    private Integer gender;

}
