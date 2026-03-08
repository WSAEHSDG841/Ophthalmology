package com.boai.ophthalmology.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.dto.EmployeeDTO;
import com.boai.ophthalmology.service.EmployeeService;
import com.boai.ophthalmology.vo.EmployeeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 员工管理 Controller
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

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
    @GetMapping("/page")
    public Result<Page<EmployeeVO>> getEmployeePage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer roleType,
            @RequestParam(required = false) Integer status) {
        Page<EmployeeVO> page = employeeService.getEmployeePage(current, size, keyword, roleType, status);
        return Result.success(page);
    }

    /**
     * 根据ID查询员工详情
     *
     * @param userId 用户ID
     * @return 员工详情
     */
    @GetMapping("/{userId}")
    public Result<EmployeeVO> getEmployeeById(@PathVariable Long userId) {
        EmployeeVO employee = employeeService.getEmployeeById(userId);
        return Result.success(employee);
    }

    /**
     * 添加员工
     *
     * @param employeeDTO 员工信息
     * @return 员工ID
     */
    @PostMapping
    public Result<Long> addEmployee(@RequestBody @Valid EmployeeDTO employeeDTO) {
        Long userId = employeeService.addEmployee(employeeDTO);
        return Result.success("添加成功", userId);
    }

    /**
     * 更新员工信息
     *
     * @param userId      用户ID
     * @param employeeDTO 员工信息
     * @return 操作结果
     */
    @PutMapping("/{userId}")
    public Result<Void> updateEmployee(@PathVariable Long userId, @RequestBody @Valid EmployeeDTO employeeDTO) {
        employeeService.updateEmployee(userId, employeeDTO);
        return Result.success("更新成功");
    }

    /**
     * 删除员工
     *
     * @param userId 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{userId}")
    public Result<Void> deleteEmployee(@PathVariable Long userId) {
        employeeService.deleteEmployee(userId);
        return Result.success("删除成功");
    }

    /**
     * 启用/禁用员工
     *
     * @param userId 用户ID
     * @param status 状态：0-禁用，1-启用
     * @return 操作结果
     */
    @PutMapping("/{userId}/status")
    public Result<Void> updateEmployeeStatus(@PathVariable Long userId, @RequestParam Integer status) {
        employeeService.updateEmployeeStatus(userId, status);
        String message = status == 1 ? "启用成功" : "禁用成功";
        return Result.success(message);
    }

}
