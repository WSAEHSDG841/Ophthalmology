package com.boai.ophthalmology.common.result;

import lombok.Getter;

/**
 * 状态码枚举
 *
 * @author Boai
 * @since 2024
 */
@Getter
public enum ResultCode {

    /**
     * 成功
     */
    SUCCESS(200, "操作成功"),

    /**
     * 失败
     */
    ERROR(500, "操作失败"),

    /**
     * 参数错误
     */
    PARAM_ERROR(400, "参数错误"),

    /**
     * 未授权
     */
    UNAUTHORIZED(401, "未授权，请先登录"),

    /**
     * 禁止访问
     */
    FORBIDDEN(403, "禁止访问"),

    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),

    /**
     * 用户名或密码错误
     */
    LOGIN_ERROR(1001, "用户名或密码错误"),

    /**
     * 用户已存在
     */
    USER_EXIST(1002, "用户已存在"),

    /**
     * 用户不存在
     */
    USER_NOT_EXIST(1003, "用户不存在"),

    /**
     * 用户已被禁用
     */
    USER_DISABLED(1004, "用户已被禁用"),

    /**
     * Token无效
     */
    TOKEN_INVALID(1005, "Token无效"),

    /**
     * Token过期
     */
    TOKEN_EXPIRED(1006, "Token已过期"),

    /**
     * 预约时段已满
     */
    APPOINTMENT_FULL(2001, "该时段预约已满"),

    /**
     * 预约已存在
     */
    APPOINTMENT_EXIST(2002, "您已预约该时段"),

    /**
     * 库存不足
     */
    STOCK_INSUFFICIENT(3001, "库存不足"),

    /**
     * 数据已存在
     */
    DATA_EXIST(4001, "数据已存在"),

    /**
     * 数据不存在
     */
    DATA_NOT_EXIST(4002, "数据不存在");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

}
