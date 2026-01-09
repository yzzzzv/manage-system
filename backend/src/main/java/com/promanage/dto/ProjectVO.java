package com.promanage.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 项目VO
 */
@Data
public class ProjectVO {

    private Long id;

    /**
     * 项目名称
     */
    private String name;

    /**
     * 项目描述
     */
    private String description;

    /**
     * 项目封面
     */
    private String cover;

    /**
     * 状态：0-未开始，1-进行中，2-已完成，3-已归档
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 优先级：1-低，2-中，3-高
     */
    private Integer priority;

    /**
     * 优先级名称
     */
    private String priorityName;

    /**
     * 负责人ID
     */
    private Long ownerId;

    /**
     * 负责人名称
     */
    private String ownerName;

    /**
     * 开始时间
     */
    private LocalDate startTime;

    /**
     * 截止时间
     */
    private LocalDate endTime;

    /**
     * 进度百分比
     */
    private Integer progress;

    /**
     * 任务总数
     */
    private Integer taskCount;

    /**
     * 已完成任务数
     */
    private Integer completedTaskCount;

    /**
     * 成员数量
     */
    private Integer memberCount;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 定金
     */
    private BigDecimal deposit;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;
}
