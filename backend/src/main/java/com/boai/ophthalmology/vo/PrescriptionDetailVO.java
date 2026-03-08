package com.boai.ophthalmology.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 处方明细 VO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class PrescriptionDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    private Long detailId;

    /**
     * 药品名称
     */
    private String medicineName;

    /**
     * 规格
     */
    private String specification;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 获取规格（别名方法，用于兼容）
     */
    public String getMedicineSpec() {
        return this.specification;
    }

    /**
     * 设置规格（别名方法，用于兼容）
     */
    public void setMedicineSpec(String medicineSpec) {
        this.specification = medicineSpec;
    }

    /**
     * 获取小计（别名方法，用于兼容）
     */
    public BigDecimal getSubtotal() {
        return this.totalPrice;
    }

    /**
     * 设置小计（别名方法，用于兼容）
     */
    public void setSubtotal(BigDecimal subtotal) {
        this.totalPrice = subtotal;
    }

    /**
     * 单位
     */
    private String unit;

    /**
     * 用法用量
     */
    private String dosage;

    /**
     * 用药频率
     */
    private String frequency;

    /**
     * 用药时长
     */
    private String duration;

    /**
     * 用药注意事项
     */
    private String notes;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 小计
     */
    private BigDecimal totalPrice;

}
