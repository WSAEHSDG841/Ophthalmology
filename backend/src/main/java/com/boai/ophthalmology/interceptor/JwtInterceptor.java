package com.boai.ophthalmology.interceptor;

import com.alibaba.fastjson.JSON;
import com.boai.ophthalmology.common.result.Result;
import com.boai.ophthalmology.common.result.ResultCode;
import com.boai.ophthalmology.common.utils.JwtUtil;
import com.boai.ophthalmology.config.JwtConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT 拦截器
 *
 * @author Boai
 * @since 2024
 */
@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtConfig jwtConfig;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 打印请求信息
        log.info("========== JWT 拦截器 ==========");
        log.info("请求路径: {}", request.getRequestURI());
        log.info("请求方法: {}", request.getMethod());
        log.info("配置的 Header 名称: {}", jwtConfig.getHeader());

        // 打印所有请求头
        java.util.Enumeration<String> headerNames = request.getHeaderNames();
        log.info("所有请求头:");
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String headerValue = request.getHeader(headerName);
            log.info("  {} = {}", headerName, headerValue);
        }

        // 1. 从请求头中获取 Token
        String token = request.getHeader(jwtConfig.getHeader());
        log.info("获取到的 Token: {}", token);

        // 2. 验证 Token
        if (token == null || token.isEmpty()) {
            log.warn("Token 为空，拒绝访问");
            writeErrorResponse(response, ResultCode.UNAUTHORIZED);
            return false;
        }

        // 3. 验证 Token 是否有效
        if (!JwtUtil.validateToken(token, jwtConfig.getSecret())) {
            log.warn("Token 无效或已过期，拒绝访问");
            writeErrorResponse(response, ResultCode.TOKEN_EXPIRED);
            return false;
        }

        // 4. 将用户信息存入请求属性中，供后续使用
        Long userId = JwtUtil.getUserIdFromToken(token, jwtConfig.getSecret());
        String username = JwtUtil.getUsernameFromToken(token, jwtConfig.getSecret());
        Integer roleType = JwtUtil.getRoleTypeFromToken(token, jwtConfig.getSecret());

        log.info("Token 验证成功，用户: {} (ID: {}, 角色: {})", username, userId, roleType);

        request.setAttribute("userId", userId);
        request.setAttribute("username", username);
        request.setAttribute("roleType", roleType);

        return true;
    }

    /**
     * 写入错误响应
     */
    private void writeErrorResponse(HttpServletResponse response, ResultCode resultCode) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        Result<Void> result = Result.error(resultCode);
        response.getWriter().write(JSON.toJSONString(result));
    }

}
