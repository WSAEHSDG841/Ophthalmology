package com.boai.ophthalmology.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 检查报告 DTO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class ExamReportDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 检查申请ID
     */
    @NotNull(message = "检查申请ID不能为空")
    private Long applicationId;

    /**
     * 检查所见
     */
    @NotBlank(message = "检查所见不能为空")
    private String examFindings;

    /**
     * 检查结论
     */
    @NotBlank(message = "检查结论不能为空")
    private String conclusion;

}
