package com.boai.ophthalmology.service.impl;

import com.boai.ophthalmology.mapper.MedicineStockInMapper;
import com.boai.ophthalmology.mapper.PaymentRecordMapper;
import com.boai.ophthalmology.service.FinancialService;
import com.boai.ophthalmology.vo.FinancialStatisticsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 财务管理 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Slf4j
@Service
public class FinancialServiceImpl implements FinancialService {

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    @Autowired
    private MedicineStockInMapper medicineStockInMapper;

    @Override
    public FinancialStatisticsVO getFinancialStatistics(String startDate, String endDate, String type) {
        FinancialStatisticsVO vo = new FinancialStatisticsVO();

        // 1. 统计总收入（从缴费记录）
        BigDecimal totalIncome = paymentRecordMapper.sumIncomeByDateRange(startDate, endDate);
        vo.setTotalIncome(totalIncome != null ? totalIncome : BigDecimal.ZERO);

        // 2. 统计总支出（从药品入库记录）
        BigDecimal totalExpense = medicineStockInMapper.selectList(null).stream()
                .filter(stockIn -> {
                    String stockInDate = stockIn.getStockInTime().toLocalDate().toString();
                    return stockInDate.compareTo(startDate) >= 0 && stockInDate.compareTo(endDate) <= 0;
                })
                .map(stockIn -> stockIn.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTotalExpense(totalExpense);
        vo.setMedicinePurchaseExpense(totalExpense);

        // 3. 计算净收益
        vo.setNetProfit(vo.getTotalIncome().subtract(vo.getTotalExpense()));

        // 4. 按类型统计收入
        List<Map<String, Object>> incomeByType = paymentRecordMapper.sumIncomeByType(startDate, endDate);
        BigDecimal registrationIncome = BigDecimal.ZERO;
        BigDecimal examinationIncome = BigDecimal.ZERO;
        BigDecimal medicineIncome = BigDecimal.ZERO;

        for (Map<String, Object> item : incomeByType) {
            Integer paymentType = (Integer) item.get("payment_type");
            BigDecimal total = (BigDecimal) item.get("total");
            if (paymentType == 1) {
                registrationIncome = total;
            } else if (paymentType == 2) {
                examinationIncome = total;
            } else if (paymentType == 3) {
                medicineIncome = total;
            }
        }

        vo.setRegistrationIncome(registrationIncome);
        vo.setExaminationIncome(examinationIncome);
        vo.setMedicineIncome(medicineIncome);

        // 5. 收入趋势
        List<Map<String, Object>> incomeTrend = paymentRecordMapper.getIncomeTrend(startDate, endDate);
        vo.setIncomeTrend(incomeTrend);

        // 6. 支出趋势（简化处理，按日期分组药品入库）
        Map<String, BigDecimal> expenseTrendMap = new HashMap<>();
        medicineStockInMapper.selectList(null).stream()
                .filter(stockIn -> {
                    String stockInDate = stockIn.getStockInTime().toLocalDate().toString();
                    return stockInDate.compareTo(startDate) >= 0 && stockInDate.compareTo(endDate) <= 0;
                })
                .forEach(stockIn -> {
                    String date = stockIn.getStockInTime().toLocalDate().toString();
                    expenseTrendMap.merge(date, stockIn.getTotalAmount(), BigDecimal::add);
                });

        List<Map<String, Object>> expenseTrend = new java.util.ArrayList<>();
        expenseTrendMap.forEach((date, amount) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("date", date);
            item.put("amount", amount);
            expenseTrend.add(item);
        });
        expenseTrend.sort((a, b) -> ((String) a.get("date")).compareTo((String) b.get("date")));
        vo.setExpenseTrend(expenseTrend);

        // 7. 收入分类统计
        List<Map<String, Object>> incomeByCategory = new java.util.ArrayList<>();
        if (registrationIncome.compareTo(BigDecimal.ZERO) > 0) {
            Map<String, Object> item = new HashMap<>();
            item.put("category", "挂号费");
            item.put("amount", registrationIncome);
            incomeByCategory.add(item);
        }
        if (examinationIncome.compareTo(BigDecimal.ZERO) > 0) {
            Map<String, Object> item = new HashMap<>();
            item.put("category", "检查费");
            item.put("amount", examinationIncome);
            incomeByCategory.add(item);
        }
        if (medicineIncome.compareTo(BigDecimal.ZERO) > 0) {
            Map<String, Object> item = new HashMap<>();
            item.put("category", "药费");
            item.put("amount", medicineIncome);
            incomeByCategory.add(item);
        }
        vo.setIncomeByCategory(incomeByCategory);

        // 8. 支出分类统计
        List<Map<String, Object>> expenseByCategory = new java.util.ArrayList<>();
        if (totalExpense.compareTo(BigDecimal.ZERO) > 0) {
            Map<String, Object> item = new HashMap<>();
            item.put("category", "药品采购");
            item.put("amount", totalExpense);
            expenseByCategory.add(item);
        }
        vo.setExpenseByCategory(expenseByCategory);

        return vo;
    }

}
