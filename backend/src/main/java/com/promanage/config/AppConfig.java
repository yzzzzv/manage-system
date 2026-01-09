package com.promanage.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 应用配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppConfig {
    
    /**
     * 系统名称
     */
    private String name;
    
    /**
     * 简称
     */
    private String shortName;
    
    /**
     * 版本
     */
    private String version;
}
