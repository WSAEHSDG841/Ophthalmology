package com.boai.ophthalmology.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.entity.ExamItemDict;
import com.boai.ophthalmology.service.ExamItemDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 检查项目字典控制器
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/exam-item")
public class ExamItemDictController {

    @Autowired
    private ExamItemDictService examItemDictService;

    /**
     * 获取所有启用状态的检查项目列表
     *
     * @return 检查项目列表
     */
    @GetMapping("/list")
    public Result<List<ExamItemDict>> getList() {
        List<ExamItemDict> list = examItemDictService.getActiveExamItems();
        return Result.success(list);
    }

    /**
     * 分页查询检查项目列表
     *
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<IPage<ExamItemDict>> getPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        Page<ExamItemDict> page = new Page<>(current, size);
        IPage<ExamItemDict> result = examItemDictService.page(page);
        return Result.success(result);
    }

    /**
     * 根据ID查询检查项目
     *
     * @param id 项目ID
     * @return 检查项目信息
     */
    @GetMapping("/{id}")
    public Result<ExamItemDict> getById(@PathVariable Long id) {
        ExamItemDict examItem = examItemDictService.getById(id);
        return Result.success(examItem);
    }

    /**
     * 新增检查项目
     *
     * @param examItem 检查项目信息
     * @return 操作结果
     */
    @PostMapping
    public Result<Void> add(@RequestBody @Valid ExamItemDict examItem) {
        examItemDictService.save(examItem);
        return Result.success("新增成功");
    }

    /**
     * 更新检查项目
     *
     * @param examItem 检查项目信息
     * @return 操作结果
     */
    @PutMapping
    public Result<Void> update(@RequestBody @Valid ExamItemDict examItem) {
        examItemDictService.updateById(examItem);
        return Result.success("更新成功");
    }

    /**
     * 删除检查项目
     *
     * @param id 项目ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        examItemDictService.removeById(id);
        return Result.success("删除成功");
    }

}
