package com.boai.ophthalmology.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.boai.ophthalmology.dto.ExamReportDTO;
import com.boai.ophthalmology.entity.ExamReport;
import com.boai.ophthalmology.vo.ExamApplicationVO;
import com.boai.ophthalmology.vo.ExamReportVO;

/**
 * 检查报告 Service
 *
 * @author Boai
 * @since 2024
 */
public interface IExamReportService extends IService<ExamReport> {

    /**
     * 分页查询待检查申请列表（技师端）
     *
     * @param current 当前页
     * @param size    每页大小
     * @param status  申请状态
     * @return 待检查申请列表
     */
    Page<ExamApplicationVO> getPendingExaminations(Integer current, Integer size, Integer status);

    /**
     * 根据申请ID查询申请详情
     *
     * @param applicationId 申请ID
     * @return 申请详情
     */
    ExamApplicationVO getApplicationDetail(Long applicationId);

    /**
     * 创建检查报告
     *
     * @param dto          报告DTO
     * @param technicianId 技师ID
     * @return 报告详情
     */
    ExamReportVO createExamReport(ExamReportDTO dto, Long technicianId);

    /**
     * 提交检查报告
     *
     * @param reportId 报告ID
     */
    void submitExamReport(Long reportId);

}
