package com.boai.ophthalmology.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.entity.*;
import com.boai.ophthalmology.mapper.AppointmentMapper;
import com.boai.ophthalmology.mapper.ExamApplicationMapper;
import com.boai.ophthalmology.mapper.MedicalRecordMapper;
import com.boai.ophthalmology.mapper.PrescriptionMapper;
import com.boai.ophthalmology.service.SysUserService;
import com.boai.ophthalmology.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 医生端控制器
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/doctor")
public class DoctorController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private ExamApplicationMapper examApplicationMapper;

    @Autowired
    private PrescriptionMapper prescriptionMapper;

    @Autowired
    private MedicalRecordMapper medicalRecordMapper;

    /**
     * 获取我的预约患者列表
     *
     * @param userId 医生ID
     * @return 预约列表
     */
    @GetMapping("/appointments")
    public Result<List<AppointmentVO>> getMyAppointments(@RequestAttribute Long userId) {
        List<AppointmentVO> list = appointmentMapper.selectAppointmentsByDoctorId(userId);

        // 查询每个预约是否已开具检查和处方
        for (AppointmentVO vo : list) {
            // 检查是否已开具检查
            LambdaQueryWrapper<ExamApplication> examWrapper = new LambdaQueryWrapper<>();
            examWrapper.eq(ExamApplication::getAppointmentId, vo.getAppointmentId());
            vo.setHasExam(examApplicationMapper.selectCount(examWrapper) > 0);

            // 检查是否已开具处方
            LambdaQueryWrapper<Prescription> prescriptionWrapper = new LambdaQueryWrapper<>();
            prescriptionWrapper.eq(Prescription::getAppointmentId, vo.getAppointmentId());
            vo.setHasPrescription(prescriptionMapper.selectCount(prescriptionWrapper) > 0);
        }

        return Result.success(list);
    }

    /**
     * 根据姓名或预约号搜索患者
     *
     * @param keyword 关键词（姓名或预约号）
     * @return 患者列表
     */
    @GetMapping("/patients/search")
    public Result<List<PatientDetailVO>> searchPatients(@RequestParam String keyword) {
        // 先尝试按预约号查询
        LambdaQueryWrapper<Appointment> appointmentWrapper = new LambdaQueryWrapper<>();
        appointmentWrapper.eq(Appointment::getAppointmentNo, keyword);
        Appointment appointment = appointmentMapper.selectOne(appointmentWrapper);

        if (appointment != null) {
            // 找到预约，返回该患者信息
            SysUser patient = sysUserService.getById(appointment.getPatientId());
            PatientDetailVO vo = convertToPatientDetailVO(patient);
            List<PatientDetailVO> singleList = new ArrayList<>();
            singleList.add(vo);
            return Result.success(singleList);
        }

        // 按姓名模糊查询
        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(SysUser::getRole, 1) // 角色为患者
                .like(SysUser::getRealName, keyword);
        List<SysUser> patients = sysUserService.list(userWrapper);

        List<PatientDetailVO> voList = patients.stream()
                .map(this::convertToPatientDetailVO)
                .collect(Collectors.toList());

        return Result.success(voList);
    }

    /**
     * 获取患者的预约记录
     *
     * @param patientId 患者ID
     * @return 预约记录列表
     */
    @GetMapping("/patients/{patientId}/appointments")
    public Result<List<AppointmentVO>> getPatientAppointments(@PathVariable Long patientId) {
        List<AppointmentVO> list = appointmentMapper.selectAppointmentsByPatientId(patientId);
        return Result.success(list);
    }

    /**
     * 获取患者的检查申请记录
     *
     * @param patientId 患者ID
     * @return 检查申请列表
     */
    @GetMapping("/patients/{patientId}/exam-applications")
    public Result<List<ExamApplicationVO>> getPatientExamApplications(@PathVariable Long patientId) {
        List<ExamApplicationVO> list = examApplicationMapper.selectApplicationListByPatientId(patientId);
        return Result.success(list);
    }

    /**
     * 获取患者的处方记录
     *
     * @param patientId 患者ID
     * @return 处方列表
     */
    @GetMapping("/patients/{patientId}/prescriptions")
    public Result<List<PrescriptionVO>> getPatientPrescriptions(@PathVariable Long patientId) {
        List<PrescriptionVO> list = prescriptionMapper.selectPrescriptionListByPatientId(patientId);
        return Result.success(list);
    }

    /**
     * 创建病历
     *
     * @param record 病历信息
     * @param userId 医生ID
     * @return 操作结果
     */
    @PostMapping("/medical-record")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> createMedicalRecord(@RequestBody MedicalRecord record, @RequestAttribute Long userId) {
        // 查询预约信息
        Appointment appointment = appointmentMapper.selectById(record.getAppointmentId());
        if (appointment == null) {
            return Result.error("预约不存在");
        }

        // 设置病历信息
        record.setPatientId(appointment.getPatientId());
        record.setDoctorId(userId);
        record.setDeptId(appointment.getDeptId());
        record.setVisitTime(LocalDateTime.now());

        // 保存病历
        medicalRecordMapper.insert(record);

        // 更新预约状态为已就诊
        appointment.setStatus(2);
        appointment.setVisitTime(LocalDateTime.now());
        appointmentMapper.updateById(appointment);

        return Result.success("病历创建成功");
    }

    /**
     * 转换为患者详情VO
     */
    private PatientDetailVO convertToPatientDetailVO(SysUser user) {
        PatientDetailVO vo = new PatientDetailVO();
        BeanUtils.copyProperties(user, vo);
        vo.setPatientId(user.getUserId());
        vo.setGenderName(user.getGender() == 1 ? "男" : "女");
        return vo;
    }

}
