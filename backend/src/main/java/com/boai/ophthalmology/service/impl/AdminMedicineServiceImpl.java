package com.boai.ophthalmology.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.common.exception.BusinessException;
import com.boai.ophthalmology.common.result.ResultCode;
import com.boai.ophthalmology.dto.MedicineStockInDTO;
import com.boai.ophthalmology.entity.Medicine;
import com.boai.ophthalmology.entity.MedicineStockIn;
import com.boai.ophthalmology.entity.PrescriptionDetail;
import com.boai.ophthalmology.entity.SysUser;
import com.boai.ophthalmology.mapper.MedicineMapper;
import com.boai.ophthalmology.mapper.MedicineStockInMapper;
import com.boai.ophthalmology.mapper.PrescriptionDetailMapper;
import com.boai.ophthalmology.mapper.SysUserMapper;
import com.boai.ophthalmology.service.AdminMedicineService;
import com.boai.ophthalmology.vo.MedicineStockInVO;
import com.boai.ophthalmology.vo.MedicineVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 院长端药品管理 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Slf4j
@Service
public class AdminMedicineServiceImpl implements AdminMedicineService {

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private MedicineStockInMapper medicineStockInMapper;

    @Autowired
    private PrescriptionDetailMapper prescriptionDetailMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public Page<MedicineVO> getMedicinePage(Integer current, Integer size, String keyword, Integer status, String stockStatus) {
        // 构建查询条件
        QueryWrapper<Medicine> queryWrapper = new QueryWrapper<>();

        // 关键词搜索
        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.and(wrapper -> wrapper
                    .like("medicine_name", keyword)
                    .or().like("medicine_code", keyword)
            );
        }

        // 状态筛选
        if (status != null) {
            queryWrapper.eq("status", status);
        }

        // 排序
        queryWrapper.orderByDesc("create_time");

        // 分页查询
        Page<Medicine> page = new Page<>(current, size);
        Page<Medicine> medicinePage = medicineMapper.selectPage(page, queryWrapper);

        // 转换为 VO
        Page<MedicineVO> voPage = new Page<>(current, size);
        voPage.setTotal(medicinePage.getTotal());

        List<MedicineVO> voList = new ArrayList<>();
        for (Medicine medicine : medicinePage.getRecords()) {
            MedicineVO vo = BeanUtil.copyProperties(medicine, MedicineVO.class);

            // 库存状态筛选
            if (StrUtil.isNotBlank(stockStatus)) {
                String currentStockStatus = vo.getStockStatus();
                if ("normal".equals(stockStatus) && !"正常".equals(currentStockStatus)) {
                    continue;
                }
                if ("warning".equals(stockStatus) && !"预警".equals(currentStockStatus)) {
                    continue;
                }
                if ("out".equals(stockStatus) && !"缺货".equals(currentStockStatus)) {
                    continue;
                }
            }

            voList.add(vo);
        }

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public MedicineVO getMedicineById(Long medicineId) {
        Medicine medicine = medicineMapper.selectById(medicineId);
        if (medicine == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        return BeanUtil.copyProperties(medicine, MedicineVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stockIn(MedicineStockInDTO dto, Long operatorId) {
        // 检查药品是否存在
        Medicine medicine = medicineMapper.selectById(dto.getMedicineId());
        if (medicine == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 创建入库记录
        MedicineStockIn stockIn = new MedicineStockIn();
        BeanUtil.copyProperties(dto, stockIn);

        // 生成入库单号
        stockIn.setStockInNo("SI" + DateUtil.format(LocalDateTime.now(), "yyyyMMddHHmmss") + IdUtil.randomUUID().substring(0, 4));

        // 计算入库总额
        BigDecimal totalAmount = dto.getUnitPrice().multiply(new BigDecimal(dto.getQuantity()));
        stockIn.setTotalAmount(totalAmount);

        stockIn.setOperatorId(operatorId);
        stockIn.setStockInTime(LocalDateTime.now());

        medicineStockInMapper.insert(stockIn);

        // 更新药品库存
        medicine.setStockQuantity(medicine.getStockQuantity() + dto.getQuantity());
        medicineMapper.updateById(medicine);

        log.info("药品入库成功：药品ID={}, 入库数量={}, 操作员ID={}", dto.getMedicineId(), dto.getQuantity(), operatorId);
    }

    @Override
    public Page<MedicineStockInVO> getStockInPage(Integer current, Integer size, Long medicineId, String startDate, String endDate) {
        // 构建查询条件
        QueryWrapper<MedicineStockIn> queryWrapper = new QueryWrapper<>();

        // 药品ID筛选
        if (medicineId != null) {
            queryWrapper.eq("medicine_id", medicineId);
        }

        // 日期范围筛选
        if (StrUtil.isNotBlank(startDate)) {
            queryWrapper.ge("stock_in_time", startDate + " 00:00:00");
        }
        if (StrUtil.isNotBlank(endDate)) {
            queryWrapper.le("stock_in_time", endDate + " 23:59:59");
        }

        // 排序
        queryWrapper.orderByDesc("stock_in_time");

        // 分页查询
        Page<MedicineStockIn> page = new Page<>(current, size);
        Page<MedicineStockIn> stockInPage = medicineStockInMapper.selectPage(page, queryWrapper);

        // 转换为 VO
        Page<MedicineStockInVO> voPage = new Page<>(current, size);
        voPage.setTotal(stockInPage.getTotal());

        List<MedicineStockInVO> voList = new ArrayList<>();
        for (MedicineStockIn stockIn : stockInPage.getRecords()) {
            MedicineStockInVO vo = BeanUtil.copyProperties(stockIn, MedicineStockInVO.class);

            // 查询药品信息
            Medicine medicine = medicineMapper.selectById(stockIn.getMedicineId());
            if (medicine != null) {
                vo.setMedicineCode(medicine.getMedicineCode());
                vo.setMedicineName(medicine.getMedicineName());
                vo.setSpecification(medicine.getSpecification());
                vo.setUnit(medicine.getUnit());
            }

            // 查询操作员信息
            SysUser operator = sysUserMapper.selectById(stockIn.getOperatorId());
            if (operator != null) {
                vo.setOperatorName(operator.getRealName());
            }

            voList.add(vo);
        }

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public Page<Object> getSalesPage(Integer current, Integer size, Long medicineId, String startDate, String endDate) {
        // 构建查询条件
        QueryWrapper<PrescriptionDetail> queryWrapper = new QueryWrapper<>();

        // 药品ID筛选
        if (medicineId != null) {
            queryWrapper.eq("medicine_id", medicineId);
        }

        // 日期范围筛选（通过create_time）
        if (StrUtil.isNotBlank(startDate)) {
            queryWrapper.ge("create_time", startDate + " 00:00:00");
        }
        if (StrUtil.isNotBlank(endDate)) {
            queryWrapper.le("create_time", endDate + " 23:59:59");
        }

        // 排序
        queryWrapper.orderByDesc("create_time");

        // 分页查询
        Page<PrescriptionDetail> page = new Page<>(current, size);
        Page<PrescriptionDetail> detailPage = prescriptionDetailMapper.selectPage(page, queryWrapper);

        // 转换为 Map 格式
        Page<Object> voPage = new Page<>(current, size);
        voPage.setTotal(detailPage.getTotal());

        List<Object> voList = new ArrayList<>();
        for (PrescriptionDetail detail : detailPage.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("detailId", detail.getDetailId());
            map.put("prescriptionId", detail.getPrescriptionId());
            map.put("medicineId", detail.getMedicineId());
            map.put("quantity", detail.getQuantity());
            map.put("unitPrice", detail.getUnitPrice());
            map.put("totalPrice", detail.getTotalPrice());
            map.put("dosage", detail.getDosage());
            map.put("frequency", detail.getFrequency());
            map.put("duration", detail.getDuration());
            map.put("createTime", detail.getCreateTime());

            // 查询药品信息
            Medicine medicine = medicineMapper.selectById(detail.getMedicineId());
            if (medicine != null) {
                map.put("medicineCode", medicine.getMedicineCode());
                map.put("medicineName", medicine.getMedicineName());
                map.put("specification", medicine.getSpecification());
                map.put("unit", medicine.getUnit());
            }

            voList.add(map);
        }

        voPage.setRecords(voList);
        return voPage;
    }

}
