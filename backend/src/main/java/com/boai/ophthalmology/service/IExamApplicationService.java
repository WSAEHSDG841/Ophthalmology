package com.boai.ophthalmology.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.boai.ophthalmology.dto.ExamApplicationDTO;
import com.boai.ophthalmology.entity.ExamApplication;
import com.boai.ophthalmology.vo.ExamApplicationVO;

/**
 * 检查申请 Service
 *
 * @author Boai
 * @since 2024
 */
public interface IExamApplicationService extends IService<ExamApplication> {

    /**
     * 创建检查申请
     *
     * @param dto      检查申请DTO
     * @param doctorId 医生ID
     * @return 检查申请详情
     */
    ExamApplicationVO createExamApplication(ExamApplicationDTO dto, Long doctorId);

}
