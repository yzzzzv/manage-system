package com.promanage.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 前端路由控制器
 * 处理Vue Router history模式刷新404问题
 */
@Controller
public class ForwardController {

    /**
     * 将前端路由请求转发到index.html
     */
    @GetMapping(value = {
            "/",
            "/login",
            "/dashboard",
            "/project",
            "/project/**",
            "/task",
            "/task/**",
            "/statistics",
            "/finance",
            "/system/**"
    })
    public String forward() {
        return "forward:/index.html";
    }
}
