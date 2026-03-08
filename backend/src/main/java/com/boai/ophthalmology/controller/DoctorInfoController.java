package com.boai.ophthalmology.controller;

import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.service.DoctorInfoService;
import com.boai.ophthalmology.vo.DoctorVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 医生信息控制器
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/doctor")
public class DoctorInfoController {

    @Autowired
    private DoctorInfoService doctorInfoService;

    /**
     * 查询医生列表
     *
     * @param deptId 科室ID（可选）
     * @return 医生列表
     */
    @GetMapping("/list")
    public Result<List<DoctorVO>> getList(@RequestParam(required = false) Long deptId) {
        List<DoctorVO> list = doctorInfoService.getDoctorList(deptId);
        return Result.success(list);
    }

    /**
     * 根据医生ID查询医生详情
     *
     * @param id 医生ID
     * @return 医生详情
     */
    @GetMapping("/{id}")
    public Result<DoctorVO> getById(@PathVariable Long id) {
        DoctorVO doctor = doctorInfoService.getDoctorById(id);
        return Result.success(doctor);
    }

}
