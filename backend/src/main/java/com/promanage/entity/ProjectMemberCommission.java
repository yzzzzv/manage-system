package com.promanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.promanage.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 项目成员提成实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("project_member_commission")
public class ProjectMemberCommission extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 成员用户ID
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
     * 打款时间
     */
    private LocalDateTime paymentTime;

    /**
     * 打款备注
     */
    private String paymentRemark;
}
