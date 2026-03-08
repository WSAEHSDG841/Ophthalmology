package com.boai.ophthalmology.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.entity.MedicalRecord;
import com.boai.ophthalmology.mapper.*;
import com.boai.ophthalmology.vo.ExamReportVO;
import com.boai.ophthalmology.vo.MedicalRecordVO;
import com.boai.ophthalmology.vo.PrescriptionVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 诊疗记录控制器
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/medical-record")
public class MedicalRecordController {

    @Autowired
    private MedicalRecordMapper medicalRecordMapper;

    @Autowired
    private ExamApplicationMapper examApplicationMapper;

    @Autowired
    private PrescriptionMapper prescriptionMapper;

    @Autowired
    private ExamReportMapper examReportMapper;

    @Autowired
    private AppointmentMapper appointmentMapper;

    /**
     * 查询我的病历列表
     *
     * @param request 请求对象
     * @return 病历列表
     */
    @GetMapping("/my")
    public Result<List<MedicalRecordVO>> getMyMedicalRecords(HttpServletRequest request) {
        Long patientId = (Long) request.getAttribute("userId");

        List<MedicalRecordVO> voList = medicalRecordMapper.selectMedicalRecordsByPatientId(patientId);

        return Result.success(voList);
    }

    /**
     * 查询我的检查报告列表
     *
     * @param request 请求对象
     * @return 检查报告列表
     */
    @GetMapping("/exam-reports")
    public Result<List<ExamReportVO>> getMyExamReports(HttpServletRequest request) {
        Long patientId = (Long) request.getAttribute("userId");

        // 查询该患者的所有检查申请
        List<ExamReportVO> reports = examApplicationMapper.selectApplicationListByPatientId(patientId)
                .stream()
                .filter(app -> app.getStatus() == 3) // 只返回已完成的检查
                .map(app -> {
                    ExamReportVO vo = new ExamReportVO();
                    vo.setApplicationNo(app.getApplicationNo());
                    vo.setItemName(app.getExamItemName());
                    vo.setPrice(app.getExamFee());

                    // 查询检查报告详情
                    LambdaQueryWrapper<com.boai.ophthalmology.entity.ExamReport> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(com.boai.ophthalmology.entity.ExamReport::getApplicationId, app.getApplicationId());
                    com.boai.ophthalmology.entity.ExamReport report = examReportMapper.selectOne(wrapper);
                    if (report != null) {
                        vo.setReportNo(report.getReportNo());
                        vo.setExamMethod(report.getExamMethod());
                        vo.setExamFindings(report.getExamFindings());
                        vo.setConclusion(report.getConclusion());
                        vo.setSuggestion(report.getSuggestion());
                        vo.setExamTime(report.getExamTime());
                    }

                    return vo;
                }).collect(Collectors.toList());

        return Result.success(reports);
    }

    /**
     * 查询我的处方列表
     *
     * @param request 请求对象
     * @return 处方列表
     */
    @GetMapping("/prescriptions")
    public Result<List<PrescriptionVO>> getMyPrescriptions(HttpServletRequest request) {
        Long patientId = (Long) request.getAttribute("userId");

        // 查询该患者的所有处方
        List<PrescriptionVO> list = prescriptionMapper.selectPrescriptionListByPatientId(patientId);

        return Result.success(list);
    }

}
