package com.boai.ophthalmology.controller;

import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.dto.AppointmentDTO;
import com.boai.ophthalmology.service.AppointmentService;
import com.boai.ophthalmology.vo.AppointmentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

/**
 * 预约挂号控制器
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    /**
     * 创建预约
     *
     * @param appointmentDTO 预约信息
     * @param request        请求对象
     * @return 预约详情
     */
    @PostMapping
    public Result<AppointmentVO> createAppointment(
            @RequestBody @Valid AppointmentDTO appointmentDTO,
            HttpServletRequest request) {
        // 从请求属性中获取当前登录用户ID（由JWT拦截器设置）
        Long patientId = (Long) request.getAttribute("userId");
        AppointmentVO appointment = appointmentService.createAppointment(appointmentDTO, patientId);
        return Result.success("预约成功", appointment);
    }

    /**
     * 查询我的预约列表
     *
     * @param request 请求对象
     * @return 预约列表
     */
    @GetMapping("/my")
    public Result<List<AppointmentVO>> getMyAppointments(HttpServletRequest request) {
        Long patientId = (Long) request.getAttribute("userId");
        List<AppointmentVO> list = appointmentService.getAppointmentsByPatientId(patientId);
        return Result.success(list);
    }

    /**
     * 根据ID查询预约详情
     *
     * @param id 预约ID
     * @return 预约详情
     */
    @GetMapping("/{id}")
    public Result<AppointmentVO> getAppointmentById(@PathVariable Long id) {
        AppointmentVO appointment = appointmentService.getAppointmentById(id);
        return Result.success(appointment);
    }

    /**
     * 取消预约
     *
     * @param id      预约ID
     * @param request 请求对象
     * @return 操作结果
     */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelAppointment(@PathVariable Long id, HttpServletRequest request) {
        Long patientId = (Long) request.getAttribute("userId");
        appointmentService.cancelAppointment(id, patientId);
        return Result.success("取消成功");
    }

}
