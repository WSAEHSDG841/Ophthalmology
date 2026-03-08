package com.boai.ophthalmology.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.entity.MedicalRecord;
import com.boai.ophthalmology.service.PatientService;
import com.boai.ophthalmology.vo.PatientVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 患者管理 Controller
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/patient")
public class PatientController {

    @Autowired
    private PatientService patientService;

    /**
     * 分页查询患者列表
     *
     * @param current 当前页
     * @param size    每页大小
     * @param keyword 关键词（姓名、用户名、手机号）
     * @param status  状态
     * @return 患者列表
     */
    @GetMapping("/page")
    public Result<Page<PatientVO>> getPatientPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<PatientVO> page = patientService.getPatientPage(current, size, keyword, status);
        return Result.success(page);
    }

    /**
     * 根据ID查询患者详情
     *
     * @param patientId 患者ID
     * @return 患者详情
     */
    @GetMapping("/{patientId}")
    public Result<PatientVO> getPatientById(@PathVariable Long patientId) {
        PatientVO patient = patientService.getPatientById(patientId);
        return Result.success(patient);
    }

    /**
     * 查询患者的诊疗记录
     *
     * @param patientId 患者ID
     * @param current   当前页
     * @param size      每页大小
     * @return 诊疗记录列表
     */
    @GetMapping("/{patientId}/medical-records")
    public Result<Page<MedicalRecord>> getPatientMedicalRecords(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<MedicalRecord> page = patientService.getPatientMedicalRecords(patientId, current, size);
        return Result.success(page);
    }

    /**
     * 删除诊疗记录
     *
     * @param recordId 记录ID
     * @return 操作结果
     */
    @DeleteMapping("/medical-record/{recordId}")
    public Result<Void> deleteMedicalRecord(@PathVariable Long recordId) {
        patientService.deleteMedicalRecord(recordId);
        return Result.success("删除成功");
    }

}
