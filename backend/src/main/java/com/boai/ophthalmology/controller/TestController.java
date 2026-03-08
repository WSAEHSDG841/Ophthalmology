package com.boai.ophthalmology.controller;

import com.boai.ophthalmology.common.result.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 *
 * @author Boai
 * @since 2024
 */
@RestController
@RequestMapping("/test")
public class TestController {

    /**
     * 测试接口
     */
    @GetMapping("/hello")
    public Result<Map<String, Object>> hello() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "博爱眼科患者诊疗管理系统");
        data.put("version", "1.0.0");
        data.put("status", "running");
        return Result.success("系统运行正常", data);
    }

}
