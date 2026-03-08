package com.boai.ophthalmology.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.dto.EmployeeDTO;
import com.boai.ophthalmology.vo.EmployeeVO;

/**
 * 员工管理 Service
 *
 * @author Boai
 * @since 2024
 */
public interface EmployeeService {

    /**
     * 分页查询员工列表
     *
     * @param current  当前页
     * @param size     每页大小
     * @param keyword  关键词（姓名、用户名、手机号）
     * @param roleType 角色类型
     * @param status   状态
     * @return 员工列表
     */
    Page<EmployeeVO> getEmployeePage(Integer current, Integer size, String keyword, Integer roleType, Integer status);

    /**
     * 根据ID查询员工详情
     *
     * @param userId 用户ID
     * @return 员工详情
     */
    EmployeeVO getEmployeeById(Long userId);

    /**
     * 添加员工
     *
     * @param employeeDTO 员工信息
     * @return 员工ID
     */
    Long addEmployee(EmployeeDTO employeeDTO);

    /**
     * 更新员工信息
     *
     * @param userId      用户ID
     * @param employeeDTO 员工信息
     */
    void updateEmployee(Long userId, EmployeeDTO employeeDTO);

    /**
     * 删除员工
     *
     * @param userId 用户ID
     */
    void deleteEmployee(Long userId);

    /**
     * 启用/禁用员工
     *
     * @param userId 用户ID
     * @param status 状态：0-禁用，1-启用
     */
    void updateEmployeeStatus(Long userId, Integer status);

}
