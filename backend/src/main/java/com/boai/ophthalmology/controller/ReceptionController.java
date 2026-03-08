package com.boai.ophthalmology.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.dto.AppointmentDTO;
import com.boai.ophthalmology.service.AppointmentService;
import com.boai.ophthalmology.vo.AppointmentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 前台管理 Controller
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/reception")
public class ReceptionController {

    @Autowired
    private AppointmentService appointmentService;

    /**
     * 现场挂号（前台为患者创建预约）
     *
     * @param dto 预约信息（包含patientId）
     * @return 预约详情
     */
    @PostMapping("/registration")
    public Result<AppointmentVO> createRegistration(@RequestBody @Valid AppointmentDTO dto) {
        // 前台挂号时，patientId从dto中获取
        AppointmentVO appointment = appointmentService.createAppointment(dto, dto.getPatientId());
        return Result.success("挂号成功", appointment);
    }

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
    @GetMapping("/appointments")
    public Result<Page<AppointmentVO>> getAppointments(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String date) {
        Page<AppointmentVO> page = appointmentService.getAppointmentPage(current, size, keyword, status, date);
        return Result.success(page);
    }

    /**
     * 更新预约状态
     *
     * @param id     预约ID
     * @param status 新状态
     * @return 操作结果
     */
    @PutMapping("/appointments/{id}/status")
    public Result<Void> updateAppointmentStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        appointmentService.updateAppointmentStatus(id, status);
        return Result.success("状态更新成功");
    }

    /**
     * 查询待缴费项目（简化版：返回预约信息作为待缴费项目）
     *
     * @param patientId 患者ID
     * @return 待缴费项目列表
     */
    @GetMapping("/pending-payments")
    public Result<List<AppointmentVO>> getPendingPayments(@RequestParam Long patientId) {
        List<AppointmentVO> list = appointmentService.getAppointmentsByPatientId(patientId);
        return Result.success(list);
    }

}
