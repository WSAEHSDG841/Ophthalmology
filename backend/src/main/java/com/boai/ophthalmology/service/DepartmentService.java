package com.boai.ophthalmology.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.boai.ophthalmology.entity.Department;

import java.util.List;

/**
 * 科室 Service
 *
 * @author Boai
 * @since 2024
 */
public interface DepartmentService extends IService<Department> {

    /**
     * 获取所有正常状态的科室列表
     *
     * @return 科室列表
     */
    List<Department> getActiveDepartments();

    /**
     * 注销科室（将状态改为0）
     *
     * @param deptId 科室ID
     */
    void deactivateDepartment(Long deptId);

    /**
     * 启用科室（将状态改为1）
     *
     * @param deptId 科室ID
     */
    void activateDepartment(Long deptId);

    /**
     * 获取科室下的医生数量
     *
     * @param deptId 科室ID
     * @return 医生数量
     */
    Integer getDoctorCountByDeptId(Long deptId);

}
