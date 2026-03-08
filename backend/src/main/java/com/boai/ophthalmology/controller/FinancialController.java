package com.boai.ophthalmology.controller;

import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.service.FinancialService;
import com.boai.ophthalmology.vo.FinancialStatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 财务管理 Controller
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/admin/financial")
public class FinancialController {

    @Autowired
    private FinancialService financialService;

    /**
     * 获取财务统计数据
     *
     * @param startDate 开始日期 (yyyy-MM-dd)
     * @param endDate   结束日期 (yyyy-MM-dd)
     * @param type      统计类型：month-月度，year-年度
     * @return 财务统计数据
     */
    @GetMapping("/statistics")
    public Result<FinancialStatisticsVO> getStatistics(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(defaultValue = "month") String type) {
        FinancialStatisticsVO statistics = financialService.getFinancialStatistics(startDate, endDate, type);
        return Result.success(statistics);
    }

}
