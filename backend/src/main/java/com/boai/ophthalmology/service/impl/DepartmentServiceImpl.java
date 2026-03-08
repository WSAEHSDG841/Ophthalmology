package com.boai.ophthalmology.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.boai.ophthalmology.common.exception.BusinessException;
import com.boai.ophthalmology.common.result.ResultCode;
import com.boai.ophthalmology.entity.Department;
import com.boai.ophthalmology.entity.DoctorInfo;
import com.boai.ophthalmology.mapper.DepartmentMapper;
import com.boai.ophthalmology.mapper.DoctorInfoMapper;
import com.boai.ophthalmology.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 科室 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Service
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements DepartmentService {

    @Autowired
    private DoctorInfoMapper doctorInfoMapper;

    @Override
    public List<Department> getActiveDepartments() {
        return this.list(new QueryWrapper<Department>()
                .eq("status", 1)
                .orderByAsc("dept_code"));
    }

    @Override
    public void deactivateDepartment(Long deptId) {
        // 检查科室是否存在
        Department department = this.getById(deptId);
        if (department == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 检查科室下是否有医生
        Integer doctorCount = getDoctorCountByDeptId(deptId);
        if (doctorCount > 0) {
            throw new BusinessException(400, "该科室下还有 " + doctorCount + " 名医生，无法注销");
        }

        // 注销科室
        department.setStatus(0);
        this.updateById(department);
    }

    @Override
    public void activateDepartment(Long deptId) {
        // 检查科室是否存在
        Department department = this.getById(deptId);
        if (department == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 启用科室
        department.setStatus(1);
        this.updateById(department);
    }

    @Override
    public Integer getDoctorCountByDeptId(Long deptId) {
        QueryWrapper<DoctorInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("dept_id", deptId);
        return doctorInfoMapper.selectCount(queryWrapper).intValue();
    }

}
