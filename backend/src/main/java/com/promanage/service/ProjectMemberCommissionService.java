package com.promanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.promanage.common.PageQuery;
import com.promanage.common.PageResult;
import com.promanage.entity.ProjectMemberCommission;

/**
 * 项目成员提成Service
 */
public interface ProjectMemberCommissionService extends IService<ProjectMemberCommission> {

    /**
     * 分页查询项目成员提成
     */
    PageResult<ProjectMemberCommission> pageList(PageQuery query, Long projectId, Integer paymentStatus);

    /**
     * 创建项目成员提成记录
     */
    void createCommission(ProjectMemberCommission commission);

    /**
     * 更新打款状态
     */
    void updatePaymentStatus(Long id, Integer paymentStatus, String paymentRemark);
}
