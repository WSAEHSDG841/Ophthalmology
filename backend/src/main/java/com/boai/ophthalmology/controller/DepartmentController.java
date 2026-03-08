package com.boai.ophthalmology.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.entity.Department;
import com.boai.ophthalmology.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 科室控制器
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/department")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    /**
     * 获取所有正常状态的科室列表
     *
     * @return 科室列表
     */
    @GetMapping("/list")
    public Result<List<Department>> getList() {
        List<Department> list = departmentService.getActiveDepartments();
        return Result.success(list);
    }

    /**
     * 分页查询科室列表
     *
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<IPage<Department>> getPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        Page<Department> page = new Page<>(current, size);
        IPage<Department> result = departmentService.page(page);
        return Result.success(result);
    }

    /**
     * 根据ID查询科室
     *
     * @param id 科室ID
     * @return 科室信息
     */
    @GetMapping("/{id}")
    public Result<Department> getById(@PathVariable Long id) {
        Department department = departmentService.getById(id);
        return Result.success(department);
    }

    /**
     * 新增科室
     *
     * @param department 科室信息
     * @return 操作结果
     */
    @PostMapping
    public Result<Void> add(@RequestBody @Valid Department department) {
        departmentService.save(department);
        return Result.success("新增成功");
    }

    /**
     * 更新科室
     *
     * @param department 科室信息
     * @return 操作结果
     */
    @PutMapping
    public Result<Void> update(@RequestBody @Valid Department department) {
        departmentService.updateById(department);
        return Result.success("更新成功");
    }

    /**
     * 删除科室
     *
     * @param id 科室ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        departmentService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 注销科室
     *
     * @param id 科室ID
     * @return 操作结果
     */
    @PutMapping("/{id}/deactivate")
    public Result<Void> deactivate(@PathVariable Long id) {
        departmentService.deactivateDepartment(id);
        return Result.success("注销成功");
    }

    /**
     * 启用科室
     *
     * @param id 科室ID
     * @return 操作结果
     */
    @PutMapping("/{id}/activate")
    public Result<Void> activate(@PathVariable Long id) {
        departmentService.activateDepartment(id);
        return Result.success("启用成功");
    }

    /**
     * 获取科室下的医生数量
     *
     * @param id 科室ID
     * @return 医生数量
     */
    @GetMapping("/{id}/doctor-count")
    public Result<Integer> getDoctorCount(@PathVariable Long id) {
        Integer count = departmentService.getDoctorCountByDeptId(id);
        return Result.success(count);
    }

}
