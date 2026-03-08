package com.boai.ophthalmology.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.boai.ophthalmology.common.exception.BusinessException;
import com.boai.ophthalmology.common.result.ResultCode;
import com.boai.ophthalmology.common.utils.JwtUtil;
import com.boai.ophthalmology.config.JwtConfig;
import com.boai.ophthalmology.dto.LoginDTO;
import com.boai.ophthalmology.entity.SysUser;
import com.boai.ophthalmology.mapper.SysUserMapper;
import com.boai.ophthalmology.service.SysUserService;
import com.boai.ophthalmology.util.PasswordUtil;
import com.boai.ophthalmology.vo.LoginVO;
import com.boai.ophthalmology.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户 Service 实现类
 *
 * @author Boai
 * @since 2024
 */
@Slf4j
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Autowired
    private JwtConfig jwtConfig;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 1. 根据用户名查询用户
        SysUser user = getUserByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.LOGIN_ERROR);
        }

        // 2. 验证密码
        if (!PasswordUtil.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.LOGIN_ERROR);
        }

        // 3. 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }

        // 4. 生成 Token
        String token = JwtUtil.generateToken(
                user.getUserId(),
                user.getUsername(),
                user.getRoleType(),
                jwtConfig.getSecret(),
                jwtConfig.getExpire()
        );

        // 5. 构建返回结果
        UserVO userVO = BeanUtil.copyProperties(user, UserVO.class);

        return LoginVO.builder()
                .token(token)
                .userInfo(userVO)
                .build();
    }

    @Override
    public SysUser getUserByUsername(String username) {
        return this.getOne(new QueryWrapper<SysUser>().eq("username", username));
    }

    @Override
    public void registerPatient(com.boai.ophthalmology.dto.RegisterDTO registerDTO) {
        // 检查用户名是否已存在
        if (getUserByUsername(registerDTO.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }

        // 检查手机号是否已存在
        QueryWrapper<SysUser> phoneWrapper = new QueryWrapper<>();
        phoneWrapper.eq("phone", registerDTO.getPhone());
        if (this.count(phoneWrapper) > 0) {
            throw new BusinessException("手机号已被注册");
        }

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(PasswordUtil.encode(registerDTO.getPassword()));
        user.setRealName(registerDTO.getRealName());
        user.setPhone(registerDTO.getPhone());
        user.setIdCard(registerDTO.getIdCard());
        user.setGender(registerDTO.getGender());
        user.setRoleType(1); // 1-患者
        user.setStatus(1); // 1-启用

        this.save(user);
    }

}
