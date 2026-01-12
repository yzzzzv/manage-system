package com.promanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.promanage.common.PageQuery;
import com.promanage.common.PageResult;
import com.promanage.dto.ProjectVO;
import com.promanage.entity.Project;
import com.promanage.entity.ProjectMember;

import java.util.List;

/**
 * 项目Service
 */
public interface ProjectService extends IService<Project> {

    /**
     * 分页查询项目
     */
    PageResult<ProjectVO> pageList(PageQuery query, String name, Integer status, Integer year, Integer month);

    /**
     * 获取项目详情
     */
    ProjectVO getDetail(Long id);

    /**
     * 创建项目
     */
    void createProject(Project project);

    /**
     * 更新项目
     */
    void updateProject(Project project);

    /**
     * 删除项目
     */
    void deleteProject(Long id);

    /**
     * 获取我的项目列表
     */
    List<ProjectVO> getMyProjects();

    /**
     * 添加项目成员
     */
    void addMember(Long projectId, Long userId, String role);

    /**
     * 移除项目成员
     */
    void removeMember(Long projectId, Long userId);

    /**
     * 获取项目成员列表
     */
    List<?> getMembers(Long projectId);

    /**
     * 更新项目成员信息
     */
    void updateMember(Long projectId, Long userId, ProjectMember member);
}
