package com.boai.ophthalmology.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.common.exception.BusinessException;
import com.boai.ophthalmology.common.result.ResultCode;
import com.boai.ophthalmology.entity.MedicalRecord;
import com.boai.ophthalmology.entity.SysUser;
import com.boai.ophthalmology.mapper.MedicalRecordMapper;
import com.boai.ophthalmology.mapper.SysUserMapper;
import com.boai.ophthalmology.service.PatientService;
import com.boai.ophthalmology.vo.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 患者管理 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Slf4j
@Service
public class PatientServiceImpl implements PatientService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private MedicalRecordMapper medicalRecordMapper;

    @Override
    public Page<PatientVO> getPatientPage(Integer current, Integer size, String keyword, Integer status) {
        // 构建查询条件
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();

        // 只查询患者（role_type = 1）
        queryWrapper.eq("role_type", 1);

        // 关键词搜索
        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.and(wrapper -> wrapper
                    .like("real_name", keyword)
                    .or().like("username", keyword)
                    .or().like("phone", keyword)
            );
        }

        // 状态筛选
        if (status != null) {
            queryWrapper.eq("status", status);
        }

        // 排序
        queryWrapper.orderByDesc("create_time");

        // 分页查询
        Page<SysUser> page = new Page<>(current, size);
        Page<SysUser> userPage = sysUserMapper.selectPage(page, queryWrapper);

        // 转换为 VO
        Page<PatientVO> voPage = new Page<>(current, size);
        voPage.setTotal(userPage.getTotal());

        List<PatientVO> voList = new ArrayList<>();
        for (SysUser user : userPage.getRecords()) {
            PatientVO vo = BeanUtil.copyProperties(user, PatientVO.class);
            vo.setPatientId(user.getUserId());

            // 查询就诊次数
            QueryWrapper<MedicalRecord> recordWrapper = new QueryWrapper<>();
            recordWrapper.eq("patient_id", user.getUserId());
            Integer visitCount = medicalRecordMapper.selectCount(recordWrapper).intValue();
            vo.setVisitCount(visitCount);

            // 查询最后就诊时间
            if (visitCount > 0) {
                recordWrapper = new QueryWrapper<>();
                recordWrapper.eq("patient_id", user.getUserId());
                recordWrapper.orderByDesc("visit_time");
                recordWrapper.last("LIMIT 1");
                MedicalRecord lastRecord = medicalRecordMapper.selectOne(recordWrapper);
                if (lastRecord != null) {
                    vo.setLastVisitTime(lastRecord.getVisitTime());
                }
            }

            voList.add(vo);
        }

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public PatientVO getPatientById(Long patientId) {
        SysUser user = sysUserMapper.selectById(patientId);
        if (user == null || user.getRoleType() != 1) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        PatientVO vo = BeanUtil.copyProperties(user, PatientVO.class);
        vo.setPatientId(user.getUserId());

        // 查询就诊次数
        QueryWrapper<MedicalRecord> recordWrapper = new QueryWrapper<>();
        recordWrapper.eq("patient_id", patientId);
        Integer visitCount = medicalRecordMapper.selectCount(recordWrapper).intValue();
        vo.setVisitCount(visitCount);

        // 查询最后就诊时间
        if (visitCount > 0) {
            recordWrapper = new QueryWrapper<>();
            recordWrapper.eq("patient_id", patientId);
            recordWrapper.orderByDesc("visit_time");
            recordWrapper.last("LIMIT 1");
            MedicalRecord lastRecord = medicalRecordMapper.selectOne(recordWrapper);
            if (lastRecord != null) {
                vo.setLastVisitTime(lastRecord.getVisitTime());
            }
        }

        return vo;
    }

    @Override
    public Page<MedicalRecord> getPatientMedicalRecords(Long patientId, Integer current, Integer size) {
        // 检查患者是否存在
        SysUser user = sysUserMapper.selectById(patientId);
        if (user == null || user.getRoleType() != 1) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 查询诊疗记录
        QueryWrapper<MedicalRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("patient_id", patientId);
        queryWrapper.orderByDesc("visit_time");

        Page<MedicalRecord> page = new Page<>(current, size);
        return medicalRecordMapper.selectPage(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMedicalRecord(Long recordId) {
        // 检查记录是否存在
        MedicalRecord record = medicalRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 删除记录
        medicalRecordMapper.deleteById(recordId);
    }

}
