package com.boai.ophthalmology.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.boai.ophthalmology.entity.DoctorInfo;
import com.boai.ophthalmology.vo.DoctorVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 医生信息 Mapper
 *
 * @author Boai
 * @since 2024
 */
@Mapper
public interface DoctorInfoMapper extends BaseMapper<DoctorInfo> {

    /**
     * 查询医生列表（包含用户和科室信息）
     *
     * @param deptId 科室ID（可选）
     * @return 医生列表
     */
    List<DoctorVO> selectDoctorList(@Param("deptId") Long deptId);

    /**
     * 根据医生ID查询医生详情
     *
     * @param doctorId 医生ID
     * @return 医生详情
     */
    DoctorVO selectDoctorById(@Param("doctorId") Long doctorId);

}
