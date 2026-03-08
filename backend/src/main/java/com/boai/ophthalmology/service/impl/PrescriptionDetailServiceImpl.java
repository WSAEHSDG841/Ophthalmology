package com.boai.ophthalmology.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.boai.ophthalmology.entity.PrescriptionDetail;
import com.boai.ophthalmology.mapper.PrescriptionDetailMapper;
import com.boai.ophthalmology.service.IPrescriptionDetailService;
import org.springframework.stereotype.Service;

/**
 * 处方明细 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Service
public class PrescriptionDetailServiceImpl extends ServiceImpl<PrescriptionDetailMapper, PrescriptionDetail>
        implements IPrescriptionDetailService {

}
