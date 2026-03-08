package com.boai.ophthalmology.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.boai.ophthalmology.entity.DoctorInfo;
import com.boai.ophthalmology.vo.DoctorVO;

import java.util.List;

/**
 * 医生信息 Service
 *
 * @author Boai
 * @since 2024
 */
public interface DoctorInfoService extends IService<DoctorInfo> {

    /**
     * 查询医生列表
     *
     * @param deptId 科室ID（可选）
     * @return 医生列表
     */
    List<DoctorVO> getDoctorList(Long deptId);

    /**
     * 根据医生ID查询医生详情
     *
     * @param doctorId 医生ID
     * @return 医生详情
     */
    DoctorVO getDoctorById(Long doctorId);

}
