package com.boai.ophthalmology.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.boai.ophthalmology.dto.PrescriptionDTO;
import com.boai.ophthalmology.entity.Medicine;
import com.boai.ophthalmology.entity.Prescription;
import com.boai.ophthalmology.entity.PrescriptionDetail;
import com.boai.ophthalmology.mapper.PrescriptionMapper;
import com.boai.ophthalmology.service.MedicineService;
import com.boai.ophthalmology.service.IPrescriptionDetailService;
import com.boai.ophthalmology.service.IPrescriptionService;
import com.boai.ophthalmology.vo.PrescriptionVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * 处方 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Service
public class PrescriptionServiceImpl extends ServiceImpl<PrescriptionMapper, Prescription>
        implements IPrescriptionService {

    @Autowired
    private IPrescriptionDetailService prescriptionDetailService;

    @Autowired
    private MedicineService medicineService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PrescriptionVO createPrescription(PrescriptionDTO dto, Long doctorId) {
        // 创建处方主表
        Prescription prescription = new Prescription();
        BeanUtils.copyProperties(dto, prescription);
        prescription.setDoctorId(doctorId);

        // 设置处方类型，默认为西药
        if (prescription.getPrescriptionType() == null) {
            prescription.setPrescriptionType(1);
        }

        // 生成处方编号：PRE + 日期 + 6位随机数
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = String.format("%06d", new Random().nextInt(1000000));
        prescription.setPrescriptionNo("PRE" + dateStr + randomStr);

        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PrescriptionDTO.PrescriptionDetailDTO detailDTO : dto.getDetails()) {
            Medicine medicine = medicineService.getById(detailDTO.getMedicineId());
            if (medicine == null) {
                throw new RuntimeException("药品不存在：" + detailDTO.getMedicineId());
            }
            // 检查库存
            if (medicine.getStock() < detailDTO.getQuantity()) {
                throw new RuntimeException("药品库存不足：" + medicine.getMedicineName());
            }
            BigDecimal subtotal = medicine.getPrice().multiply(new BigDecimal(detailDTO.getQuantity()));
            totalAmount = totalAmount.add(subtotal);
        }
        prescription.setTotalAmount(totalAmount);

        // 初始状态：待缴费
        prescription.setStatus(0);
        prescription.setPaymentStatus(0);

        // 保存处方主表
        this.save(prescription);

        // 保存处方明细
        for (PrescriptionDTO.PrescriptionDetailDTO detailDTO : dto.getDetails()) {
            Medicine medicine = medicineService.getById(detailDTO.getMedicineId());

            PrescriptionDetail detail = new PrescriptionDetail();
            detail.setPrescriptionId(prescription.getPrescriptionId());
            detail.setMedicineId(detailDTO.getMedicineId());
            detail.setQuantity(detailDTO.getQuantity());
            detail.setUnitPrice(medicine.getPrice());
            detail.setTotalPrice(medicine.getPrice().multiply(new BigDecimal(detailDTO.getQuantity())));
            detail.setDosage(detailDTO.getDosage());

            prescriptionDetailService.save(detail);
        }

        // 查询并返回详情
        return baseMapper.selectPrescriptionById(prescription.getPrescriptionId());
    }

    @Override
    public java.util.List<PrescriptionVO> getPendingDispensePrescriptions() {
        return baseMapper.selectPendingDispensePrescriptions();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dispensePrescription(Long prescriptionId) {
        Prescription prescription = this.getById(prescriptionId);
        if (prescription == null) {
            throw new RuntimeException("处方不存在");
        }
        if (prescription.getStatus() != 1) {
            throw new RuntimeException("处方状态不正确");
        }
        prescription.setStatus(2); // 2-已发药
        this.updateById(prescription);
    }

}
