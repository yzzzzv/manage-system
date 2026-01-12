package com.promanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.promanage.common.PageQuery;
import com.promanage.common.PageResult;
import com.promanage.entity.ProjectMemberCommission;
import com.promanage.mapper.ProjectMemberCommissionMapper;
import com.promanage.service.ProjectMemberCommissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 项目成员提成ServiceImpl
 */
@Service
@RequiredArgsConstructor
public class ProjectMemberCommissionServiceImpl extends ServiceImpl<ProjectMemberCommissionMapper, ProjectMemberCommission>
        implements ProjectMemberCommissionService {

    @Override
    public PageResult<ProjectMemberCommission> pageList(PageQuery query, Long projectId, Integer paymentStatus) {
        Page<ProjectMemberCommission> page = new Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<ProjectMemberCommission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(projectId != null, ProjectMemberCommission::getProjectId, projectId);
        wrapper.eq(paymentStatus != null, ProjectMemberCommission::getPaymentStatus, paymentStatus);
        wrapper.orderByDesc(ProjectMemberCommission::getCreateTime);

        Page<ProjectMemberCommission> result = this.page(page, wrapper);
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    @Override
    public void createCommission(ProjectMemberCommission commission) {
        this.save(commission);
    }

    @Override
    public void updatePaymentStatus(Long id, Integer paymentStatus, String paymentRemark) {
        ProjectMemberCommission commission = this.getById(id);
        if (commission != null) {
            commission.setPaymentStatus(paymentStatus);
            commission.setPaymentRemark(paymentRemark);
            if (paymentStatus == 1) {
                commission.setPaymentTime(LocalDateTime.now());
            }
            this.updateById(commission);
        }
    }
}
