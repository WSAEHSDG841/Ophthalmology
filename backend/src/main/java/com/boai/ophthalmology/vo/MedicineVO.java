package com.boai.ophthalmology.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 药品视图对象
 *
 * @author Boai
 * @since 2024
 */
@Data
public class MedicineVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 药品ID
     */
    private Long medicineId;

    /**
     * 药品编码
     */
    private String medicineCode;

    /**
     * 药品名称
     */
    private String medicineName;

    /**
     * 药品类型
     */
    private String medicineType;

    /**
     * 规格
     */
    private String specification;

    /**
     * 单位
     */
    private String unit;

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 库存数量
     */
    private Integer stockQuantity;

    /**
     * 预警数量
     */
    private Integer warningQuantity;

    /**
     * 生产厂家
     */
    private String manufacturer;

    /**
     * 状态：0-停用，1-启用
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 库存状态：正常、预警、缺货
     */
    private String stockStatus;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 获取状态名称
     */
    public String getStatusName() {
        if (status == null) {
            return "未知";
        }
        return status == 1 ? "启用" : "停用";
    }

    /**
     * 获取库存状态
     */
    public String getStockStatus() {
        if (stockQuantity == null || warningQuantity == null) {
            return "未知";
        }
        if (stockQuantity <= 0) {
            return "缺货";
        } else if (stockQuantity <= warningQuantity) {
            return "预警";
        } else {
            return "正常";
        }
    }

}
