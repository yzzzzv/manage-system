package com.promanage.controller;

import com.promanage.common.PageQuery;
import com.promanage.common.PageResult;
import com.promanage.common.Result;
import com.promanage.dto.TaskVO;
import com.promanage.entity.Task;
import com.promanage.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 任务管理控制器
 */
@Tag(name = "任务管理")
@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @Operation(summary = "分页查询任务")
    @GetMapping("/page")
    public Result<PageResult<TaskVO>> page(
            PageQuery query,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long assigneeId) {
        return Result.success(taskService.pageList(query, projectId, status, assigneeId));
    }

    @Operation(summary = "获取我的任务")
    @GetMapping("/my")
    public Result<List<TaskVO>> myTasks(@RequestParam(required = false) Integer status) {
        return Result.success(taskService.getMyTasks(status));
    }

    @Operation(summary = "获取看板数据")
    @GetMapping("/board/{projectId}")
    public Result<Map<Integer, List<TaskVO>>> board(@PathVariable Long projectId) {
        return Result.success(taskService.getBoardData(projectId));
    }

    @Operation(summary = "获取我的看板数据")
    @GetMapping("/my-board")
    public Result<Map<Integer, List<TaskVO>>> myBoard() {
        return Result.success(taskService.getMyBoardData());
    }

    @Operation(summary = "获取任务详情")
    @GetMapping("/{id}")
    public Result<TaskVO> getById(@PathVariable Long id) {
        return Result.success(taskService.getDetail(id));
    }

    @Operation(summary = "创建任务")
    @PostMapping
    public Result<Void> create(@RequestBody Task task) {
        taskService.createTask(task);
        return Result.success();
    }

    @Operation(summary = "更新任务")
    @PutMapping
    public Result<Void> update(@RequestBody Task task) {
        taskService.updateTask(task);
        return Result.success();
    }

    @Operation(summary = "删除任务")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        taskService.deleteTask(id);
        return Result.success();
    }

    @Operation(summary = "更新任务状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        taskService.updateStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "获取任务评论")
    @GetMapping("/{id}/comments")
    public Result<List<?>> getComments(@PathVariable Long id) {
        return Result.success(taskService.getComments(id));
    }

    @Operation(summary = "添加任务评论")
    @PostMapping("/{id}/comments")
    public Result<Void> addComment(@PathVariable Long id, @RequestBody Map<String, String> body) {
        taskService.addComment(id, body.get("content"));
        return Result.success();
    }
}
