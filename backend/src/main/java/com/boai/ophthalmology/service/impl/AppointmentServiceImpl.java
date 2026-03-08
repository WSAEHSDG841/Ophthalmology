package com.boai.ophthalmology.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.boai.ophthalmology.common.exception.BusinessException;
import com.boai.ophthalmology.common.result.ResultCode;
import com.boai.ophthalmology.dto.AppointmentDTO;
import com.boai.ophthalmology.entity.Appointment;
import com.boai.ophthalmology.mapper.AppointmentMapper;
import com.boai.ophthalmology.service.AppointmentService;
import com.boai.ophthalmology.vo.AppointmentVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 预约挂号 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Service
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment> implements AppointmentService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppointmentVO createAppointment(AppointmentDTO appointmentDTO, Long patientId) {
        // 1. 解析预约日期
        LocalDate appointmentDate = LocalDate.parse(appointmentDTO.getAppointmentDate(), DateTimeFormatter.ISO_DATE);

        // 2. 检查是否已经预约过该时段
        QueryWrapper<Appointment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("patient_id", patientId)
                .eq("doctor_id", appointmentDTO.getDoctorId())
                .eq("appointment_date", appointmentDate)
                .eq("appointment_time", appointmentDTO.getAppointmentTime())
                .in("status", 1, 2); // 待就诊或已就诊

        if (this.count(queryWrapper) > 0) {
            throw new BusinessException(ResultCode.APPOINTMENT_EXIST);
        }

        // 3. 检查该时段是否已满（简化版，实际应该检查医生的最大预约数）
        QueryWrapper<Appointment> countWrapper = new QueryWrapper<>();
        countWrapper.eq("doctor_id", appointmentDTO.getDoctorId())
                .eq("appointment_date", appointmentDate)
                .eq("appointment_time", appointmentDTO.getAppointmentTime())
                .in("status", 1, 2);

        long count = this.count(countWrapper);
        // 这里简化处理，假设每个时段最多5个预约
        if (count >= 5) {
            throw new BusinessException(ResultCode.APPOINTMENT_FULL);
        }

        // 4. 生成预约号
        String appointmentNo = generateAppointmentNo();

        // 5. 创建预约记录
        Appointment appointment = new Appointment();
        appointment.setAppointmentNo(appointmentNo);
        appointment.setPatientId(patientId);
        appointment.setDoctorId(appointmentDTO.getDoctorId());
        appointment.setDeptId(appointmentDTO.getDeptId());
        appointment.setAppointmentDate(appointmentDate);
        appointment.setAppointmentTime(appointmentDTO.getAppointmentTime());
        appointment.setSymptomDesc(appointmentDTO.getSymptomDesc());
        appointment.setAppointmentType(1); // 1-在线预约
        appointment.setStatus(1); // 1-待就诊
        appointment.setPaymentStatus(0); // 0-未缴费

        this.save(appointment);

        // 6. 返回预约详情
        return this.baseMapper.selectAppointmentById(appointment.getAppointmentId());
    }

    @Override
    public List<AppointmentVO> getAppointmentsByPatientId(Long patientId) {
        return this.baseMapper.selectAppointmentsByPatientId(patientId);
    }

    @Override
    public AppointmentVO getAppointmentById(Long appointmentId) {
        return this.baseMapper.selectAppointmentById(appointmentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelAppointment(Long appointmentId, Long patientId) {
        // 1. 查询预约记录
        Appointment appointment = this.getById(appointmentId);
        if (appointment == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 2. 验证是否是本人的预约
        if (!appointment.getPatientId().equals(patientId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 3. 检查预约状态
        if (appointment.getStatus() != 1) {
            throw new BusinessException("只能取消待就诊的预约");
        }

        // 4. 更新状态为已取消
        appointment.setStatus(3);
        this.updateById(appointment);
    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<AppointmentVO> getAppointmentPage(
            Integer current, Integer size, String keyword, Integer status, String date) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<AppointmentVO> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(current, size);
        return this.baseMapper.selectAppointmentPage(page, keyword, status, date);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAppointmentStatus(Long appointmentId, Integer status) {
        // 1. 检查预约是否存在
        Appointment appointment = this.getById(appointmentId);
        if (appointment == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 2. 更新状态
        appointment.setStatus(status);

        // 如果状态改为已就诊，设置就诊时间
        if (status == 2) {
            appointment.setVisitTime(java.time.LocalDateTime.now());
        }

        this.updateById(appointment);
    }

    /**
     * 生成预约号
     */
    private String generateAppointmentNo() {
        // 格式：APT + 年月日 + 6位随机数
        String date = DateUtil.format(DateUtil.date(), "yyyyMMdd");
        String random = String.format("%06d", (int) (Math.random() * 1000000));
        return "APT" + date + random;
    }

}
