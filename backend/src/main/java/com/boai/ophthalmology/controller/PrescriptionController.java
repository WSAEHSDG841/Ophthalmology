package com.boai.ophthalmology.controller;

import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.dto.PrescriptionDTO;
import com.boai.ophthalmology.entity.Medicine;
import com.boai.ophthalmology.service.MedicineService;
import com.boai.ophthalmology.service.IPrescriptionService;
import com.boai.ophthalmology.vo.PrescriptionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 处方控制器
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/prescription")
public class PrescriptionController {

    @Autowired
    private IPrescriptionService prescriptionService;

    @Autowired
    private MedicineService medicineService;

    /**
     * 创建处方
     *
     * @param dto     处方DTO
     * @param request 请求对象
     * @return 处方详情
     */
    @PostMapping
    public Result<PrescriptionVO> createPrescription(
            @Validated @RequestBody PrescriptionDTO dto,
            HttpServletRequest request) {
        Long doctorId = (Long) request.getAttribute("userId");
        PrescriptionVO vo = prescriptionService.createPrescription(dto, doctorId);
        return Result.success(vo);
    }

    /**
     * 批量查询药品库存状态
     *
     * @param medicineIds 药品ID列表（逗号分隔）
     * @return 药品库存信息
     */
    @GetMapping("/medicines/stock")
    public Result<Map<Long, Map<String, Object>>> getMedicinesStock(@RequestParam String medicineIds) {
        String[] ids = medicineIds.split(",");
        Map<Long, Map<String, Object>> stockMap = new HashMap<>();

        for (String idStr : ids) {
            Long medicineId = Long.parseLong(idStr.trim());
            Medicine medicine = medicineService.getById(medicineId);
            if (medicine != null) {
                Map<String, Object> info = new HashMap<>();
                info.put("medicineName", medicine.getMedicineName());
                info.put("stock", medicine.getStock());
                info.put("hasStock", medicine.getStock() > 0);
                info.put("price", medicine.getPrice());
                stockMap.put(medicineId, info);
            }
        }

        return Result.success(stockMap);
    }

    /**
     * 查询已缴费待取药的处方列表
     *
     * @return 处方列表
     */
    @GetMapping("/pending-dispense")
    public Result<List<PrescriptionVO>> getPendingDispensePrescriptions() {
        List<PrescriptionVO> list = prescriptionService.getPendingDispensePrescriptions();
        return Result.success(list);
    }

    /**
     * 发药
     *
     * @param prescriptionId 处方ID
     * @return 操作结果
     */
    @PutMapping("/{prescriptionId}/dispense")
    public Result<Void> dispensePrescription(@PathVariable Long prescriptionId) {
        prescriptionService.dispensePrescription(prescriptionId);
        return Result.success("发药成功");
    }

}
