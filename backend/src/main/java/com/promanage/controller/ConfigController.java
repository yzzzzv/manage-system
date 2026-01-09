package com.promanage.controller;

import com.promanage.common.Result;
import com.promanage.config.AppConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 配置控制器
 */
@Tag(name = "系统配置")
@RestController
@RequestMapping("/config")
@RequiredArgsConstructor
public class ConfigController {

    private final AppConfig appConfig;

    @Operation(summary = "获取系统配置")
    @GetMapping("/app")
    public Result<Map<String, Object>> getAppConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("name", appConfig.getName());
        config.put("shortName", appConfig.getShortName());
        config.put("version", appConfig.getVersion());
        return Result.success(config);
    }
}
