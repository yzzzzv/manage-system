package com.promanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 项目成员实体
 */
@Data
@TableName("project_member")
public class ProjectMember implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 角色：owner-负责人，admin-管理员，member-成员
     */
    private String role;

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

    /**
     * 加入时间
     */
    private LocalDateTime joinTime;
}
