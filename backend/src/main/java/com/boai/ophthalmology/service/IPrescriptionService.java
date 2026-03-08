package com.boai.ophthalmology.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.boai.ophthalmology.dto.PrescriptionDTO;
import com.boai.ophthalmology.entity.Prescription;
import com.boai.ophthalmology.vo.PrescriptionVO;

/**
 * 处方 Service
 *
 * @author Boai
 * @since 2024
 */
public interface IPrescriptionService extends IService<Prescription> {

    /**
     * 创建处方
     *
     * @param dto      处方DTO
     * @param doctorId 医生ID
     * @return 处方详情
     */
    PrescriptionVO createPrescription(PrescriptionDTO dto, Long doctorId);

    /**
     * 查询已缴费待取药的处方列表
     *
     * @return 处方列表
     */
    java.util.List<PrescriptionVO> getPendingDispensePrescriptions();

    /**
     * 发药
     *
     * @param prescriptionId 处方ID
     */
    void dispensePrescription(Long prescriptionId);

}
