package com.boai.ophthalmology.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置类
 *
 * @author Boai
 * @since 2024
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /**
     * 密钥
     */
    private String secret;

    /**
     * 过期时间（秒）
     */
    private Long expire;

    /**
     * Header 名称
     */
    private String header;

}
