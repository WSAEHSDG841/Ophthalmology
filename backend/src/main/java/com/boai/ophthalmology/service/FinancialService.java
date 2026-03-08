package com.boai.ophthalmology.service;

import com.boai.ophthalmology.vo.FinancialStatisticsVO;

/**
 * 财务管理 Service
 *
 * @author Boai
 * @since 2024
 */
public interface FinancialService {

    /**
     * 获取财务统计数据
     *
     * @param startDate 开始日期 (yyyy-MM-dd)
     * @param endDate   结束日期 (yyyy-MM-dd)
     * @param type      统计类型：month-月度，year-年度
     * @return 财务统计数据
     */
    FinancialStatisticsVO getFinancialStatistics(String startDate, String endDate, String type);

}
