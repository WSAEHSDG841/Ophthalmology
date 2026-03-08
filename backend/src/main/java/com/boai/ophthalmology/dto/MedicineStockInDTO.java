package com.boai.ophthalmology.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 药品入库数据传输对象
 *
 * @author Boai
 * @since 2024
 */
@Data
public class MedicineStockInDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 药品ID
     */
    @NotNull(message = "药品ID不能为空")
    private Long medicineId;

    /**
     * 入库数量
     */
    @NotNull(message = "入库数量不能为空")
    @Positive(message = "入库数量必须大于0")
    private Integer quantity;

    /**
     * 入库单价
     */
    @NotNull(message = "入库单价不能为空")
    @Positive(message = "入库单价必须大于0")
    private BigDecimal unitPrice;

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
     * 备注
     */
    private String remark;

}
