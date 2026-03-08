package com.boai.ophthalmology.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 药品入库记录视图对象
 *
 * @author Boai
 * @since 2024
 */
@Data
public class MedicineStockInVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 入库ID
     */
    private Long stockInId;

    /**
     * 入库单号
     */
    private String stockInNo;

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
     * 规格
     */
    private String specification;

    /**
     * 单位
     */
    private String unit;

    /**
     * 入库数量
     */
    private Integer quantity;

    /**
     * 入库单价
     */
    private BigDecimal unitPrice;

    /**
     * 入库总额
     */
    private BigDecimal totalAmount;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 生产日期
     */
    private LocalDate productionDate;

    /**
     * 有效期至
     */
    private LocalDate expiryDate;

    /**
     * 操作员ID
     */
    private Long operatorId;

    /**
     * 操作员姓名
     */
    private String operatorName;

    /**
     * 入库时间
     */
    private LocalDateTime stockInTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
