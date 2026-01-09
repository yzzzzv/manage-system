package com.promanage;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 项目管理平台启动类
 */
@SpringBootApplication
@MapperScan("com.promanage.mapper")
public class ProManageApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProManageApplication.class, args);
        System.out.println("====== ProManage 项目管理平台启动成功 ======");
    }
}
