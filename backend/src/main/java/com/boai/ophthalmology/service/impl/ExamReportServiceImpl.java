package com.boai.ophthalmology.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.boai.ophthalmology.dto.ExamReportDTO;
import com.boai.ophthalmology.entity.ExamApplication;
import com.boai.ophthalmology.entity.ExamReport;
import com.boai.ophthalmology.mapper.ExamApplicationMapper;
import com.boai.ophthalmology.mapper.ExamReportMapper;
import com.boai.ophthalmology.service.IExamReportService;
import com.boai.ophthalmology.vo.ExamApplicationVO;
import com.boai.ophthalmology.vo.ExamReportVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 检查报告 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Service
public class ExamReportServiceImpl extends ServiceImpl<ExamReportMapper, ExamReport>
        implements IExamReportService {

    @Autowired
    private ExamApplicationMapper examApplicationMapper;

    @Override
    public Page<ExamApplicationVO> getPendingExaminations(Integer current, Integer size, Integer status) {
        // 构建查询条件
        LambdaQueryWrapper<ExamApplication> wrapper = new LambdaQueryWrapper<>();

        // 如果指定了状态，则按状态查询；否则查询待检查和检查中的申请
        if (status != null) {
            wrapper.eq(ExamApplication::getStatus, status);
        } else {
            wrapper.in(ExamApplication::getStatus, 1, 2); // 1-待检查，2-检查中
        }

        // 只查询已缴费的申请
        wrapper.eq(ExamApplication::getPaymentStatus, 1);
        wrapper.orderByDesc(ExamApplication::getCreateTime);

        // 分页查询
        Page<ExamApplication> page = new Page<>(current, size);
        Page<ExamApplication> applicationPage = examApplicationMapper.selectPage(page, wrapper);

        // 转换为VO
        Page<ExamApplicationVO> voPage = new Page<>(current, size, applicationPage.getTotal());
        List<ExamApplicationVO> voList = applicationPage.getRecords().stream()
                .map(app -> examApplicationMapper.selectApplicationById(app.getApplicationId()))
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public ExamApplicationVO getApplicationDetail(Long applicationId) {
        return examApplicationMapper.selectApplicationById(applicationId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExamReportVO createExamReport(ExamReportDTO dto, Long technicianId) {
        // 查询检查申请
        ExamApplication application = examApplicationMapper.selectById(dto.getApplicationId());
        if (application == null) {
            throw new RuntimeException("检查申请不存在");
        }

        // 创建检查报告实体
        ExamReport report = new ExamReport();
        BeanUtils.copyProperties(dto, report);
        report.setTechnicianId(technicianId);
        report.setPatientId(application.getPatientId());
        report.setExamItemId(application.getExamItemId());
        report.setExamTime(LocalDateTime.now());

        // 生成报告编号：REP + 日期 + 6位随机数
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = String.format("%06d", new Random().nextInt(1000000));
        report.setReportNo("REP" + dateStr + randomStr);

        // 初始状态：草稿
        report.setStatus(0);

        // 保存报告
        this.save(report);

        // 更新申请状态为检查中
        application.setStatus(2);
        application.setReportId(report.getReportId());
        examApplicationMapper.updateById(application);

        // 构建返回VO
        ExamReportVO vo = new ExamReportVO();
        BeanUtils.copyProperties(report, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitExamReport(Long reportId) {
        // 查询报告
        ExamReport report = this.getById(reportId);
        if (report == null) {
            throw new RuntimeException("检查报告不存在");
        }

        // 更新报告状态为已提交
        report.setStatus(1);
        this.updateById(report);

        // 更新申请状态为已完成
        LambdaQueryWrapper<ExamApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamApplication::getReportId, reportId);
        ExamApplication application = examApplicationMapper.selectOne(wrapper);
        if (application != null) {
            application.setStatus(3);
            examApplicationMapper.updateById(application);
        }
    }

}
