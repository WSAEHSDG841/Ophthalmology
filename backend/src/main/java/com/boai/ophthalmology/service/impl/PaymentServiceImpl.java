package com.boai.ophthalmology.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.boai.ophthalmology.entity.*;
import com.boai.ophthalmology.mapper.*;
import com.boai.ophthalmology.service.IPaymentService;
import com.boai.ophthalmology.vo.PaymentRecordVO;
import com.boai.ophthalmology.vo.PendingPaymentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 缴费 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord>
        implements IPaymentService {

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private ExamApplicationMapper examApplicationMapper;

    @Autowired
    private PrescriptionMapper prescriptionMapper;

    @Autowired
    private ExamItemDictMapper examItemDictMapper;

    @Autowired
    private PrescriptionDetailMapper prescriptionDetailMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @Override
    public List<PendingPaymentVO> getPendingPayments(Long patientId) {
        List<PendingPaymentVO> result = new ArrayList<>();

        // 1. 查询待缴费的预约（挂号费）
        LambdaQueryWrapper<Appointment> appointmentWrapper = new LambdaQueryWrapper<>();
        appointmentWrapper.eq(Appointment::getPatientId, patientId);
        appointmentWrapper.eq(Appointment::getStatus, 1); // 待就诊
        appointmentWrapper.eq(Appointment::getPaymentStatus, 0); // 未缴费
        List<Appointment> appointments = appointmentMapper.selectList(appointmentWrapper);
        for (Appointment appointment : appointments) {
            PendingPaymentVO vo = new PendingPaymentVO();
            vo.setItemId(appointment.getAppointmentId());
            vo.setItemType(1);
            vo.setItemTypeName("挂号费");
            vo.setItemName("预约挂号");
            vo.setItemDesc("预约日期：" + appointment.getAppointmentDate());
            vo.setAmount(new BigDecimal("50.00")); // 固定挂号费
            vo.setRelatedNo(appointment.getAppointmentNo());
            result.add(vo);
        }

        // 2. 查询待缴费的检查申请（检查费）
        List<ExamApplication> examApplications = examApplicationMapper.selectList(
                new LambdaQueryWrapper<ExamApplication>()
                        .eq(ExamApplication::getPatientId, patientId)
                        .eq(ExamApplication::getPaymentStatus, 0) // 未缴费
        );
        for (ExamApplication app : examApplications) {
            PendingPaymentVO vo = new PendingPaymentVO();
            vo.setItemId(app.getApplicationId());
            vo.setItemType(2);
            vo.setItemTypeName("检查费");

            BigDecimal examFee = new BigDecimal("100.00");
            String itemName = "检查项目";
            if (app.getExamItemId() != null) {
                ExamItemDict examItem = examItemDictMapper.selectById(app.getExamItemId());
                if (examItem != null) {
                    examFee = examItem.getPrice();
                    itemName = examItem.getItemName();
                }
            }

            vo.setItemName(itemName);
            vo.setItemDesc("申请单号：" + app.getApplicationNo());
            vo.setAmount(examFee);
            vo.setRelatedNo(app.getApplicationNo());
            result.add(vo);
        }

        // 3. 查询待缴费的处方（药费）
        List<Prescription> prescriptions = prescriptionMapper.selectList(
                new LambdaQueryWrapper<Prescription>()
                        .eq(Prescription::getPatientId, patientId)
                        .eq(Prescription::getPaymentStatus, 0) // 未缴费
        );
        for (Prescription prescription : prescriptions) {
            PendingPaymentVO vo = new PendingPaymentVO();
            vo.setItemId(prescription.getPrescriptionId());
            vo.setItemType(3);
            vo.setItemTypeName("药费");
            vo.setItemName("处方药品");
            vo.setItemDesc("处方编号：" + prescription.getPrescriptionNo());
            vo.setAmount(prescription.getTotalAmount());
            vo.setRelatedNo(prescription.getPrescriptionNo());
            result.add(vo);
        }

        return result;
    }

    @Override
    public List<PaymentRecordVO> getPaymentHistory(Long patientId) {
        LambdaQueryWrapper<PaymentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentRecord::getPatientId, patientId);
        wrapper.orderByDesc(PaymentRecord::getPaymentTime);

        List<PaymentRecord> records = baseMapper.selectList(wrapper);

        List<PaymentRecordVO> voList = new ArrayList<>();
        for (PaymentRecord record : records) {
            PaymentRecordVO vo = new PaymentRecordVO();
            vo.setPaymentId(record.getPaymentId());
            vo.setPaymentNo(record.getPaymentNo());
            vo.setPaymentType(record.getPaymentType());
            vo.setPaymentTypeName(getPaymentTypeName(record.getPaymentType()));
            vo.setRelatedId(record.getRelatedId());
            vo.setRelatedNo(getRelatedNo(record.getPaymentType(), record.getRelatedId()));
            vo.setAmount(record.getAmount());
            vo.setPaymentMethod(record.getPaymentMethod());
            vo.setPaymentMethodName(getPaymentMethodName(record.getPaymentMethod()));
            vo.setPaymentStatus(record.getPaymentStatus());
            vo.setPaymentTime(record.getPaymentTime());
            voList.add(vo);
        }

        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentRecordVO createPayment(Long patientId, Long itemId, Integer itemType, Integer paymentMethod) {
        // 创建缴费记录
        PaymentRecord record = new PaymentRecord();
        record.setPatientId(patientId);
        record.setPaymentType(itemType);
        record.setRelatedId(itemId);
        record.setPaymentMethod(paymentMethod);
        record.setPaymentStatus(1); // 已支付
        record.setOperatorId(patientId); // 患者自己操作
        record.setPaymentTime(LocalDateTime.now());

        // 生成缴费单号：PAY + 日期 + 6位随机数
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = String.format("%06d", new Random().nextInt(1000000));
        record.setPaymentNo("PAY" + dateStr + randomStr);

        // 根据项目类型获取金额并更新缴费状态
        BigDecimal amount = BigDecimal.ZERO;
        switch (itemType) {
            case 1: // 挂号费
                Appointment appointment = appointmentMapper.selectById(itemId);
                if (appointment != null) {
                    amount = new BigDecimal("50.00");
                    appointment.setPaymentStatus(1);
                    appointmentMapper.updateById(appointment);
                }
                break;
            case 2: // 检查费
                ExamApplication examApp = examApplicationMapper.selectById(itemId);
                if (examApp != null) {
                    amount = new BigDecimal("100.00");
                    if (examApp.getExamItemId() != null) {
                        ExamItemDict examItem = examItemDictMapper.selectById(examApp.getExamItemId());
                        if (examItem != null) {
                            amount = examItem.getPrice();
                        }
                    }
                    examApp.setPaymentStatus(1);
                    examApp.setStatus(1); // 更新为待检查
                    examApplicationMapper.updateById(examApp);
                }
                break;
            case 3: // 药费
                Prescription prescription = prescriptionMapper.selectById(itemId);
                if (prescription != null) {
                    amount = prescription.getTotalAmount();

                    // 扣减药品库存
                    LambdaQueryWrapper<PrescriptionDetail> detailWrapper = new LambdaQueryWrapper<>();
                    detailWrapper.eq(PrescriptionDetail::getPrescriptionId, itemId);
                    List<PrescriptionDetail> details = prescriptionDetailMapper.selectList(detailWrapper);

                    for (PrescriptionDetail detail : details) {
                        Medicine medicine = medicineMapper.selectById(detail.getMedicineId());
                        if (medicine != null) {
                            medicine.setStock(medicine.getStock() - detail.getQuantity());
                            medicineMapper.updateById(medicine);
                        }
                    }

                    prescription.setPaymentStatus(1);
                    prescription.setStatus(1); // 更新为待取药
                    prescriptionMapper.updateById(prescription);
                }
                break;
        }

        record.setAmount(amount);
        this.save(record);

        // 构建返回VO
        PaymentRecordVO vo = new PaymentRecordVO();
        vo.setPaymentId(record.getPaymentId());
        vo.setPaymentNo(record.getPaymentNo());
        vo.setPaymentType(record.getPaymentType());
        vo.setPaymentTypeName(getPaymentTypeName(record.getPaymentType()));
        vo.setRelatedId(record.getRelatedId());
        vo.setRelatedNo(getRelatedNo(record.getPaymentType(), record.getRelatedId()));
        vo.setAmount(record.getAmount());
        vo.setPaymentMethod(record.getPaymentMethod());
        vo.setPaymentMethodName(getPaymentMethodName(record.getPaymentMethod()));
        vo.setPaymentStatus(record.getPaymentStatus());
        vo.setPaymentTime(record.getPaymentTime());

        return vo;
    }

    /**
     * 获取缴费类型名称
     */
    private String getPaymentTypeName(Integer type) {
        switch (type) {
            case 1:
                return "挂号费";
            case 2:
                return "检查费";
            case 3:
                return "药费";
            default:
                return "未知";
        }
    }

    /**
     * 获取支付方式名称
     */
    private String getPaymentMethodName(Integer method) {
        switch (method) {
            case 1:
                return "现金";
            case 2:
                return "支付宝";
            case 3:
                return "微信";
            case 4:
                return "银行卡";
            default:
                return "未知";
        }
    }

    /**
     * 获取关联单号
     */
    private String getRelatedNo(Integer type, Long relatedId) {
        switch (type) {
            case 1: // 挂号费
                Appointment appointment = appointmentMapper.selectById(relatedId);
                return appointment != null ? appointment.getAppointmentNo() : "";
            case 2: // 检查费
                ExamApplication examApp = examApplicationMapper.selectById(relatedId);
                return examApp != null ? examApp.getApplicationNo() : "";
            case 3: // 药费
                Prescription prescription = prescriptionMapper.selectById(relatedId);
                return prescription != null ? prescription.getPrescriptionNo() : "";
            default:
                return "";
        }
    }

}
