package com.boai.ophthalmology.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户实体类
 *
 * @author Boai
 * @since 2024
 */
@Data
@TableName("sys_user")
public class SysUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableId(value = "user_id", type = IdType.AUTO)
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码（加密存储）
     */
    private String password;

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
    private LocalDate birthDate;

    /**
     * 角色类型：1-患者，2-医生，3-检查技师，4-前台，5-院长
     */
    private Integer roleType;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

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
     * 地址
     */
    private String address;

    /**
     * 获取角色（别名方法，用于兼容）
     */
    public Integer getRole() {
        return this.roleType;
    }

    /**
     * 设置角色（别名方法，用于兼容）
     */
    public void setRole(Integer role) {
        this.roleType = role;
    }

    /**
     * 计算年龄
     */
    public Integer getAge() {
        if (this.birthDate == null) {
            return null;
        }
        return LocalDate.now().getYear() - this.birthDate.getYear();
    }

}
