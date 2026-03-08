package com.boai.ophthalmology.controller;

import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.service.IPaymentService;
import com.boai.ophthalmology.vo.PaymentRecordVO;
import com.boai.ophthalmology.vo.PendingPaymentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 缴费控制器
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private IPaymentService paymentService;

    /**
     * 查询待缴费项目
     *
     * @param request 请求对象
     * @return 待缴费项目列表
     */
    @GetMapping("/pending")
    public Result<List<PendingPaymentVO>> getPendingPayments(HttpServletRequest request) {
        Long patientId = (Long) request.getAttribute("userId");
        List<PendingPaymentVO> list = paymentService.getPendingPayments(patientId);
        return Result.success(list);
    }

    /**
     * 前台查询患者待缴费项目
     *
     * @param patientId 患者ID
     * @return 待缴费项目列表
     */
    @GetMapping("/pending/{patientId}")
    public Result<List<PendingPaymentVO>> getPendingPaymentsByPatientId(@PathVariable Long patientId) {
        List<PendingPaymentVO> list = paymentService.getPendingPayments(patientId);
        return Result.success(list);
    }

    /**
     * 前台收费
     *
     * @param itemId        项目ID
     * @param itemType      项目类型
     * @param paymentMethod 支付方式
     * @param patientId     患者ID
     * @return 缴费记录
     */
    @PostMapping("/pay/{patientId}")
    public Result<PaymentRecordVO> createPaymentByReception(
            @PathVariable Long patientId,
            @RequestParam Long itemId,
            @RequestParam Integer itemType,
            @RequestParam Integer paymentMethod) {
        PaymentRecordVO record = paymentService.createPayment(patientId, itemId, itemType, paymentMethod);
        return Result.success("收费成功", record);
    }

    /**
     * 查询缴费历史
     *
     * @param request 请求对象
     * @return 缴费记录列表
     */
    @GetMapping("/history")
    public Result<List<PaymentRecordVO>> getPaymentHistory(HttpServletRequest request) {
        Long patientId = (Long) request.getAttribute("userId");
        List<PaymentRecordVO> list = paymentService.getPaymentHistory(patientId);
        return Result.success(list);
    }

    /**
     * 创建缴费（模拟支付）
     *
     * @param itemId        项目ID
     * @param itemType      项目类型
     * @param paymentMethod 支付方式
     * @param request       请求对象
     * @return 缴费记录
     */
    @PostMapping("/pay")
    public Result<PaymentRecordVO> createPayment(
            @RequestParam Long itemId,
            @RequestParam Integer itemType,
            @RequestParam Integer paymentMethod,
            HttpServletRequest request) {
        Long patientId = (Long) request.getAttribute("userId");
        PaymentRecordVO record = paymentService.createPayment(patientId, itemId, itemType, paymentMethod);
        return Result.success("支付成功", record);
    }

}
