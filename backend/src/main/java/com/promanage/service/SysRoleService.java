package com.promanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.promanage.entity.SysRole;

import java.util.List;

/**
 * 角色Service
 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 根据用户ID获取角色编码列表
     */
    List<String> getRoleCodesByUserId(Long userId);

    /**
     * 根据用户ID获取角色列表
     */
    List<SysRole> getRolesByUserId(Long userId);

    /**
     * 获取所有角色
     */
    List<SysRole> getAllRoles();

    /**
     * 新增角色
     */
    void addRole(SysRole role, List<Long> permissionIds);

    /**
     * 修改角色
     */
    void updateRole(SysRole role, List<Long> permissionIds);

    /**
     * 删除角色
     */
    void deleteRole(Long id);
}
