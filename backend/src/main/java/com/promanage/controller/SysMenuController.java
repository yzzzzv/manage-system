package com.promanage.controller;

import com.promanage.common.Result;
import com.promanage.dto.MenuVO;
import com.promanage.entity.SysPermission;
import com.promanage.service.SysPermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理控制器
 */
@Tag(name = "菜单管理")
@RestController
@RequestMapping("/system/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysPermissionService permissionService;

    @Operation(summary = "获取菜单树")
    @GetMapping("/tree")
    public Result<List<MenuVO>> tree() {
        return Result.success(permissionService.getAllMenuTree());
    }

    @Operation(summary = "获取所有菜单列表")
    @GetMapping("/list")
    public Result<List<SysPermission>> list() {
        return Result.success(permissionService.list());
    }

    @Operation(summary = "获取菜单详情")
    @GetMapping("/{id}")
    public Result<SysPermission> getById(@PathVariable Long id) {
        return Result.success(permissionService.getById(id));
    }

    @Operation(summary = "新增菜单")
    @PostMapping
    public Result<Void> add(@RequestBody SysPermission permission) {
        permissionService.addMenu(permission);
        return Result.success();
    }

    @Operation(summary = "修改菜单")
    @PutMapping
    public Result<Void> update(@RequestBody SysPermission permission) {
        permissionService.updateMenu(permission);
        return Result.success();
    }

    @Operation(summary = "删除菜单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        permissionService.deleteMenu(id);
        return Result.success();
    }
}
