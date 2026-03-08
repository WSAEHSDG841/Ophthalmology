package com.boai.ophthalmology.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 检查报告 VO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class ExamReportVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 报告ID
     */
    private Long reportId;

    /**
     * 报告编号
     */
    private String reportNo;

    /**
     * 申请单号
     */
    private String applicationNo;

    /**
     * 检查项目名称
     */
    private String itemName;

    /**
     * 检查项目价格
     */
    private BigDecimal price;

    /**
     * 检查技师姓名
     */
    private String technicianName;

    /**
     * 检查方法
     */
    private String examMethod;

    /**
     * 检查所见
     */
    private String examFindings;

    /**
     * 检查结论
     */
    private String conclusion;

    /**
     * 建议
     */
    private String suggestion;

    /**
     * 检查时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime examTime;

    /**
     * 缴费状态：0-未缴费，1-已缴费
     */
    private Integer paymentStatus;

}
