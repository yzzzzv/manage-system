package com.promanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.promanage.common.PageQuery;
import com.promanage.common.PageResult;
import com.promanage.dto.TaskVO;
import com.promanage.entity.Task;

import java.util.List;
import java.util.Map;

/**
 * 任务Service
 */
public interface TaskService extends IService<Task> {

    /**
     * 分页查询任务
     */
    PageResult<TaskVO> pageList(PageQuery query, Long projectId, Integer status, Long assigneeId);

    /**
     * 获取任务详情
     */
    TaskVO getDetail(Long id);

    /**
     * 创建任务
     */
    void createTask(Task task);

    /**
     * 更新任务
     */
    void updateTask(Task task);

    /**
     * 删除任务
     */
    void deleteTask(Long id);

    /**
     * 更新任务状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 获取看板数据
     */
    Map<Integer, List<TaskVO>> getBoardData(Long projectId);

    /**
     * 获取我的任务列表
     */
    List<TaskVO> getMyTasks(Integer status);

    /**
     * 添加评论
     */
    void addComment(Long taskId, String content);

    /**
     * 获取任务评论
     */
    List<?> getComments(Long taskId);

    /**
     * 获取我的看板数据
     */
    Map<Integer, List<TaskVO>> getMyBoardData();
}
