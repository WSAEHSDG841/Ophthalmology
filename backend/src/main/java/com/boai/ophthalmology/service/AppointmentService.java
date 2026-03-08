package com.boai.ophthalmology.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.boai.ophthalmology.dto.AppointmentDTO;
import com.boai.ophthalmology.entity.Appointment;
import com.boai.ophthalmology.vo.AppointmentVO;

import java.util.List;

/**
 * 预约挂号 Service
 *
 * @author Boai
 * @since 2024
 */
public interface AppointmentService extends IService<Appointment> {

    /**
     * 创建预约
     *
     * @param appointmentDTO 预约信息
     * @param patientId      患者ID
     * @return 预约详情
     */
    AppointmentVO createAppointment(AppointmentDTO appointmentDTO, Long patientId);

    /**
     * 查询患者的预约列表
     *
     * @param patientId 患者ID
     * @return 预约列表
     */
    List<AppointmentVO> getAppointmentsByPatientId(Long patientId);

    /**
     * 根据预约ID查询预约详情
     *
     * @param appointmentId 预约ID
     * @return 预约详情
     */
    AppointmentVO getAppointmentById(Long appointmentId);

    /**
     * 取消预约
     *
     * @param appointmentId 预约ID
     * @param patientId     患者ID
     */
    void cancelAppointment(Long appointmentId, Long patientId);

    /**
     * 分页查询预约列表
     *
     * @param current 当前页
     * @param size    每页大小
     * @param keyword 关键词（患者姓名、手机号）
     * @param status  状态
     * @param date    预约日期
     * @return 预约列表
     */
    com.baomidou.mybatisplus.extension.plugins.pagination.Page<AppointmentVO> getAppointmentPage(
            Integer current, Integer size, String keyword, Integer status, String date);

    /**
     * 更新预约状态
     *
     * @param appointmentId 预约ID
     * @param status        新状态
     */
    void updateAppointmentStatus(Long appointmentId, Integer status);

}
