package com.promanage.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 项目成员VO
 */
@Data
public class ProjectMemberVO {

    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 角色
     */
    private String role;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 加入时间
     */
    private LocalDateTime joinTime;
}
