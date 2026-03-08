package com.boai.ophthalmology.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.boai.ophthalmology.entity.MedicalRecord;
import com.boai.ophthalmology.vo.MedicalRecordVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 病历 Mapper
 *
 * @author Boai
 * @since 2024
 */
@Mapper
public interface MedicalRecordMapper extends BaseMapper<MedicalRecord> {

    /**
     * 查询患者的病历列表（包含关联信息）
     *
     * @param patientId 患者ID
     * @return 病历列表
     */
    List<MedicalRecordVO> selectMedicalRecordsByPatientId(@Param("patientId") Long patientId);

}
