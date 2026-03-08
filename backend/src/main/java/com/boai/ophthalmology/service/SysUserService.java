package com.boai.ophthalmology.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.boai.ophthalmology.dto.LoginDTO;
import com.boai.ophthalmology.entity.SysUser;
import com.boai.ophthalmology.vo.LoginVO;

/**
 * 用户 Service
 *
 * @author Boai
 * @since 2024
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return 登录结果
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    SysUser getUserByUsername(String username);

    /**
     * 患者注册
     *
     * @param registerDTO 注册信息
     */
    void registerPatient(com.boai.ophthalmology.dto.RegisterDTO registerDTO);

}
