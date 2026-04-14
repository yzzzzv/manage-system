package com.promanage.service.impl;

import cn.dev33.satoken.secure.BCrypt;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.promanage.common.PageQuery;
import com.promanage.common.PageResult;
import com.promanage.dto.*;
import com.promanage.entity.SysUser;
import com.promanage.entity.SysUserRole;
import com.promanage.exception.BusinessException;
import com.promanage.mapper.SysUserMapper;
import com.promanage.mapper.SysUserRoleMapper;
import com.promanage.service.SysPermissionService;
import com.promanage.service.SysRoleService;
import com.promanage.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.List;

/**
 * 用户Service实现
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleService roleService;
    private final SysPermissionService permissionService;

    @Override
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        SysUser user = this.lambdaQuery()
                .eq(SysUser::getUsername, request.getUsername())
                .one();

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        System.out.println(BCrypt.hashpw(request.getPassword()));
        // 校验密码
        if (!BCrypt.checkpw(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
//123132
        // 检查状态
        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }

        // 登录
        StpUtil.login(user.getId());

        // 获取角色和权限
        List<String> roles = roleService.getRoleCodesByUserId(user.getId());
        List<String> permissions = permissionService.getPermissionsByUserId(user.getId());

        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setToken(StpUtil.getTokenValue());
        response.setRoles(roles);
        response.setPermissions(permissions);

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {
        // 检查用户名是否存在
        long count = this.lambdaQuery()
                .eq(SysUser::getUsername, request.getUsername())
                .count();

        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(BCrypt.hashpw(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(1);
        this.save(user);

        // 分配默认角色（普通成员）
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(3L);
        userRoleMapper.insert(userRole);
    }

    @Override
    public UserInfoResponse getCurrentUserInfo() {
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = this.getById(userId);

        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        UserInfoResponse response = new UserInfoResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setGender(user.getGender());
        response.setRoles(roleService.getRoleCodesByUserId(userId));
        response.setPermissions(permissionService.getPermissionsByUserId(userId));
        response.setMenus(permissionService.getMenuTreeByUserId(userId));

        return response;
    }

    @Override
    public PageResult<SysUser> pageList(PageQuery query, String username, Integer status) {
        Page<SysUser> page = new Page<>(query.getCurrent(), query.getSize());

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(username), SysUser::getUsername, username);
        wrapper.eq(status != null, SysUser::getStatus, status);
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> result = this.page(page, wrapper);

        // 清除密码
        result.getRecords().forEach(u -> u.setPassword(null));

        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUser(SysUser user, Long roleId) {
        // 检查用户名是否存在
        long count = this.lambdaQuery()
                .eq(SysUser::getUsername, user.getUsername())
                .count();

        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 加密密码
        user.setPassword(BCrypt.hashpw(user.getPassword()));
        this.save(user);

        // 分配角色
        if (roleId != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(roleId);
            userRoleMapper.insert(userRole);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(SysUser user, Long roleId) {
        // 检查用户是否存在
        SysUser existUser = this.getById(user.getId());
        if (existUser == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查用户名是否重复
        long count = this.lambdaQuery()
                .eq(SysUser::getUsername, user.getUsername())
                .ne(SysUser::getId, user.getId())
                .count();

        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 如果密码为空，则不修改密码
        if (!StringUtils.hasText(user.getPassword())) {
            user.setPassword(null);
        } else {
            user.setPassword(BCrypt.hashpw(user.getPassword()));
        }

        this.updateUserById(user);

        // 更新角色
        if (roleId != null) {
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                    .eq(SysUserRole::getUserId, user.getId()));

            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(roleId);
            userRoleMapper.insert(userRole);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        // 不能删除管理员
        if (id == 1L) {
            throw new BusinessException("不能删除管理员账号");
        }

        this.removeById(id);
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, id));
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        // 不能禁用管理员
        if (id == 1L && status == 0) {
            throw new BusinessException("不能禁用管理员账号");
        }

        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        this.updateUserById(user);
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = this.getById(userId);
        
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 校验原密码
        if (!BCrypt.checkpw(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        // 更新密码
        user.setPassword(BCrypt.hashpw(request.getNewPassword()));
        this.updateUserById(user);
    }

    @Override
    public List<SysUser> listAllUsers() {
        List<SysUser> users = this.lambdaQuery()
                .eq(SysUser::getStatus, 1)
                .orderByAsc(SysUser::getId)
                .list();
        
        // 清除密码
        users.forEach(u -> u.setPassword(null));
        
        return users;
    }

    @Cacheable(value = "user", key = "#userId", unless = "#result == null")
    public SysUser getById(Long userId) {
        return super.getById(userId);
    }

    @CachePut(value = "user", key = "#user.id")
    public SysUser updateUserById(SysUser user) {
        super.updateById(user);
        return user;
    }

    @CacheEvict(value = "user", key = "#id")
    public boolean removeById(Serializable id) {
        return super.removeById(id);
    }
}
