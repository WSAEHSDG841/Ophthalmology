package com.boai.ophthalmology.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.boai.ophthalmology.entity.Medicine;
import com.boai.ophthalmology.mapper.MedicineMapper;
import com.boai.ophthalmology.service.MedicineService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 药品 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Service
public class MedicineServiceImpl extends ServiceImpl<MedicineMapper, Medicine> implements MedicineService {

    @Override
    public List<Medicine> getActiveMedicines() {
        return this.list(new QueryWrapper<Medicine>()
                .eq("status", 1)
                .orderByAsc("medicine_code"));
    }

    @Override
    public List<Medicine> searchMedicines(String keyword) {
        return this.list(new QueryWrapper<Medicine>()
                .eq("status", 1)
                .and(wrapper -> wrapper
                        .like("medicine_name", keyword)
                        .or()
                        .like("medicine_code", keyword))
                .orderByAsc("medicine_code"));
    }

}
