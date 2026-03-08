package com.boai.ophthalmology.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 处方明细实体类
 *
 * @author Boai
 * @since 2024
 */
@Data
@TableName("prescription_detail")
public class PrescriptionDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    @TableId(value = "detail_id", type = IdType.AUTO)
    private Long detailId;

    /**
     * 处方ID
     */
    private Long prescriptionId;

    /**
     * 药品ID
     */
    private Long medicineId;

    /**
     * 药品数量
     */
    private Integer quantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 小计金额
     */
    private BigDecimal totalPrice;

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

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

}
