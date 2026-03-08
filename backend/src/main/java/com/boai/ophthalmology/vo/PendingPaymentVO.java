package com.boai.ophthalmology.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 待缴费项目 VO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class PendingPaymentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 项目ID
     */
    private Long itemId;

    /**
     * 项目类型：1-挂号费，2-检查费，3-药费
     */
    private Integer itemType;

    /**
     * 项目类型名称
     */
    private String itemTypeName;

    /**
     * 项目名称
     */
    private String itemName;

    /**
     * 项目描述
     */
    private String itemDesc;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 关联单号
     */
    private String relatedNo;

}
