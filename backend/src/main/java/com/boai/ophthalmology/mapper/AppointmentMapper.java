package com.boai.ophthalmology.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.boai.ophthalmology.entity.Appointment;
import com.boai.ophthalmology.vo.AppointmentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 预约挂号 Mapper
 *
 * @author Boai
 * @since 2024
 */
@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {

    /**
     * 查询患者的预约列表
     *
     * @param patientId 患者ID
     * @return 预约列表
     */
    List<AppointmentVO> selectAppointmentsByPatientId(@Param("patientId") Long patientId);

    /**
     * 根据预约ID查询预约详情
     *
     * @param appointmentId 预约ID
     * @return 预约详情
     */
    AppointmentVO selectAppointmentById(@Param("appointmentId") Long appointmentId);

    /**
     * 查询医生的预约列表
     *
     * @param doctorId 医生ID
     * @return 预约列表
     */
    List<AppointmentVO> selectAppointmentsByDoctorId(@Param("doctorId") Long doctorId);

    /**
     * 分页查询预约列表
     *
     * @param page 分页对象
     * @param keyword 关键词
     * @param status 状态
     * @param date 日期
     * @return 预约列表
     */
    com.baomidou.mybatisplus.extension.plugins.pagination.Page<AppointmentVO> selectAppointmentPage(
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<AppointmentVO> page,
            @Param("keyword") String keyword,
            @Param("status") Integer status,
            @Param("date") String date);

}
