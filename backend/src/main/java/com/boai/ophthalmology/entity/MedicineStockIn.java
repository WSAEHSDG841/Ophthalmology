package com.boai.ophthalmology.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 药品入库记录实体类
 *
 * @author Boai
 * @since 2024
 */
@Data
@TableName("medicine_stock_in")
public class MedicineStockIn implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 入库ID
     */
    @TableId(value = "stock_in_id", type = IdType.AUTO)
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
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

}
