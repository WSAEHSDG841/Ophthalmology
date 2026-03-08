package com.boai.ophthalmology.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.boai.ophthalmology.entity.ExamApplication;
import com.boai.ophthalmology.vo.ExamApplicationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 检查申请 Mapper
 *
 * @author Boai
 * @since 2024
 */
@Mapper
public interface ExamApplicationMapper extends BaseMapper<ExamApplication> {

    /**
     * 查询检查申请列表（带关联信息）
     *
     * @param patientId 患者ID
     * @return 检查申请列表
     */
    List<ExamApplicationVO> selectApplicationListByPatientId(@Param("patientId") Long patientId);

    /**
     * 根据ID查询检查申请详情
     *
     * @param applicationId 申请ID
     * @return 检查申请详情
     */
    ExamApplicationVO selectApplicationById(@Param("applicationId") Long applicationId);

}
