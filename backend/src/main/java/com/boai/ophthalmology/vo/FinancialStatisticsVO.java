package com.boai.ophthalmology.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 财务统计视图对象
 *
 * @author Boai
 * @since 2024
 */
@Data
public class FinancialStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 总收入
     */
    private BigDecimal totalIncome;

    /**
     * 总支出
     */
    private BigDecimal totalExpense;

    /**
     * 净收益
     */
    private BigDecimal netProfit;

    /**
     * 挂号费收入
     */
    private BigDecimal registrationIncome;

    /**
     * 检查费收入
     */
    private BigDecimal examinationIncome;

    /**
     * 药费收入
     */
    private BigDecimal medicineIncome;

    /**
     * 药品采购支出
     */
    private BigDecimal medicinePurchaseExpense;

    /**
     * 收入趋势数据（日期 -> 金额）
     */
    private List<Map<String, Object>> incomeTrend;

    /**
     * 支出趋势数据（日期 -> 金额）
     */
    private List<Map<String, Object>> expenseTrend;

    /**
     * 收入分类统计
     */
    private List<Map<String, Object>> incomeByCategory;

    /**
     * 支出分类统计
     */
    private List<Map<String, Object>> expenseByCategory;

}
