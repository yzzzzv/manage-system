package com.promanage.config;

import cn.dev33.satoken.stp.StpInterface;
import com.promanage.service.SysPermissionService;
import com.promanage.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Sa-Token权限认证实现
 */
@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final SysRoleService roleService;
    private final SysPermissionService permissionService;

    /**
     * 获取用户权限列表
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return permissionService.getPermissionsByUserId(Long.parseLong(loginId.toString()));
    }

    /**
     * 获取用户角色列表
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return roleService.getRoleCodesByUserId(Long.parseLong(loginId.toString()));
    }
}
