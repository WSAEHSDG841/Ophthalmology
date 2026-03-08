package com.boai.ophthalmology;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 博爱眼科患者诊疗管理系统 - 主启动类
 *
 * @author Boai
 * @since 2024
 */
@SpringBootApplication
@MapperScan("com.boai.ophthalmology.mapper")
public class OphthalmologyApplication {

    public static void main(String[] args) {
        SpringApplication.run(OphthalmologyApplication.class, args);
        System.out.println("========================================");
        System.out.println("博爱眼科患者诊疗管理系统启动成功！");
        System.out.println("========================================");
    }

}
