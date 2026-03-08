package com.boai.ophthalmology.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.boai.ophthalmology.entity.ExamItemDict;

import java.util.List;

/**
 * 检查项目字典 Service
 *
 * @author Boai
 * @since 2024
 */
public interface ExamItemDictService extends IService<ExamItemDict> {

    /**
     * 获取所有启用状态的检查项目列表
     *
     * @return 检查项目列表
     */
    List<ExamItemDict> getActiveExamItems();

}
