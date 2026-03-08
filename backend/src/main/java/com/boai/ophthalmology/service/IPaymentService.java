package com.boai.ophthalmology.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.boai.ophthalmology.entity.PaymentRecord;
import com.boai.ophthalmology.vo.PaymentRecordVO;
import com.boai.ophthalmology.vo.PendingPaymentVO;

import java.util.List;

/**
 * 缴费 Service
 *
 * @author Boai
 * @since 2024
 */
public interface IPaymentService extends IService<PaymentRecord> {

    /**
     * 查询待缴费项目
     *
     * @param patientId 患者ID
     * @return 待缴费项目列表
     */
    List<PendingPaymentVO> getPendingPayments(Long patientId);

    /**
     * 查询缴费历史
     *
     * @param patientId 患者ID
     * @return 缴费记录列表
     */
    List<PaymentRecordVO> getPaymentHistory(Long patientId);

    /**
     * 创建缴费记录
     *
     * @param patientId     患者ID
     * @param itemId        项目ID
     * @param itemType      项目类型
     * @param paymentMethod 支付方式
     * @return 缴费记录
     */
    PaymentRecordVO createPayment(Long patientId, Long itemId, Integer itemType, Integer paymentMethod);

}
