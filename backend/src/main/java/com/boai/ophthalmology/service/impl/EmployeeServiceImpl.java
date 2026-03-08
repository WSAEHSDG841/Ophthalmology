package com.boai.ophthalmology.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.boai.ophthalmology.common.exception.BusinessException;
import com.boai.ophthalmology.common.result.ResultCode;
import com.boai.ophthalmology.dto.EmployeeDTO;
import com.boai.ophthalmology.entity.Department;
import com.boai.ophthalmology.entity.DoctorInfo;
import com.boai.ophthalmology.entity.SysUser;
import com.boai.ophthalmology.mapper.DepartmentMapper;
import com.boai.ophthalmology.mapper.DoctorInfoMapper;
import com.boai.ophthalmology.mapper.SysUserMapper;
import com.boai.ophthalmology.service.EmployeeService;
import com.boai.ophthalmology.util.PasswordUtil;
import com.boai.ophthalmology.vo.EmployeeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 员工管理 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Slf4j
@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private DoctorInfoMapper doctorInfoMapper;

    @Autowired
    private DepartmentMapper departmentMapper;

    @Override
    public Page<EmployeeVO> getEmployeePage(Integer current, Integer size, String keyword, Integer roleType, Integer status) {
        // 构建查询条件
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();

        // 排除患者（只查询员工）
        queryWrapper.ne("role_type", 1);

        // 关键词搜索
        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.and(wrapper -> wrapper
                    .like("real_name", keyword)
                    .or().like("username", keyword)
                    .or().like("phone", keyword)
            );
        }

        // 角色类型筛选
        if (roleType != null) {
            queryWrapper.eq("role_type", roleType);
        }

        // 状态筛选
        if (status != null) {
            queryWrapper.eq("status", status);
        }

        // 排序
        queryWrapper.orderByDesc("create_time");

        // 分页查询
        Page<SysUser> page = new Page<>(current, size);
        Page<SysUser> userPage = sysUserMapper.selectPage(page, queryWrapper);

        // 转换为 VO
        Page<EmployeeVO> voPage = new Page<>(current, size);
        voPage.setTotal(userPage.getTotal());

        List<EmployeeVO> voList = new ArrayList<>();
        for (SysUser user : userPage.getRecords()) {
            EmployeeVO vo = BeanUtil.copyProperties(user, EmployeeVO.class);

            // 如果是医生，查询医生信息
            if (user.getRoleType() == 2) {
                DoctorInfo doctorInfo = doctorInfoMapper.selectById(user.getUserId());
                if (doctorInfo != null) {
                    vo.setDeptId(doctorInfo.getDeptId());
                    vo.setTitle(doctorInfo.getTitle());
                    vo.setSpecialty(doctorInfo.getSpecialty());
                    vo.setWorkSchedule(doctorInfo.getWorkSchedule());
                    vo.setConsultationFee(doctorInfo.getConsultationFee());
                    vo.setMaxAppointments(doctorInfo.getMaxAppointments());

                    // 查询科室名称
                    if (doctorInfo.getDeptId() != null) {
                        Department department = departmentMapper.selectById(doctorInfo.getDeptId());
                        if (department != null) {
                            vo.setDeptName(department.getDeptName());
                        }
                    }
                }
            }

            voList.add(vo);
        }

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public EmployeeVO getEmployeeById(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        EmployeeVO vo = BeanUtil.copyProperties(user, EmployeeVO.class);

        // 如果是医生，查询医生信息
        if (user.getRoleType() == 2) {
            DoctorInfo doctorInfo = doctorInfoMapper.selectById(userId);
            if (doctorInfo != null) {
                vo.setDeptId(doctorInfo.getDeptId());
                vo.setTitle(doctorInfo.getTitle());
                vo.setSpecialty(doctorInfo.getSpecialty());
                vo.setWorkSchedule(doctorInfo.getWorkSchedule());
                vo.setConsultationFee(doctorInfo.getConsultationFee());
                vo.setMaxAppointments(doctorInfo.getMaxAppointments());

                // 查询科室名称
                if (doctorInfo.getDeptId() != null) {
                    Department department = departmentMapper.selectById(doctorInfo.getDeptId());
                    if (department != null) {
                        vo.setDeptName(department.getDeptName());
                    }
                }
            }
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addEmployee(EmployeeDTO employeeDTO) {
        // 1. 检查用户名是否已存在
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", employeeDTO.getUsername());
        if (sysUserMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException(ResultCode.USER_EXIST);
        }

        // 2. 检查手机号是否已存在
        if (StrUtil.isNotBlank(employeeDTO.getPhone())) {
            queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("phone", employeeDTO.getPhone());
            if (sysUserMapper.selectCount(queryWrapper) > 0) {
                throw new BusinessException(400, "手机号已存在");
            }
        }

        // 3. 创建用户
        SysUser user = new SysUser();
        user.setUsername(employeeDTO.getUsername());
        user.setPassword(PasswordUtil.encode(employeeDTO.getPassword()));
        user.setRealName(employeeDTO.getRealName());
        user.setPhone(employeeDTO.getPhone());
        user.setIdCard(employeeDTO.getIdCard());
        user.setGender(employeeDTO.getGender());
        user.setBirthDate(employeeDTO.getBirthDate());
        user.setAddress(employeeDTO.getAddress());
        user.setRoleType(employeeDTO.getRoleType());
        user.setStatus(employeeDTO.getStatus() != null ? employeeDTO.getStatus() : 1);

        sysUserMapper.insert(user);

        // 4. 如果是医生，创建医生信息
        if (employeeDTO.getRoleType() == 2) {
            if (employeeDTO.getDeptId() == null) {
                throw new BusinessException(400, "医生必须指定所属科室");
            }

            DoctorInfo doctorInfo = new DoctorInfo();
            doctorInfo.setDoctorId(user.getUserId());
            doctorInfo.setDeptId(employeeDTO.getDeptId());
            doctorInfo.setTitle(employeeDTO.getTitle());
            doctorInfo.setSpecialty(employeeDTO.getSpecialty());
            doctorInfo.setWorkSchedule(employeeDTO.getWorkSchedule());
            doctorInfo.setConsultationFee(employeeDTO.getConsultationFee() != null ? employeeDTO.getConsultationFee() : java.math.BigDecimal.ZERO);
            doctorInfo.setMaxAppointments(employeeDTO.getMaxAppointments() != null ? employeeDTO.getMaxAppointments() : 50);

            doctorInfoMapper.insert(doctorInfo);
        }

        return user.getUserId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEmployee(Long userId, EmployeeDTO employeeDTO) {
        // 1. 检查用户是否存在
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 2. 检查用户名是否被其他用户占用
        if (StrUtil.isNotBlank(employeeDTO.getUsername()) && !employeeDTO.getUsername().equals(user.getUsername())) {
            QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("username", employeeDTO.getUsername());
            queryWrapper.ne("user_id", userId);
            if (sysUserMapper.selectCount(queryWrapper) > 0) {
                throw new BusinessException(ResultCode.USER_EXIST);
            }
        }

        // 3. 检查手机号是否被其他用户占用
        if (StrUtil.isNotBlank(employeeDTO.getPhone()) && !employeeDTO.getPhone().equals(user.getPhone())) {
            QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("phone", employeeDTO.getPhone());
            queryWrapper.ne("user_id", userId);
            if (sysUserMapper.selectCount(queryWrapper) > 0) {
                throw new BusinessException(400, "手机号已被其他用户使用");
            }
        }

        // 4. 更新用户信息
        user.setRealName(employeeDTO.getRealName());
        user.setPhone(employeeDTO.getPhone());
        user.setIdCard(employeeDTO.getIdCard());
        user.setGender(employeeDTO.getGender());
        user.setBirthDate(employeeDTO.getBirthDate());
        user.setAddress(employeeDTO.getAddress());
        if (employeeDTO.getStatus() != null) {
            user.setStatus(employeeDTO.getStatus());
        }

        // 如果提供了新密码，则更新密码
        if (StrUtil.isNotBlank(employeeDTO.getPassword())) {
            user.setPassword(PasswordUtil.encode(employeeDTO.getPassword()));
        }

        sysUserMapper.updateById(user);

        // 5. 如果是医生，更新医生信息
        if (user.getRoleType() == 2) {
            DoctorInfo doctorInfo = doctorInfoMapper.selectById(userId);
            if (doctorInfo == null) {
                // 如果医生信息不存在，创建新的
                if (employeeDTO.getDeptId() == null) {
                    throw new BusinessException(400, "医生必须指定所属科室");
                }
                doctorInfo = new DoctorInfo();
                doctorInfo.setDoctorId(userId);
                doctorInfo.setDeptId(employeeDTO.getDeptId());
                doctorInfo.setTitle(employeeDTO.getTitle());
                doctorInfo.setSpecialty(employeeDTO.getSpecialty());
                doctorInfo.setWorkSchedule(employeeDTO.getWorkSchedule());
                doctorInfo.setConsultationFee(employeeDTO.getConsultationFee() != null ? employeeDTO.getConsultationFee() : java.math.BigDecimal.ZERO);
                doctorInfo.setMaxAppointments(employeeDTO.getMaxAppointments() != null ? employeeDTO.getMaxAppointments() : 50);
                doctorInfoMapper.insert(doctorInfo);
            } else {
                // 更新医生信息
                if (employeeDTO.getDeptId() != null) {
                    doctorInfo.setDeptId(employeeDTO.getDeptId());
                }
                if (StrUtil.isNotBlank(employeeDTO.getTitle())) {
                    doctorInfo.setTitle(employeeDTO.getTitle());
                }
                if (StrUtil.isNotBlank(employeeDTO.getSpecialty())) {
                    doctorInfo.setSpecialty(employeeDTO.getSpecialty());
                }
                if (StrUtil.isNotBlank(employeeDTO.getWorkSchedule())) {
                    doctorInfo.setWorkSchedule(employeeDTO.getWorkSchedule());
                }
                if (employeeDTO.getConsultationFee() != null) {
                    doctorInfo.setConsultationFee(employeeDTO.getConsultationFee());
                }
                if (employeeDTO.getMaxAppointments() != null) {
                    doctorInfo.setMaxAppointments(employeeDTO.getMaxAppointments());
                }
                doctorInfoMapper.updateById(doctorInfo);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEmployee(Long userId) {
        // 1. 检查用户是否存在
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 2. 不能删除院长账号
        if (user.getRoleType() == 5) {
            throw new BusinessException(400, "不能删除院长账号");
        }

        // 3. 删除用户（级联删除会自动删除医生信息）
        sysUserMapper.deleteById(userId);
    }

    @Override
    public void updateEmployeeStatus(Long userId, Integer status) {
        // 1. 检查用户是否存在
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 2. 不能禁用院长账号
        if (user.getRoleType() == 5 && status == 0) {
            throw new BusinessException(400, "不能禁用院长账号");
        }

        // 3. 更新状态
        user.setStatus(status);
        sysUserMapper.updateById(user);
    }

}
