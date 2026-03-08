package com.boai.ophthalmology.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约挂号实体类
 *
 * @author Boai
 * @since 2024
 */
@Data
@TableName("appointment")
public class Appointment implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 预约ID
     */
    @TableId(value = "appointment_id", type = IdType.AUTO)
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
     * 医生ID
     */
    private Long doctorId;

    /**
     * 科室ID
     */
    private Long deptId;

    /**
     * 预约日期
     */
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
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime registerTime;

    /**
     * 就诊时间
     */
    private LocalDateTime visitTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 缴费状态：0-未缴费，1-已缴费
     */
    private Integer paymentStatus;

}
