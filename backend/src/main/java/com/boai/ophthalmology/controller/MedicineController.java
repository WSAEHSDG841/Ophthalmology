package com.boai.ophthalmology.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.entity.Medicine;
import com.boai.ophthalmology.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 药品控制器
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/medicine")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    /**
     * 获取所有启用状态的药品列表
     *
     * @return 药品列表
     */
    @GetMapping("/list")
    public Result<List<Medicine>> getList() {
        List<Medicine> list = medicineService.getActiveMedicines();
        return Result.success(list);
    }

    /**
     * 搜索药品
     *
     * @param keyword 关键词
     * @return 药品列表
     */
    @GetMapping("/search")
    public Result<List<Medicine>> search(@RequestParam String keyword) {
        List<Medicine> list = medicineService.searchMedicines(keyword);
        return Result.success(list);
    }

    /**
     * 分页查询药品列表
     *
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<IPage<Medicine>> getPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        Page<Medicine> page = new Page<>(current, size);
        IPage<Medicine> result = medicineService.page(page);
        return Result.success(result);
    }

    /**
     * 根据ID查询药品
     *
     * @param id 药品ID
     * @return 药品信息
     */
    @GetMapping("/{id}")
    public Result<Medicine> getById(@PathVariable Long id) {
        Medicine medicine = medicineService.getById(id);
        return Result.success(medicine);
    }

    /**
     * 新增药品
     *
     * @param medicine 药品信息
     * @return 操作结果
     */
    @PostMapping
    public Result<Void> add(@RequestBody @Valid Medicine medicine) {
        medicineService.save(medicine);
        return Result.success("新增成功");
    }

    /**
     * 更新药品
     *
     * @param medicine 药品信息
     * @return 操作结果
     */
    @PutMapping
    public Result<Void> update(@RequestBody @Valid Medicine medicine) {
        medicineService.updateById(medicine);
        return Result.success("更新成功");
    }

    /**
     * 删除药品
     *
     * @param id 药品ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        medicineService.removeById(id);
        return Result.success("删除成功");
    }

}
