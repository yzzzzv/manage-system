package com.promanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.promanage.dto.MenuVO;
import com.promanage.entity.SysPermission;

import java.util.List;

/**
 * 权限Service
 */
public interface SysPermissionService extends IService<SysPermission> {

    /**
     * 根据用户ID获取权限编码列表
     */
    List<String> getPermissionsByUserId(Long userId);

    /**
     * 根据用户ID获取菜单树
     */
    List<MenuVO> getMenuTreeByUserId(Long userId);

    /**
     * 获取所有菜单树
     */
    List<MenuVO> getAllMenuTree();

    /**
     * 根据角色ID获取权限ID列表
     */
    List<Long> getPermissionIdsByRoleId(Long roleId);

    /**
     * 新增菜单
     */
    void addMenu(SysPermission permission);

    /**
     * 修改菜单
     */
    void updateMenu(SysPermission permission);

    /**
     * 删除菜单
     */
    void deleteMenu(Long id);
}
