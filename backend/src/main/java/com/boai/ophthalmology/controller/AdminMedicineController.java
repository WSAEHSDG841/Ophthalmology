package com.boai.ophthalmology.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.dto.MedicineStockInDTO;
import com.boai.ophthalmology.service.AdminMedicineService;
import com.boai.ophthalmology.vo.MedicineStockInVO;
import com.boai.ophthalmology.vo.MedicineVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 院长端药品管理 Controller
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/admin/medicine")
public class AdminMedicineController {

    @Autowired
    private AdminMedicineService adminMedicineService;

    /**
     * 分页查询药品列表
     *
     * @param current     当前页
     * @param size        每页大小
     * @param keyword     关键词（药品名称、编码）
     * @param status      状态
     * @param stockStatus 库存状态：normal-正常，warning-预警，out-缺货
     * @return 药品列表
     */
    @GetMapping("/page")
    public Result<Page<MedicineVO>> getMedicinePage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String stockStatus) {
        Page<MedicineVO> page = adminMedicineService.getMedicinePage(current, size, keyword, status, stockStatus);
        return Result.success(page);
    }

    /**
     * 根据ID查询药品详情
     *
     * @param medicineId 药品ID
     * @return 药品详情
     */
    @GetMapping("/{medicineId}")
    public Result<MedicineVO> getMedicineById(@PathVariable Long medicineId) {
        MedicineVO medicine = adminMedicineService.getMedicineById(medicineId);
        return Result.success(medicine);
    }

    /**
     * 药品入库
     *
     * @param dto     入库信息
     * @param request HTTP请求
     * @return 操作结果
     */
    @PostMapping("/stock-in")
    public Result<Void> stockIn(@Valid @RequestBody MedicineStockInDTO dto, HttpServletRequest request) {
        // 从请求中获取当前用户ID（假设已通过拦截器设置）
        Long operatorId = (Long) request.getAttribute("userId");
        adminMedicineService.stockIn(dto, operatorId);
        return Result.success("入库成功");
    }

    /**
     * 分页查询药品入库记录
     *
     * @param current    当前页
     * @param size       每页大小
     * @param medicineId 药品ID（可选）
     * @param startDate  开始日期（可选）
     * @param endDate    结束日期（可选）
     * @return 入库记录列表
     */
    @GetMapping("/stock-in/page")
    public Result<Page<MedicineStockInVO>> getStockInPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long medicineId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Page<MedicineStockInVO> page = adminMedicineService.getStockInPage(current, size, medicineId, startDate, endDate);
        return Result.success(page);
    }

    /**
     * 分页查询药品售卖明细
     *
     * @param current    当前页
     * @param size       每页大小
     * @param medicineId 药品ID（可选）
     * @param startDate  开始日期（可选）
     * @param endDate    结束日期（可选）
     * @return 售卖明细列表
     */
    @GetMapping("/sales/page")
    public Result<Page<Object>> getSalesPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long medicineId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Page<Object> page = adminMedicineService.getSalesPage(current, size, medicineId, startDate, endDate);
        return Result.success(page);
    }

}
