package com.boai.ophthalmology.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 医生信息实体类
 *
 * @author Boai
 * @since 2024
 */
@Data
@TableName("doctor_info")
public class DoctorInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 医生ID（关联user_id）
     */
    @TableId(value = "doctor_id", type = IdType.INPUT)
    private Long doctorId;

    /**
     * 所属科室ID
     */
    private Long deptId;

    /**
     * 职称
     */
    private String title;

    /**
     * 专长描述
     */
    private String specialty;

    /**
     * 出诊时间（JSON格式）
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
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

}
