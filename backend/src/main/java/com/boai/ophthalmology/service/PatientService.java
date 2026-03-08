package com.boai.ophthalmology.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.entity.MedicalRecord;
import com.boai.ophthalmology.vo.PatientVO;

/**
 * 患者管理 Service
 *
 * @author Boai
 * @since 2024
 */
public interface PatientService {

    /**
     * 分页查询患者列表
     *
     * @param current 当前页
     * @param size    每页大小
     * @param keyword 关键词（姓名、用户名、手机号）
     * @param status  状态
     * @return 患者列表
     */
    Page<PatientVO> getPatientPage(Integer current, Integer size, String keyword, Integer status);

    /**
     * 根据ID查询患者详情
     *
     * @param patientId 患者ID
     * @return 患者详情
     */
    PatientVO getPatientById(Long patientId);

    /**
     * 查询患者的诊疗记录
     *
     * @param patientId 患者ID
     * @param current   当前页
     * @param size      每页大小
     * @return 诊疗记录列表
     */
    Page<MedicalRecord> getPatientMedicalRecords(Long patientId, Integer current, Integer size);

    /**
     * 删除诊疗记录
     *
     * @param recordId 记录ID
     */
    void deleteMedicalRecord(Long recordId);

}
