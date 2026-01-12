package com.promanage.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.promanage.common.Result;
import com.promanage.entity.Project;
import com.promanage.entity.ProjectMember;
import com.promanage.entity.SysUser;
import com.promanage.entity.Task;
import com.promanage.mapper.ProjectMapper;
import com.promanage.mapper.ProjectMemberMapper;
import com.promanage.mapper.SysUserMapper;
import com.promanage.mapper.TaskMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计分析控制器
 */
@Tag(name = "统计分析")
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final ProjectMapper projectMapper;
    private final TaskMapper taskMapper;
    private final SysUserMapper userMapper;
    private final ProjectMemberMapper memberMapper;

    @Operation(summary = "获取仪表盘数据")
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Long userId = StpUtil.getLoginIdAsLong();
        Map<String, Object> data = new HashMap<>();
        
        // 判断是否为管理员
        List<String> roles = StpUtil.getRoleList();
        boolean isAdmin = roles.contains("admin");
        
        if (isAdmin) {
            // 管理员查看所有项目统计
            data.put("projectCount", projectMapper.selectCount(null));
            
            data.put("projectInProgress", projectMapper.selectCount(
                    new LambdaQueryWrapper<Project>()
                            .eq(Project::getStatus, 1)));
            
            data.put("projectCompleted", projectMapper.selectCount(
                    new LambdaQueryWrapper<Project>()
                            .eq(Project::getStatus, 2)));
        } else {
            // 非管理员根据项目成员统计项目
            List<ProjectMember> members = memberMapper.selectList(
                    new LambdaQueryWrapper<ProjectMember>()
                            .eq(ProjectMember::getUserId, userId));
            
            // 获取用户参与的项目ID
            List<Long> projectIds = members.stream()
                    .map(ProjectMember::getProjectId)
                    .distinct()
                    .collect(Collectors.toList());
            
            if (!projectIds.isEmpty()) {
                data.put("projectCount", projectIds.size());
                
                // 统计进行中的项目数量
                long inProgressCount = projectMapper.selectCount(
                        new LambdaQueryWrapper<Project>()
                                .in(Project::getId, projectIds)
                                .eq(Project::getStatus, 1));
                data.put("projectInProgress", inProgressCount);
                
                // 统计已完成的项目数量
                long completedCount = projectMapper.selectCount(
                        new LambdaQueryWrapper<Project>()
                                .in(Project::getId, projectIds)
                                .eq(Project::getStatus, 2));
                data.put("projectCompleted", completedCount);
                
                // 计算总收益（只算已结算/已打款的提成金额总和）
                BigDecimal totalIncome = members.stream()
                        .filter(m -> m.getPaymentStatus() != null && m.getPaymentStatus() == 1)
                        .map(m -> m.getCommissionAmount() != null ? m.getCommissionAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                data.put("totalIncome", totalIncome);
                
                // 计算已结算金额（已打款的提成金额总和）
                data.put("settledIncome", totalIncome);
                
                // 计算待结算金额（未打款的提成金额总和）
                BigDecimal pendingIncome = members.stream()
                        .filter(m -> m.getPaymentStatus() == null || m.getPaymentStatus() == 0)
                        .map(m -> m.getCommissionAmount() != null ? m.getCommissionAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                data.put("pendingIncome", pendingIncome);
                
                // 计算本月收益（本月打款的提成金额总和）
                LocalDate now = LocalDate.now();
                LocalDate monthStart = now.withDayOfMonth(1);
                BigDecimal monthIncome = members.stream()
                        .filter(m -> m.getPaymentStatus() != null && m.getPaymentStatus() == 1)
                        .filter(m -> m.getPaymentTime() != null && !m.getPaymentTime().toLocalDate().isBefore(monthStart))
                        .map(m -> m.getCommissionAmount() != null ? m.getCommissionAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                data.put("monthIncome", monthIncome);
            } else {
                data.put("projectCount", 0);
                data.put("projectInProgress", 0);
                data.put("projectCompleted", 0);
                data.put("totalIncome", BigDecimal.ZERO);
                data.put("settledIncome", BigDecimal.ZERO);
                data.put("pendingIncome", BigDecimal.ZERO);
                data.put("monthIncome", BigDecimal.ZERO);
            }
        }
        
        // 任务统计
        data.put("taskTotal", taskMapper.selectCount(
                new LambdaQueryWrapper<Task>()
                        .eq(Task::getAssigneeId, userId)));
        
        data.put("taskPending", taskMapper.selectCount(
                new LambdaQueryWrapper<Task>()
                        .eq(Task::getAssigneeId, userId)
                        .eq(Task::getStatus, 0)));
        
        data.put("taskInProgress", taskMapper.selectCount(
                new LambdaQueryWrapper<Task>()
                        .eq(Task::getAssigneeId, userId)
                        .eq(Task::getStatus, 1)));
        
        data.put("taskCompleted", taskMapper.selectCount(
                new LambdaQueryWrapper<Task>()
                        .eq(Task::getAssigneeId, userId)
                        .eq(Task::getStatus, 2)));
        
        data.put("taskOverdue", taskMapper.selectCount(
                new LambdaQueryWrapper<Task>()
                        .eq(Task::getAssigneeId, userId)
                        .eq(Task::getStatus, 3)));
        
        return Result.success(data);
    }

    @Operation(summary = "获取项目状态统计")
    @GetMapping("/project-status")
    public Result<List<Map<String, Object>>> projectStatus() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        Map<Integer, String> statusMap = Map.of(
                0, "未开始", 1, "进行中", 2, "已完成", 3, "已归档"
        );
        
        for (Map.Entry<Integer, String> entry : statusMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("status", entry.getKey());
            item.put("name", entry.getValue());
            item.put("count", projectMapper.selectCount(
                    new LambdaQueryWrapper<Project>()
                            .eq(Project::getStatus, entry.getKey())));
            result.add(item);
        }
        
        return Result.success(result);
    }

    @Operation(summary = "获取任务状态统计")
    @GetMapping("/task-status")
    public Result<List<Map<String, Object>>> taskStatus() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        Map<Integer, String> statusMap = Map.of(
                0, "待处理", 1, "进行中", 2, "已完成", 3, "已延期"
        );
        
        for (Map.Entry<Integer, String> entry : statusMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("status", entry.getKey());
            item.put("name", entry.getValue());
            item.put("count", taskMapper.selectCount(
                    new LambdaQueryWrapper<Task>()
                            .eq(Task::getStatus, entry.getKey())));
            result.add(item);
        }
        
        return Result.success(result);
    }

    @Operation(summary = "获取成员任务分布")
    @GetMapping("/member-tasks")
    public Result<List<Map<String, Object>>> memberTasks() {
        List<SysUser> users = userMapper.selectList(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getStatus, 1)
                        .last("LIMIT 10"));
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (SysUser user : users) {
            Map<String, Object> item = new HashMap<>();
            item.put("userId", user.getId());
            item.put("name", user.getNickname() != null ? user.getNickname() : user.getUsername());
            item.put("taskCount", taskMapper.selectCount(
                    new LambdaQueryWrapper<Task>()
                            .eq(Task::getAssigneeId, user.getId())));
            item.put("completedCount", taskMapper.selectCount(
                    new LambdaQueryWrapper<Task>()
                            .eq(Task::getAssigneeId, user.getId())
                            .eq(Task::getStatus, 2)));
            result.add(item);
        }
        
        return Result.success(result);
    }

    @Operation(summary = "获取近期项目")
    @GetMapping("/recent-projects")
    public Result<List<Project>> recentProjects() {
        List<Project> projects = projectMapper.selectList(
                new LambdaQueryWrapper<Project>()
                        .orderByDesc(Project::getCreateTime)
                        .last("LIMIT 5"));
        
        return Result.success(projects);
    }

    @Operation(summary = "获取财务概览")
    @GetMapping("/finance/overview")
    public Result<Map<String, Object>> financeOverview() {
        Map<String, Object> data = new HashMap<>();
        
        // 查询所有项目
        List<Project> projects = projectMapper.selectList(null);
        
        // 总金额
        BigDecimal totalAmount = projects.stream()
                .map(p -> p.getTotalAmount() != null ? p.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 总定金
        BigDecimal totalDeposit = projects.stream()
                .map(p -> p.getDeposit() != null ? p.getDeposit() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 待收款 = 总金额 - 定金
        BigDecimal pendingAmount = totalAmount.subtract(totalDeposit);
        
        // 项目数量
        long projectCount = projects.size();
        
        data.put("totalAmount", totalAmount);
        data.put("totalDeposit", totalDeposit);
        data.put("pendingAmount", pendingAmount);
        data.put("projectCount", projectCount);
        
        return Result.success(data);
    }

    @Operation(summary = "按月份获取财务统计")
    @GetMapping("/finance/monthly")
    public Result<List<Map<String, Object>>> financeMonthly(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        
        // 默认查询最近一年的数据
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(11).withDayOfMonth(1);
        
        if (year != null && month != null) {
            // 指定月份，查询该月前后6个月
            YearMonth ym = YearMonth.of(year, month);
            startDate = ym.minusMonths(5).atDay(1);
            endDate = ym.plusMonths(6).atEndOfMonth();
        }
        
        List<Project> projects = projectMapper.selectList(
                new LambdaQueryWrapper<Project>()
                        .ge(Project::getCreateTime, startDate)
                        .le(Project::getCreateTime, endDate));
        
        // 按月份分组
        Map<String, BigDecimal[]> monthlyData = new LinkedHashMap<>();
        
        // 初始化月12个月
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            String key = current.getYear() + "-" + String.format("%02d", current.getMonthValue());
            monthlyData.put(key, new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            current = current.plusMonths(1);
        }
        
        // 统计每个月的数据
        for (Project project : projects) {
            if (project.getCreateTime() != null) {
                LocalDate createDate = project.getCreateTime().toLocalDate();
                String key = createDate.getYear() + "-" + String.format("%02d", createDate.getMonthValue());
                if (monthlyData.containsKey(key)) {
                    BigDecimal[] amounts = monthlyData.get(key);
                    amounts[0] = amounts[0].add(project.getTotalAmount() != null ? project.getTotalAmount() : BigDecimal.ZERO);
                    amounts[1] = amounts[1].add(project.getDeposit() != null ? project.getDeposit() : BigDecimal.ZERO);
                }
            }
        }
        
        // 转换为结果列表
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, BigDecimal[]> entry : monthlyData.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("month", entry.getKey());
            item.put("totalAmount", entry.getValue()[0]);
            item.put("deposit", entry.getValue()[1]);
            item.put("pending", entry.getValue()[0].subtract(entry.getValue()[1]));
            result.add(item);
        }
        
        return Result.success(result);
    }

    @Operation(summary = "获取项目金额明细")
    @GetMapping("/finance/projects")
    public Result<List<Map<String, Object>>> financeProjects(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        
        if (year != null && month != null) {
            YearMonth ym = YearMonth.of(year, month);
            LocalDate startDate = ym.atDay(1);
            LocalDate endDate = ym.atEndOfMonth();
            wrapper.ge(Project::getCreateTime, startDate)
                   .le(Project::getCreateTime, endDate);
        }
        
        wrapper.orderByDesc(Project::getCreateTime);
        
        List<Project> projects = projectMapper.selectList(wrapper);
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (Project project : projects) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", project.getId());
            item.put("name", project.getName());
            item.put("status", project.getStatus());
            item.put("totalAmount", project.getTotalAmount() != null ? project.getTotalAmount() : BigDecimal.ZERO);
            item.put("deposit", project.getDeposit() != null ? project.getDeposit() : BigDecimal.ZERO);
            item.put("pending", project.getTotalAmount() != null && project.getDeposit() != null 
                    ? project.getTotalAmount().subtract(project.getDeposit()) 
                    : (project.getTotalAmount() != null ? project.getTotalAmount() : BigDecimal.ZERO));
            item.put("createTime", project.getCreateTime());
            result.add(item);
        }
        
        return Result.success(result);
    }

    @Operation(summary = "获取工时统计概览")
    @GetMapping("/work-hours/overview")
    public Result<Map<String, Object>> workHoursOverview() {
        Map<String, Object> data = new HashMap<>();
        
        // 查询所有任务
        List<Task> tasks = taskMapper.selectList(null);
        
        // 总预估工时
        BigDecimal totalEstimated = tasks.stream()
                .map(t -> t.getEstimatedHours() != null ? t.getEstimatedHours() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 总实际工时
        BigDecimal totalActual = tasks.stream()
                .map(t -> t.getActualHours() != null ? t.getActualHours() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 已完成任务工时
        BigDecimal completedEstimated = tasks.stream()
                .filter(t -> t.getStatus() != null && t.getStatus() == 2)
                .map(t -> t.getEstimatedHours() != null ? t.getEstimatedHours() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal completedActual = tasks.stream()
                .filter(t -> t.getStatus() != null && t.getStatus() == 2)
                .map(t -> t.getActualHours() != null ? t.getActualHours() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 任务数量
        long taskCount = tasks.size();
        long completedCount = tasks.stream().filter(t -> t.getStatus() != null && t.getStatus() == 2).count();
        
        data.put("totalEstimatedHours", totalEstimated);
        data.put("totalActualHours", totalActual);
        data.put("completedEstimatedHours", completedEstimated);
        data.put("completedActualHours", completedActual);
        data.put("taskCount", taskCount);
        data.put("completedTaskCount", completedCount);
        
        // 计算工时偏差（实际 - 预估）
        data.put("hoursDifference", totalActual.subtract(totalEstimated));
        
        return Result.success(data);
    }

    @Operation(summary = "按成员统计工时")
    @GetMapping("/work-hours/by-member")
    public Result<List<Map<String, Object>>> workHoursByMember() {
        List<SysUser> users = userMapper.selectList(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getStatus, 1));
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (SysUser user : users) {
            List<Task> userTasks = taskMapper.selectList(
                    new LambdaQueryWrapper<Task>()
                            .eq(Task::getAssigneeId, user.getId()));
            
            if (userTasks.isEmpty()) {
                continue;
            }
            
            BigDecimal estimatedHours = userTasks.stream()
                    .map(t -> t.getEstimatedHours() != null ? t.getEstimatedHours() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal actualHours = userTasks.stream()
                    .map(t -> t.getActualHours() != null ? t.getActualHours() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Map<String, Object> item = new HashMap<>();
            item.put("userId", user.getId());
            item.put("name", user.getNickname() != null ? user.getNickname() : user.getUsername());
            item.put("taskCount", userTasks.size());
            item.put("estimatedHours", estimatedHours);
            item.put("actualHours", actualHours);
            item.put("difference", actualHours.subtract(estimatedHours));
            result.add(item);
        }
        
        return Result.success(result);
    }

    @Operation(summary = "按项目统计工时")
    @GetMapping("/work-hours/by-project")
    public Result<List<Map<String, Object>>> workHoursByProject() {
        List<Project> projects = projectMapper.selectList(null);
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (Project project : projects) {
            List<Task> projectTasks = taskMapper.selectList(
                    new LambdaQueryWrapper<Task>()
                            .eq(Task::getProjectId, project.getId()));
            
            BigDecimal estimatedHours = projectTasks.stream()
                    .map(t -> t.getEstimatedHours() != null ? t.getEstimatedHours() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal actualHours = projectTasks.stream()
                    .map(t -> t.getActualHours() != null ? t.getActualHours() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            long completedCount = projectTasks.stream()
                    .filter(t -> t.getStatus() != null && t.getStatus() == 2)
                    .count();
            
            Map<String, Object> item = new HashMap<>();
            item.put("projectId", project.getId());
            item.put("projectName", project.getName());
            item.put("status", project.getStatus());
            item.put("taskCount", projectTasks.size());
            item.put("completedCount", completedCount);
            item.put("estimatedHours", estimatedHours);
            item.put("actualHours", actualHours);
            item.put("difference", actualHours.subtract(estimatedHours));
            result.add(item);
        }
        
        return Result.success(result);
    }
}
