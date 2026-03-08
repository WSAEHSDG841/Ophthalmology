package com.boai.ophthalmology.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 检查报告实体类
 *
 * @author Boai
 * @since 2024
 */
@Data
@TableName("exam_report")
public class ExamReport implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 报告ID
     */
    @TableId(value = "report_id", type = IdType.AUTO)
    private Long reportId;

    /**
     * 报告编号
     */
    private String reportNo;

    /**
     * 检查申请ID
     */
    private Long applicationId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 检查项目ID
     */
    private Long examItemId;

    /**
     * 检查技师ID
     */
    private Long technicianId;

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
    private LocalDateTime examTime;

    /**
     * 报告状态：0-草稿，1-已提交
     */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

}
