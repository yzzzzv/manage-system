package com.promanage.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.promanage.common.PageQuery;
import com.promanage.common.PageResult;
import com.promanage.dto.TaskCommentVO;
import com.promanage.dto.TaskVO;
import com.promanage.entity.Project;
import com.promanage.entity.SysNotice;
import com.promanage.entity.SysUser;
import com.promanage.entity.Task;
import com.promanage.entity.TaskComment;
import com.promanage.exception.BusinessException;
import com.promanage.mapper.ProjectMapper;
import com.promanage.mapper.SysUserMapper;
import com.promanage.mapper.TaskCommentMapper;
import com.promanage.mapper.TaskMapper;
import com.promanage.service.SysNoticeService;
import com.promanage.service.SysRoleService;
import com.promanage.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务 Service 实现
 */
@Service
@RequiredArgsConstructor
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    private final ProjectMapper projectMapper;
    private final SysUserMapper userMapper;
    private final TaskCommentMapper commentMapper;
    private final SysRoleService roleService;
    private final RabbitTemplate rabbitTemplate;
    private final SysNoticeService sysNoticeService;

    private static final Map<Integer, String> STATUS_MAP = Map.of(
            0, "待处理", 1, "进行中", 2, "已完成", 3, "已延期"
    );

    private static final Map<Integer, String> PRIORITY_MAP = Map.of(
            1, "低", 2, "中", 3, "高"
    );

    @Override
    public PageResult<TaskVO> pageList(PageQuery query, Long projectId, Integer status, Long assigneeId) {
        Page<Task> page = new Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(projectId != null, Task::getProjectId, projectId);
        wrapper.eq(status != null, Task::getStatus, status);
        wrapper.eq(assigneeId != null, Task::getAssigneeId, assigneeId);
        wrapper.eq(Task::getParentId, 0L); // 只查询主任务
        
        // 根据角色权限过滤任务
        Long userId = StpUtil.getLoginIdAsLong();
        List<String> roleCodes = roleService.getRoleCodesByUserId(userId);
        
        // 如果不是管理员，只显示分配给自己的任务
        if (!roleCodes.contains("admin")) {
            wrapper.eq(Task::getAssigneeId, userId);
        }
        
        wrapper.orderByDesc(Task::getCreateTime);
        
        Page<Task> result = this.page(page, wrapper);
        
        List<TaskVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), voList);
    }

    @Override
    public TaskVO getDetail(Long id) {
        Task task = this.getById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        
        TaskVO vo = convertToVO(task);
        
        // 获取子任务
        List<Task> children = this.lambdaQuery()
                .eq(Task::getParentId, id)
                .orderByAsc(Task::getSort)
                .list();
        
        vo.setChildren(children.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));
        
        return vo;
    }

    @Override
    public void createTask(Task task) {
        // 检查项目是否存在
        Project project = projectMapper.selectById(task.getProjectId());
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        
        if (task.getParentId() == null) {
            task.setParentId(0L);
        }
        
        Long currentUserId = StpUtil.getLoginIdAsLong();
        task.setCreatorId(currentUserId);
        this.save(task);
        
        // 创建通知给负责人
        if (task.getAssigneeId() != null && !task.getAssigneeId().equals(currentUserId)) {
            SysNotice notice = new SysNotice();
            notice.setSenderId(currentUserId);
            notice.setReceiverId(task.getAssigneeId());
            notice.setType(1);
            notice.setTitle("新任务通知");
            notice.setContent("您被分配了一个新任务：" + task.getTitle());
            notice.setRelatedId(task.getId());
            notice.setCreateTime(LocalDateTime.now());
            sysNoticeService.save(notice);
        }
        
        // 更新项目进度
        updateProjectProgress(task.getProjectId());
    }

    @Override
    public void updateTask(Task task) {
        Task exist = this.getById(task.getId());
        if (exist == null) {
            throw new BusinessException("任务不存在");
        }
        
        this.updateById(task);
        
        // 更新项目进度
        updateProjectProgress(exist.getProjectId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(Long id) {
        Task exist = this.getById(id);
        if (exist == null) {
            throw new BusinessException("任务不存在");
        }
        
        // 删除子任务
        this.remove(new LambdaQueryWrapper<Task>()
                .eq(Task::getParentId, id));
        
        // 删除任务
        this.removeById(id);
        
        // 删除评论
        commentMapper.delete(new LambdaQueryWrapper<TaskComment>()
                .eq(TaskComment::getTaskId, id));
        
        // 更新项目进度
        updateProjectProgress(exist.getProjectId());
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Task task = this.getById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        
        Integer oldStatus = task.getStatus();
        task.setStatus(status);
        this.updateById(task);
        
        // 获取当前用户 ID
        Long currentUserId = StpUtil.getLoginIdAsLong();
        
        // 通知负责人（如果操作者不是负责人）
        if (!task.getAssigneeId().equals(currentUserId)) {
            SysNotice notice = new SysNotice();
            notice.setSenderId(currentUserId);
            notice.setReceiverId(task.getAssigneeId());
            notice.setType(1);
            notice.setTitle("任务状态变更");
            notice.setContent("任务 " + task.getTitle() + " 的状态已从 " +
                STATUS_MAP.get(oldStatus) + " 变更为 " + STATUS_MAP.get(status));
            notice.setRelatedId(task.getId());
            notice.setCreateTime(LocalDateTime.now());
            sysNoticeService.save(notice);
        }
        
        // 通知项目负责人（如果负责人操作且状态变为已完成）
        if (status == 2 && task.getAssigneeId().equals(currentUserId)) {
            Project project = projectMapper.selectById(task.getProjectId());
            if (project != null && project.getOwnerId() != null && !project.getOwnerId().equals(currentUserId)) {
                SysNotice notice = new SysNotice();
                notice.setSenderId(currentUserId);
                notice.setReceiverId(project.getOwnerId());
                notice.setType(4);
                notice.setTitle("任务已完成");
                notice.setContent("任务 " + task.getTitle() + " 已被标记为已完成");
                notice.setRelatedId(task.getId());
                notice.setCreateTime(LocalDateTime.now());
                sysNoticeService.save(notice);
            }
        }
        
        // 更新项目进度
        updateProjectProgress(task.getProjectId());
    }

    @Override
    public Map<Integer, List<TaskVO>> getBoardData(Long projectId) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getProjectId, projectId);
        wrapper.eq(Task::getParentId, 0L);
        wrapper.orderByAsc(Task::getSort);
        
        List<Task> tasks = this.list(wrapper);
        
        Map<Integer, List<TaskVO>> boardData = new LinkedHashMap<>();
        boardData.put(0, new ArrayList<>()); // 待处理
        boardData.put(1, new ArrayList<>()); // 进行中
        boardData.put(2, new ArrayList<>()); // 已完成
        boardData.put(3, new ArrayList<>()); // 已延期
        
        for (Task task : tasks) {
            TaskVO vo = convertToVO(task);
            boardData.get(task.getStatus()).add(vo);
        }
        
        return boardData;
    }

    @Override
    public List<TaskVO> getMyTasks(Integer status) {
        Long userId = StpUtil.getLoginIdAsLong();
        
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getAssigneeId, userId);
        wrapper.eq(status != null, Task::getStatus, status);
        wrapper.orderByDesc(Task::getCreateTime);
        
        List<Task> tasks = this.list(wrapper);
        
        return tasks.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public Map<Integer, List<TaskVO>> getMyBoardData() {
        Long userId = StpUtil.getLoginIdAsLong();
        
        List<Task> tasks = this.lambdaQuery()
                .eq(Task::getAssigneeId, userId)
                .orderByAsc(Task::getSort)
                .orderByDesc(Task::getCreateTime)
                .list();
        
        Map<Integer, List<TaskVO>> boardData = new LinkedHashMap<>();
        boardData.put(0, new ArrayList<>()); // 待处理
        boardData.put(1, new ArrayList<>()); // 进行中
        boardData.put(2, new ArrayList<>()); // 已完成
        boardData.put(3, new ArrayList<>()); // 已延期
        
        for (Task task : tasks) {
            TaskVO vo = convertToVO(task);
            boardData.get(task.getStatus()).add(vo);
        }
        
        return boardData;
    }

    @Override
    public void addComment(Long taskId, String content) {
        Task task = this.getById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        
        TaskComment comment = new TaskComment();
        comment.setTaskId(taskId);
        comment.setUserId(StpUtil.getLoginIdAsLong());
        comment.setContent(content);
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);
    }

    @Override
    public List<TaskCommentVO> getComments(Long taskId) {
        List<TaskComment> comments = commentMapper.selectList(
                new LambdaQueryWrapper<TaskComment>()
                        .eq(TaskComment::getTaskId, taskId)
                        .orderByDesc(TaskComment::getCreateTime));
        
        if (comments.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> userIds = comments.stream()
                .map(TaskComment::getUserId)
                .distinct()
                .collect(Collectors.toList());
        
        Map<Long, SysUser> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u));
        
        return comments.stream().map(c -> {
            TaskCommentVO vo = new TaskCommentVO();
            vo.setId(c.getId());
            vo.setTaskId(c.getTaskId());
            vo.setUserId(c.getUserId());
            vo.setContent(c.getContent());
            vo.setCreateTime(c.getCreateTime());
            
            SysUser user = userMap.get(c.getUserId());
            if (user != null) {
                vo.setUsername(user.getUsername());
                vo.setNickname(user.getNickname());
                vo.setAvatar(user.getAvatar());
            }
            
            return vo;
        }).collect(Collectors.toList());
    }

    private TaskVO convertToVO(Task task) {
        TaskVO vo = new TaskVO();
        BeanUtil.copyProperties(task, vo);
        
        vo.setStatusName(STATUS_MAP.getOrDefault(task.getStatus(), "未知"));
        vo.setPriorityName(PRIORITY_MAP.getOrDefault(task.getPriority(), "中"));
        
        // 获取项目名称
        if (task.getProjectId() != null) {
            Project project = projectMapper.selectById(task.getProjectId());
            if (project != null) {
                vo.setProjectName(project.getName());
            }
        }
        
        // 获取负责人信息
        if (task.getAssigneeId() != null) {
            SysUser assignee = userMapper.selectById(task.getAssigneeId());
            if (assignee != null) {
                vo.setAssigneeName(assignee.getNickname() != null ? assignee.getNickname() : assignee.getUsername());
                vo.setAssigneeAvatar(assignee.getAvatar());
            }
        }
        
        // 获取评论数量
        Long commentCount = commentMapper.selectCount(
                new LambdaQueryWrapper<TaskComment>()
                        .eq(TaskComment::getTaskId, task.getId()));
        vo.setCommentCount(commentCount.intValue());
        
        return vo;
    }

    private void updateProjectProgress(Long projectId) {
        Long totalCount = this.lambdaQuery()
                .eq(Task::getProjectId, projectId)
                .count();
        
        if (totalCount == 0) {
            return;
        }
        
        Long completedCount = this.lambdaQuery()
                .eq(Task::getProjectId, projectId)
                .eq(Task::getStatus, 2)
                .count();
        
        int progress = (int) (completedCount * 100 / totalCount);
        
        Project project = new Project();
        project.setId(projectId);
        project.setProgress(progress);
        
        // 自动更新项目状态
        if (progress == 100) {
            project.setStatus(2); // 已完成
        } else if (progress > 0) {
            project.setStatus(1); // 进行中
        }
        
        projectMapper.updateById(project);
    }
}
