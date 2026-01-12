package com.promanage.dto;

import lombok.Data;

import java.math.BigDecimal;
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
     * 提成比例(%)
     */
    private BigDecimal commissionRate;

    /**
     * 提成金额
     */
    private BigDecimal commissionAmount;

    /**
     * 打款状态：0-未打款，1-已打款
     */
    private Integer paymentStatus;

    /**
     * 打款状态名称
     */
    private String paymentStatusName;

    /**
     * 打款时间
     */
    private LocalDateTime paymentTime;

    /**
     * 打款备注
     */
    private String paymentRemark;

    /**
     * 加入时间
     */
    private LocalDateTime joinTime;
}
