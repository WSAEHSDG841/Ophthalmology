package com.boai.ophthalmology.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 员工信息 VO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class EmployeeVO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号
     */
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
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    /**
     * 地址
     */
    private String address;

    /**
     * 角色类型：1-患者，2-医生，3-检查技师，4-前台，5-院长
     */
    private Integer roleType;

    /**
     * 角色名称
     */
    private String roleTypeName;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    // ========== 医生专属字段 ==========

    /**
     * 所属科室ID
     */
    private Long deptId;

    /**
     * 所属科室名称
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

    /**
     * 获取角色名称
     */
    public String getRoleTypeName() {
        if (roleType == null) {
            return "";
        }
        switch (roleType) {
            case 1:
                return "患者";
            case 2:
                return "医生";
            case 3:
                return "检查技师";
            case 4:
                return "前台";
            case 5:
                return "院长";
            default:
                return "未知";
        }
    }

    /**
     * 获取状态名称
     */
    public String getStatusName() {
        if (status == null) {
            return "";
        }
        return status == 1 ? "启用" : "禁用";
    }

}
