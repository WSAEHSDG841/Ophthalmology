package com.boai.ophthalmology.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 处方 DTO
 *
 * @author Boai
 * @since 2024
 */
@Data
public class PrescriptionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 预约ID
     */
    @NotNull(message = "预约ID不能为空")
    private Long appointmentId;

    /**
     * 患者ID
     */
    @NotNull(message = "患者ID不能为空")
    private Long patientId;

    /**
     * 诊断
     */
    @NotBlank(message = "诊断不能为空")
    private String diagnosis;

    /**
     * 处方类型：1-西药，2-中药
     */
    private Integer prescriptionType;

    /**
     * 用药注意事项
     */
    private String notes;

    /**
     * 处方明细列表
     */
    @NotEmpty(message = "处方明细不能为空")
    private List<PrescriptionDetailDTO> details;

    /**
     * 处方明细 DTO
     */
    @Data
    public static class PrescriptionDetailDTO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 药品ID
         */
        @NotNull(message = "药品ID不能为空")
        private Long medicineId;

        /**
         * 药品数量
         */
        @NotNull(message = "药品数量不能为空")
        private Integer quantity;

        /**
         * 用法用量
         */
        @NotBlank(message = "用法用量不能为空")
        private String dosage;

    }

}
