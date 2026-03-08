package com.boai.ophthalmology.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.boai.ophthalmology.entity.Prescription;
import com.boai.ophthalmology.vo.PrescriptionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 处方 Mapper
 *
 * @author Boai
 * @since 2024
 */
@Mapper
public interface PrescriptionMapper extends BaseMapper<Prescription> {

    /**
     * 查询患者的处方列表（带明细）
     *
     * @param patientId 患者ID
     * @return 处方列表
     */
    List<PrescriptionVO> selectPrescriptionListByPatientId(@Param("patientId") Long patientId);

    /**
     * 根据ID查询处方详情（带明细）
     *
     * @param prescriptionId 处方ID
     * @return 处方详情
     */
    PrescriptionVO selectPrescriptionById(@Param("prescriptionId") Long prescriptionId);

    /**
     * 查询已缴费待取药的处方列表
     *
     * @return 处方列表
     */
    List<PrescriptionVO> selectPendingDispensePrescriptions();

}
