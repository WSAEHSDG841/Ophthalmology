package com.boai.ophthalmology.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.boai.ophthalmology.dto.ExamApplicationDTO;
import com.boai.ophthalmology.entity.ExamApplication;
import com.boai.ophthalmology.mapper.ExamApplicationMapper;
import com.boai.ophthalmology.service.IExamApplicationService;
import com.boai.ophthalmology.vo.ExamApplicationVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * 检查申请 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Service
public class ExamApplicationServiceImpl extends ServiceImpl<ExamApplicationMapper, ExamApplication>
        implements IExamApplicationService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExamApplicationVO createExamApplication(ExamApplicationDTO dto, Long doctorId) {
        // 创建检查申请实体
        ExamApplication application = new ExamApplication();
        BeanUtils.copyProperties(dto, application);
        application.setDoctorId(doctorId);

        // 生成申请单号：EXA + 日期 + 6位随机数
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = String.format("%06d", new Random().nextInt(1000000));
        application.setApplicationNo("EXA" + dateStr + randomStr);

        // 初始状态：待缴费
        application.setStatus(0);
        application.setPaymentStatus(0);

        // 保存到数据库
        this.save(application);

        // 查询并返回详情
        return baseMapper.selectApplicationById(application.getApplicationId());
    }

}
