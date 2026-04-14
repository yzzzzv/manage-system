package com.promanage.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.promanage.common.PageQuery;
import com.promanage.common.PageResult;
import com.promanage.dto.ProjectMemberVO;
import com.promanage.dto.ProjectVO;
import com.promanage.entity.Project;
import com.promanage.entity.ProjectMember;
import com.promanage.entity.SysUser;
import com.promanage.entity.Task;
import com.promanage.exception.BusinessException;
import com.promanage.mapper.ProjectMapper;
import com.promanage.mapper.ProjectMemberMapper;
import com.promanage.mapper.SysUserMapper;
import com.promanage.mapper.TaskMapper;
import com.promanage.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 项目Service实现
 */
@Service
@RequiredArgsConstructor
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    private final ProjectMemberMapper memberMapper;
    private final SysUserMapper userMapper;
    private final TaskMapper taskMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final Map<Integer, String> STATUS_MAP = Map.of(
            0, "未开始", 1, "进行中", 2, "已完成", 3, "已归档"
    );

    private static final Map<Integer, String> PRIORITY_MAP = Map.of(
            1, "低", 2, "中", 3, "高"
    );

    private static final Map<String, String> ROLE_MAP = Map.of(
            "owner", "负责人", "admin", "管理员", "member", "成员"
    );

    private static final Map<Integer, String> PAYMENT_STATUS_MAP = Map.of(
            0, "未打款", 1, "已打款"
    );

    @Override
    public PageResult<ProjectVO> pageList(PageQuery query, String name, Integer status, Integer year, Integer month) {
        Page<Project> page = new Page<>(query.getCurrent(), query.getSize());
        
        Long userId = StpUtil.getLoginIdAsLong();
        List<String> roles = StpUtil.getRoleList();
        boolean isAdmin = roles.contains("admin");
        
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        
        // 非管理员只能查看自己作为成员的项目
        if (!isAdmin) {
            // 优化：先查项目 ID（覆盖索引），再查详情
            List<ProjectMember> members = memberMapper.selectList(
                    new LambdaQueryWrapper<ProjectMember>()
                            .eq(ProjectMember::getUserId, userId)
                            .select(ProjectMember::getProjectId));
            
            if (members.isEmpty()) {
                return PageResult.of(page.getCurrent(), page.getSize(), 0L, new ArrayList<>());
            }
            
            List<Long> projectIds = members.stream()
                    .map(ProjectMember::getProjectId)
                    .distinct()
                    .collect(Collectors.toList());
            
            wrapper.in(Project::getId, projectIds);
        }
        
        wrapper.like(StringUtils.hasText(name), Project::getName, name);
        wrapper.eq(status != null, Project::getStatus, status);
        
        // 按月份筛选
        if (year != null && month != null) {
            YearMonth ym = YearMonth.of(year, month);
            LocalDate startDate = ym.atDay(1);
            LocalDate endDate = ym.atEndOfMonth();
            wrapper.ge(Project::getCreateTime, startDate.atStartOfDay());
            wrapper.le(Project::getCreateTime, endDate.atTime(23, 59, 59));
        }
        
        // 深分页优化：超过 100 页使用延迟关联
        if (query.getCurrent() > 100) {
            // 第一步：只查 ID（利用覆盖索引）
            wrapper.select(Project::getId);
            wrapper.orderByDesc(Project::getCreateTime);
            
            Page<Project> tempPage = this.page(new Page<>(query.getCurrent(), query.getSize()), wrapper);
            
            if (tempPage.getRecords().isEmpty()) {
                return PageResult.of(tempPage.getCurrent(), tempPage.getSize(), tempPage.getTotal(), new ArrayList<>());
            }
            
            // 提取 ID 列表
            List<Long> projectIds = tempPage.getRecords().stream()
                    .map(Project::getId)
                    .collect(Collectors.toList());
            
            // 第二步：用 ID 反查完整数据
            wrapper = new LambdaQueryWrapper<>();
            wrapper.in(Project::getId, projectIds);
            wrapper.orderByDesc(Project::getCreateTime);
            
            Page<Project> result = this.page(new Page<>(1, projectIds.size()), wrapper);
            
            List<ProjectVO> voList = result.getRecords().stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
            
            return PageResult.of(tempPage.getCurrent(), tempPage.getSize(), tempPage.getTotal(), voList);
        }
        
        // 普通分页：直接查询
        wrapper.orderByDesc(Project::getCreateTime);
        
        Page<Project> result = this.page(page, wrapper);
        
        List<ProjectVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), voList);
    }

    @Override
    @Cacheable(value = "project", key = "#id", unless = "#result == null")
    public ProjectVO getDetail(Long id) {
        Project project = this.getById(id);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        return convertToVO(project);
    }

    @Override
    @CacheEvict(value = "project", key = "#id")
    public void updateProject(Project project) {
        Project exist = this.getById(project.getId());
        if (exist == null) {
            throw new BusinessException("项目不存在");
        }
        this.updateById(project);
    }

    @Override
    @CacheEvict(value = "project", key = "#id")
    @Transactional(rollbackFor = Exception.class)
    public void deleteProject(Long id) {
        Project exist = this.getById(id);
        if (exist == null) {
            throw new BusinessException("项目不存在");
        }
        
        // 删除项目
        this.removeById(id);
        
        // 删除项目成员
        memberMapper.delete(new LambdaQueryWrapper<ProjectMember>()
                .eq(ProjectMember::getProjectId, id));
        
        // 删除项目任务
        taskMapper.delete(new LambdaQueryWrapper<Task>()
                .eq(Task::getProjectId, id));
    }

    @Override
    public List<ProjectVO> getMyProjects() {
        String cacheKey = "myProjects:" + StpUtil.getLoginIdAsLong();
        List<ProjectVO> cached = (List<ProjectVO>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }
        
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 查询用户参与的项目 ID
        List<ProjectMember> members = memberMapper.selectList(
                new LambdaQueryWrapper<ProjectMember>()
                        .eq(ProjectMember::getUserId, userId));
        
        if (members.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> projectIds = members.stream()
                .map(ProjectMember::getProjectId)
                .collect(Collectors.toList());
        
        List<Project> projects = this.lambdaQuery()
                .in(Project::getId, projectIds)
                .orderByDesc(Project::getCreateTime)
                .list();
        
        List<ProjectVO> voList = projects.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 缓存 10 分钟
        redisTemplate.opsForValue().set(cacheKey, voList, 10, java.util.concurrent.TimeUnit.MINUTES);
        
        return voList;
    }

    @Override
    @CacheEvict(value = "project", key = "#projectId")
    public void addMember(Long projectId, Long userId, String role) {
        // 检查项目是否存在
        Project project = this.getById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        
        // 检查用户是否存在
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 检查是否已经是成员
        long count = memberMapper.selectCount(
                new LambdaQueryWrapper<ProjectMember>()
                        .eq(ProjectMember::getProjectId, projectId)
                        .eq(ProjectMember::getUserId, userId));
        
        if (count > 0) {
            throw new BusinessException("该用户已是项目成员");
        }
        
        ProjectMember member = new ProjectMember();
        member.setProjectId(projectId);
        member.setUserId(userId);
        member.setRole(role != null ? role : "member");
        member.setJoinTime(LocalDateTime.now());
        memberMapper.insert(member);
    }

    @Override
    @CacheEvict(value = "project", key = "#projectId")
    public void removeMember(Long projectId, Long userId) {
        // 不能移除负责人
        Project project = this.getById(projectId);
        if (project != null && project.getOwnerId().equals(userId)) {
            throw new BusinessException("不能移除项目负责人");
        }
        
        memberMapper.delete(new LambdaQueryWrapper<ProjectMember>()
                .eq(ProjectMember::getProjectId, projectId)
                .eq(ProjectMember::getUserId, userId));
    }

    @Override
    @CacheEvict(value = "project", key = "#projectId")
    public void updateMember(Long projectId, Long userId, ProjectMember member) {
        // 查找项目成员
        ProjectMember existMember = memberMapper.selectOne(
                new LambdaQueryWrapper<ProjectMember>()
                        .eq(ProjectMember::getProjectId, projectId)
                        .eq(ProjectMember::getUserId, userId));
        
        if (existMember == null) {
            throw new BusinessException("项目成员不存在");
        }
        
        // 更新提成信息
        if (member.getCommissionRate() != null) {
            existMember.setCommissionRate(member.getCommissionRate());
        }
        if (member.getCommissionAmount() != null) {
            existMember.setCommissionAmount(member.getCommissionAmount());
        }
        if (member.getPaymentStatus() != null) {
            existMember.setPaymentStatus(member.getPaymentStatus());
            if (member.getPaymentStatus() == 1) {
                existMember.setPaymentTime(LocalDateTime.now());
            }
        }
        if (member.getPaymentRemark() != null) {
            existMember.setPaymentRemark(member.getPaymentRemark());
        }
        
        memberMapper.updateById(existMember);
    }

    @Override
    @CacheEvict(value = {"project", "myProjects"}, allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public void createProject(Project project) {
        Long userId = StpUtil.getLoginIdAsLong();
        project.setOwnerId(userId);
        project.setProgress(0);
        this.save(project);
        
        // 添加创建者为项目成员
        ProjectMember member = new ProjectMember();
        member.setProjectId(project.getId());
        member.setUserId(userId);
        member.setRole("owner");
        member.setJoinTime(LocalDateTime.now());
        memberMapper.insert(member);
    }

    @Override
    public List<ProjectMemberVO> getMembers(Long projectId) {
        List<ProjectMember> members = memberMapper.selectList(
                new LambdaQueryWrapper<ProjectMember>()
                        .eq(ProjectMember::getProjectId, projectId));
        
        if (members.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> userIds = members.stream()
                .map(ProjectMember::getUserId)
                .collect(Collectors.toList());
        
        Map<Long, SysUser> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u));
        
        return members.stream().map(m -> {
            ProjectMemberVO vo = new ProjectMemberVO();
            vo.setId(m.getId());
            vo.setUserId(m.getUserId());
            vo.setRole(m.getRole());
            vo.setRoleName(ROLE_MAP.getOrDefault(m.getRole(), "成员"));
            vo.setJoinTime(m.getJoinTime());
            
            // 设置提成信息
            vo.setCommissionRate(m.getCommissionRate());
            vo.setCommissionAmount(m.getCommissionAmount());
            vo.setPaymentStatus(m.getPaymentStatus());
            vo.setPaymentStatusName(PAYMENT_STATUS_MAP.getOrDefault(m.getPaymentStatus(), "未打款"));
            vo.setPaymentTime(m.getPaymentTime());
            vo.setPaymentRemark(m.getPaymentRemark());
            
            SysUser user = userMap.get(m.getUserId());
            if (user != null) {
                vo.setUsername(user.getUsername());
                vo.setNickname(user.getNickname());
                vo.setAvatar(user.getAvatar());
            }
            
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void updateMember(Long projectId, Long userId, ProjectMember member) {
        // 查找项目成员
        ProjectMember existMember = memberMapper.selectOne(
                new LambdaQueryWrapper<ProjectMember>()
                        .eq(ProjectMember::getProjectId, projectId)
                        .eq(ProjectMember::getUserId, userId));
        
        if (existMember == null) {
            throw new BusinessException("项目成员不存在");
        }
        
        // 更新提成信息
        if (member.getCommissionRate() != null) {
            existMember.setCommissionRate(member.getCommissionRate());
        }
        if (member.getCommissionAmount() != null) {
            existMember.setCommissionAmount(member.getCommissionAmount());
        }
        if (member.getPaymentStatus() != null) {
            existMember.setPaymentStatus(member.getPaymentStatus());
            if (member.getPaymentStatus() == 1) {
                existMember.setPaymentTime(LocalDateTime.now());
            }
        }
        if (member.getPaymentRemark() != null) {
            existMember.setPaymentRemark(member.getPaymentRemark());
        }
        
        memberMapper.updateById(existMember);
    }

    private ProjectVO convertToVO(Project project) {
        ProjectVO vo = new ProjectVO();
        BeanUtil.copyProperties(project, vo);
        
        vo.setStatusName(STATUS_MAP.getOrDefault(project.getStatus(), "未知"));
        vo.setPriorityName(PRIORITY_MAP.getOrDefault(project.getPriority(), "中"));
        
        // 获取负责人名称
        if (project.getOwnerId() != null) {
            SysUser owner = userMapper.selectById(project.getOwnerId());
            if (owner != null) {
                vo.setOwnerName(owner.getNickname() != null ? owner.getNickname() : owner.getUsername());
            }
        }
        
        // 获取任务统计
        Long taskCount = taskMapper.selectCount(
                new LambdaQueryWrapper<Task>()
                        .eq(Task::getProjectId, project.getId()));
        vo.setTaskCount(taskCount.intValue());
        
        Long completedCount = taskMapper.selectCount(
                new LambdaQueryWrapper<Task>()
                        .eq(Task::getProjectId, project.getId())
                        .eq(Task::getStatus, 2));
        vo.setCompletedTaskCount(completedCount.intValue());
        
        // 获取成员数量
        Long memberCount = memberMapper.selectCount(
                new LambdaQueryWrapper<ProjectMember>()
                        .eq(ProjectMember::getProjectId, project.getId()));
        vo.setMemberCount(memberCount.intValue());
        
        return vo;
    }
}
