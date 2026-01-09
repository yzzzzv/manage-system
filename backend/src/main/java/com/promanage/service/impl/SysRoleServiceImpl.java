package com.promanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.promanage.entity.SysRole;
import com.promanage.entity.SysRolePermission;
import com.promanage.exception.BusinessException;
import com.promanage.mapper.SysRoleMapper;
import com.promanage.mapper.SysRolePermissionMapper;
import com.promanage.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色Service实现
 */
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRolePermissionMapper rolePermissionMapper;

    @Override
    public List<String> getRoleCodesByUserId(Long userId) {
        return baseMapper.selectRoleCodesByUserId(userId);
    }

    @Override
    public List<SysRole> getRolesByUserId(Long userId) {
        return baseMapper.selectRolesByUserId(userId);
    }

    @Override
    public List<SysRole> getAllRoles() {
        return this.lambdaQuery()
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getSort)
                .list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRole(SysRole role, List<Long> permissionIds) {
        // 检查角色编码是否存在
        long count = this.lambdaQuery()
                .eq(SysRole::getRoleCode, role.getRoleCode())
                .count();
        
        if (count > 0) {
            throw new BusinessException("角色编码已存在");
        }
        
        this.save(role);
        
        // 保存角色权限
        saveRolePermissions(role.getId(), permissionIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(SysRole role, List<Long> permissionIds) {
        // 检查角色是否存在
        SysRole existRole = this.getById(role.getId());
        if (existRole == null) {
            throw new BusinessException("角色不存在");
        }
        
        // 检查角色编码是否重复
        long count = this.lambdaQuery()
                .eq(SysRole::getRoleCode, role.getRoleCode())
                .ne(SysRole::getId, role.getId())
                .count();
        
        if (count > 0) {
            throw new BusinessException("角色编码已存在");
        }
        
        this.updateById(role);
        
        // 更新角色权限
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, role.getId()));
        saveRolePermissions(role.getId(), permissionIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        // 不能删除超级管理员角色
        if (id == 1L) {
            throw new BusinessException("不能删除超级管理员角色");
        }
        
        this.removeById(id);
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, id));
    }

    private void saveRolePermissions(Long roleId, List<Long> permissionIds) {
        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Long permissionId : permissionIds) {
                SysRolePermission rp = new SysRolePermission();
                rp.setRoleId(roleId);
                rp.setPermissionId(permissionId);
                rolePermissionMapper.insert(rp);
            }
        }
    }
}
