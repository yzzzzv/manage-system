package com.promanage.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.promanage.dto.MenuVO;
import com.promanage.entity.SysPermission;
import com.promanage.exception.BusinessException;
import com.promanage.mapper.SysPermissionMapper;
import com.promanage.service.SysPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限Service实现
 */
@Service
@RequiredArgsConstructor
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {

    @Override
    public List<String> getPermissionsByUserId(Long userId) {
        return baseMapper.selectPermissionCodesByUserId(userId);
    }

    @Override
    public List<MenuVO> getMenuTreeByUserId(Long userId) {
        List<SysPermission> menus = baseMapper.selectMenusByUserId(userId);
        return buildMenuTree(menus, 0L);
    }

    @Override
    public List<MenuVO> getAllMenuTree() {
        List<SysPermission> all = this.lambdaQuery()
                .eq(SysPermission::getStatus, 1)
                .orderByAsc(SysPermission::getSort)
                .list();
        return buildMenuTree(all, 0L);
    }

    @Override
    public List<Long> getPermissionIdsByRoleId(Long roleId) {
        return baseMapper.selectPermissionIdsByRoleId(roleId);
    }

    @Override
    public void addMenu(SysPermission permission) {
        this.save(permission);
    }

    @Override
    public void updateMenu(SysPermission permission) {
        SysPermission exist = this.getById(permission.getId());
        if (exist == null) {
            throw new BusinessException("菜单不存在");
        }
        this.updateById(permission);
    }

    @Override
    public void deleteMenu(Long id) {
        // 检查是否有子菜单
        long count = this.lambdaQuery()
                .eq(SysPermission::getParentId, id)
                .count();
        
        if (count > 0) {
            throw new BusinessException("存在子菜单，无法删除");
        }
        
        this.removeById(id);
    }

    /**
     * 构建菜单树
     */
    private List<MenuVO> buildMenuTree(List<SysPermission> menus, Long parentId) {
        List<MenuVO> tree = new ArrayList<>();
        
        for (SysPermission menu : menus) {
            if (menu.getParentId().equals(parentId)) {
                MenuVO vo = new MenuVO();
                BeanUtil.copyProperties(menu, vo);
                vo.setChildren(buildMenuTree(menus, menu.getId()));
                tree.add(vo);
            }
        }
        
        return tree;
    }
}
