package com.promanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.promanage.common.PageQuery;
import com.promanage.common.PageResult;
import com.promanage.dto.ChangePasswordRequest;
import com.promanage.dto.LoginRequest;
import com.promanage.dto.LoginResponse;
import com.promanage.dto.RegisterRequest;
import com.promanage.dto.UserInfoResponse;
import com.promanage.entity.SysUser;

import java.util.List;

/**
 * 用户Service
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);

    /**
     * 用户注册
     */
    void register(RegisterRequest request);

    /**
     * 获取当前用户信息
     */
    UserInfoResponse getCurrentUserInfo();

    /**
     * 分页查询用户
     */
    PageResult<SysUser> pageList(PageQuery query, String username, Integer status);

    /**
     * 新增用户
     */
    void addUser(SysUser user, Long roleId);

    /**
     * 修改用户
     */
    void updateUser(SysUser user, Long roleId);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 修改用户状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 修改密码
     */
    void changePassword(ChangePasswordRequest request);

    /**
     * 获取所有用户列表
     */
    List<SysUser> listAllUsers();
}
