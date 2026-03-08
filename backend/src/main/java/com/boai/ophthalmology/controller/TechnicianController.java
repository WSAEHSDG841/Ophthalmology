package com.boai.ophthalmology.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.dto.ExamReportDTO;
import com.boai.ophthalmology.service.IExamReportService;
import com.boai.ophthalmology.vo.ExamApplicationVO;
import com.boai.ophthalmology.vo.ExamReportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 技师管理 Controller
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/technician")
public class TechnicianController {

    @Autowired
    private IExamReportService examReportService;

    /**
     * 分页查询待检查申请列表
     *
     * @param current 当前页
     * @param size    每页大小
     * @param status  申请状态（可选）
     * @return 待检查申请列表
     */
    @GetMapping("/examinations")
    public Result<Page<ExamApplicationVO>> getPendingExaminations(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Page<ExamApplicationVO> page = examReportService.getPendingExaminations(current, size, status);
        return Result.success(page);
    }

    /**
     * 查询检查申请详情
     *
     * @param applicationId 申请ID
     * @return 申请详情
     */
    @GetMapping("/examinations/{applicationId}")
    public Result<ExamApplicationVO> getApplicationDetail(@PathVariable Long applicationId) {
        ExamApplicationVO detail = examReportService.getApplicationDetail(applicationId);
        return Result.success(detail);
    }

    /**
     * 创建检查报告
     *
     * @param dto 报告DTO
     * @return 报告详情
     */
    @PostMapping("/reports")
    public Result<ExamReportVO> createExamReport(@RequestBody @Valid ExamReportDTO dto, @RequestAttribute Long userId) {
        ExamReportVO report = examReportService.createExamReport(dto, userId);
        return Result.success("报告创建成功", report);
    }

    /**
     * 提交检查报告
     *
     * @param reportId 报告ID
     * @return 操作结果
     */
    @PutMapping("/reports/{reportId}/submit")
    public Result<Void> submitExamReport(@PathVariable Long reportId) {
        examReportService.submitExamReport(reportId);
        return Result.success("报告提交成功");
    }

}
