package com.boai.ophthalmology.controller;

import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.dto.ExamApplicationDTO;
import com.boai.ophthalmology.service.IExamApplicationService;
import com.boai.ophthalmology.vo.ExamApplicationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 检查申请控制器
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/exam-application")
public class ExamApplicationController {

    @Autowired
    private IExamApplicationService examApplicationService;

    /**
     * 创建检查申请
     *
     * @param dto     检查申请DTO
     * @param request 请求对象
     * @return 检查申请详情
     */
    @PostMapping
    public Result<ExamApplicationVO> createExamApplication(
            @Validated @RequestBody ExamApplicationDTO dto,
            HttpServletRequest request) {
        Long doctorId = (Long) request.getAttribute("userId");
        ExamApplicationVO vo = examApplicationService.createExamApplication(dto, doctorId);
        return Result.success(vo);
    }

}
