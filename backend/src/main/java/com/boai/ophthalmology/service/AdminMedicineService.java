package com.boai.ophthalmology.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.dto.MedicineStockInDTO;
import com.boai.ophthalmology.vo.MedicineStockInVO;
import com.boai.ophthalmology.vo.MedicineVO;

/**
 * 院长端药品管理 Service
 *
 * @author Boai
 * @since 2024
 */
public interface AdminMedicineService {

    /**
     * 分页查询药品列表
     *
     * @param current  当前页
     * @param size     每页大小
     * @param keyword  关键词（药品名称、编码）
     * @param status   状态
     * @param stockStatus 库存状态：normal-正常，warning-预警，out-缺货
     * @return 药品列表
     */
    Page<MedicineVO> getMedicinePage(Integer current, Integer size, String keyword, Integer status, String stockStatus);

    /**
     * 根据ID查询药品详情
     *
     * @param medicineId 药品ID
     * @return 药品详情
     */
    MedicineVO getMedicineById(Long medicineId);

    /**
     * 药品入库
     *
     * @param dto       入库信息
     * @param operatorId 操作员ID
     */
    void stockIn(MedicineStockInDTO dto, Long operatorId);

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
    Page<MedicineStockInVO> getStockInPage(Integer current, Integer size, Long medicineId, String startDate, String endDate);

    /**
     * 分页查询药品售卖明细（从处方明细表查询）
     *
     * @param current    当前页
     * @param size       每页大小
     * @param medicineId 药品ID（可选）
     * @param startDate  开始日期（可选）
     * @param endDate    结束日期（可选）
     * @return 售卖明细列表
     */
    Page<Object> getSalesPage(Integer current, Integer size, Long medicineId, String startDate, String endDate);

}
