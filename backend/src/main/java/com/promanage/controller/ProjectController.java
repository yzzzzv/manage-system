package com.promanage.controller;

import com.promanage.common.PageQuery;
import com.promanage.common.PageResult;
import com.promanage.common.Result;
import com.promanage.dto.ProjectVO;
import com.promanage.entity.Project;
import com.promanage.entity.ProjectMember;
import com.promanage.entity.ProjectMemberCommission;
import com.promanage.service.ProjectMemberCommissionService;
import com.promanage.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目管理控制器
 */
@Tag(name = "项目管理")
@RestController
@RequestMapping("/project")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final ProjectMemberCommissionService commissionService;

    @Operation(summary = "分页查询项目")
    @GetMapping("/page")
    public Result<PageResult<ProjectVO>> page(
            PageQuery query, 
            String name, 
            Integer status,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        return Result.success(projectService.pageList(query, name, status, year, month));
    }

    @Operation(summary = "获取我的项目列表")
    @GetMapping("/my")
    public Result<List<ProjectVO>> myProjects() {
        return Result.success(projectService.getMyProjects());
    }

    @Operation(summary = "获取项目详情")
    @GetMapping("/{id}")
    public Result<ProjectVO> getById(@PathVariable Long id) {
        return Result.success(projectService.getDetail(id));
    }

    @Operation(summary = "创建项目")
    @PostMapping
    public Result<Void> create(@RequestBody Project project) {
        projectService.createProject(project);
        return Result.success();
    }

    @Operation(summary = "更新项目")
    @PutMapping
    public Result<Void> update(@RequestBody Project project) {
        projectService.updateProject(project);
        return Result.success();
    }

    @Operation(summary = "删除项目")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        projectService.deleteProject(id);
        return Result.success();
    }

    @Operation(summary = "获取项目成员")
    @GetMapping("/{id}/members")
    public Result<List<?>> getMembers(@PathVariable Long id) {
        return Result.success(projectService.getMembers(id));
    }

    @Operation(summary = "添加项目成员")
    @PostMapping("/{id}/members")
    public Result<Void> addMember(
            @PathVariable Long id,
            @RequestParam Long userId,
            @RequestParam(required = false) String role) {
        projectService.addMember(id, userId, role);
        return Result.success();
    }

    @Operation(summary = "移除项目成员")
    @DeleteMapping("/{id}/members/{userId}")
    public Result<Void> removeMember(@PathVariable Long id, @PathVariable Long userId) {
        projectService.removeMember(id, userId);
        return Result.success();
    }

    @Operation(summary = "更新项目成员信息")
    @PutMapping("/{id}/members/{userId}")
    public Result<Void> updateMember(
            @PathVariable Long id,
            @PathVariable Long userId,
            @RequestBody ProjectMember member) {
        projectService.updateMember(id, userId, member);
        return Result.success();
    }

    @Operation(summary = "分页查询项目成员提成")
    @GetMapping("/commission/page")
    public Result<PageResult<ProjectMemberCommission>> commissionPage(
            PageQuery query,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Integer paymentStatus) {
        return Result.success(commissionService.pageList(query, projectId, paymentStatus));
    }

    @Operation(summary = "创建项目成员提成记录")
    @PostMapping("/commission")
    public Result<Void> createCommission(@RequestBody ProjectMemberCommission commission) {
        commissionService.createCommission(commission);
        return Result.success();
    }

    @Operation(summary = "更新打款状态")
    @PutMapping("/commission/{id}/payment")
    public Result<Void> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam Integer paymentStatus,
            @RequestParam(required = false) String paymentRemark) {
        commissionService.updatePaymentStatus(id, paymentStatus, paymentRemark);
        return Result.success();
    }
}
