package com.boai.ophthalmology.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 员工信息 DTO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class EmployeeDTO {

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 密码（新增时必填）
     */
    private String password;

    /**
     * 真实姓名
     */
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String phone;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 性别：0-未知，1-男，2-女
     */
    private Integer gender;

    /**
     * 出生日期
     */
    private LocalDate birthDate;

    /**
     * 地址
     */
    private String address;

    /**
     * 角色类型：1-患者，2-医生，3-检查技师，4-前台，5-院长
     */
    @NotNull(message = "角色类型不能为空")
    private Integer roleType;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    // ========== 医生专属字段 ==========

    /**
     * 所属科室ID（医生必填）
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
    private java.math.BigDecimal consultationFee;

    /**
     * 每日最大预约数
     */
    private Integer maxAppointments;

}
