package com.boai.ophthalmology.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.boai.ophthalmology.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 缴费记录 Mapper
 *
 * @author Boai
 * @since 2024
 */
@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {

    /**
     * 统计指定日期范围内的收入总额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM payment_record " +
            "WHERE payment_status = 1 " +
            "AND DATE(payment_time) >= #{startDate} " +
            "AND DATE(payment_time) <= #{endDate}")
    BigDecimal sumIncomeByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /**
     * 按缴费类型统计收入
     */
    @Select("SELECT payment_type, COALESCE(SUM(amount), 0) as total " +
            "FROM payment_record " +
            "WHERE payment_status = 1 " +
            "AND DATE(payment_time) >= #{startDate} " +
            "AND DATE(payment_time) <= #{endDate} " +
            "GROUP BY payment_type")
    List<Map<String, Object>> sumIncomeByType(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /**
     * 按日期统计收入趋势
     */
    @Select("SELECT DATE(payment_time) as date, COALESCE(SUM(amount), 0) as amount " +
            "FROM payment_record " +
            "WHERE payment_status = 1 " +
            "AND DATE(payment_time) >= #{startDate} " +
            "AND DATE(payment_time) <= #{endDate} " +
            "GROUP BY DATE(payment_time) " +
            "ORDER BY date")
    List<Map<String, Object>> getIncomeTrend(@Param("startDate") String startDate, @Param("endDate") String endDate);

}
