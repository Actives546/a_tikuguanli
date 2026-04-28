package com.tikuguanli.controller;

import com.tikuguanli.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/hello")
    public Result<String> hello() {
        return Result.success("Hello, 题库管理系统!");
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "题库管理系统");
        info.put("version", "1.0.0");
        info.put("status", "运行正常");
        info.put("description", "这是一个基于SpringBoot + Vue3的题库管理系统");
        return Result.success(info);
    }

    @PostMapping("/echo")
    public Result<Map<String, Object>> echo(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("original", params);
        result.put("timestamp", System.currentTimeMillis());
        result.put("message", "后端已收到请求");
        return Result.success(result);
    }
}