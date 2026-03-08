package com.boai.ophthalmology.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 药品实体类
 *
 * @author Boai
 * @since 2024
 */
@Data
@TableName("medicine")
public class Medicine implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 药品ID
     */
    @TableId(value = "medicine_id", type = IdType.AUTO)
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
     * 获取库存（别名方法，用于兼容）
     */
    public Integer getStock() {
        return this.stockQuantity;
    }

    /**
     * 设置库存（别名方法，用于兼容）
     */
    public void setStock(Integer stock) {
        this.stockQuantity = stock;
    }

    /**
     * 获取规格（别名方法，用于兼容）
     */
    public String getSpec() {
        return this.specification;
    }

}
