package com.boai.ophthalmology.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.boai.ophthalmology.entity.DoctorInfo;
import com.boai.ophthalmology.mapper.DoctorInfoMapper;
import com.boai.ophthalmology.service.DoctorInfoService;
import com.boai.ophthalmology.vo.DoctorVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 医生信息 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Service
public class DoctorInfoServiceImpl extends ServiceImpl<DoctorInfoMapper, DoctorInfo> implements DoctorInfoService {

    @Override
    public List<DoctorVO> getDoctorList(Long deptId) {
        return this.baseMapper.selectDoctorList(deptId);
    }

    @Override
    public DoctorVO getDoctorById(Long doctorId) {
        return this.baseMapper.selectDoctorById(doctorId);
    }

}
