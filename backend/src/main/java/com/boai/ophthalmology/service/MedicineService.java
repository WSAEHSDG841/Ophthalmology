package com.boai.ophthalmology.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.boai.ophthalmology.entity.Medicine;

import java.util.List;

/**
 * 药品 Service
 *
 * @author Boai
 * @since 2024
 */
public interface MedicineService extends IService<Medicine> {

    /**
     * 获取所有启用状态的药品列表
     *
     * @return 药品列表
     */
    List<Medicine> getActiveMedicines();

    /**
     * 根据药品名称搜索药品
     *
     * @param keyword 关键词
     * @return 药品列表
     */
    List<Medicine> searchMedicines(String keyword);

}
