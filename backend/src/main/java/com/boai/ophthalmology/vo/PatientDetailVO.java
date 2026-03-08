package com.boai.ophthalmology.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 患者详情 VO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class PatientDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 性别：0-女，1-男
     */
    private Integer gender;

    /**
     * 性别名称
     */
    private String genderName;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 地址
     */
    private String address;

    /**
     * 注册时间
     */
    private LocalDateTime createTime;

}
