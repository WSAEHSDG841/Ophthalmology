package com.boai.ophthalmology.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.boai.ophthalmology.entity.ExamItemDict;
import com.boai.ophthalmology.mapper.ExamItemDictMapper;
import com.boai.ophthalmology.service.ExamItemDictService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 检查项目字典 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Service
public class ExamItemDictServiceImpl extends ServiceImpl<ExamItemDictMapper, ExamItemDict> implements ExamItemDictService {

    @Override
    public List<ExamItemDict> getActiveExamItems() {
        return this.list(new QueryWrapper<ExamItemDict>()
                .eq("status", 1)
                .orderByAsc("item_code"));
    }

}
