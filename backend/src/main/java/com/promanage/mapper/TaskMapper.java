package com.promanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.promanage.entity.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 任务Mapper
 */
@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    @Select("SELECT " +
            "t.assignee_id, " +
            "u.nickname, " +
            "u.username, " +
            "COUNT(*) as task_count, " +
            "COALESCE(SUM(t.estimated_hours), 0) as estimated_hours, " +
            "COALESCE(SUM(t.actual_hours), 0) as actual_hours " +
            "FROM task t " +
            "INNER JOIN sys_user u ON t.assignee_id = u.id " +
            "WHERE t.assignee_id IS NOT NULL AND u.status = 1 " +
            "GROUP BY t.assignee_id, u.nickname, u.username")
    List<Map<String, Object>> statisticsByMember();

    @Select("SELECT " +
            "t.project_id, " +
            "p.name as project_name, " +
            "p.status, " +
            "COUNT(*) as task_count, " +
            "COALESCE(SUM(t.estimated_hours), 0) as estimated_hours, " +
            "COALESCE(SUM(t.actual_hours), 0) as actual_hours, " +
            "SUM(CASE WHEN t.status = 2 THEN 1 ELSE 0 END) as completed_count " +
            "FROM task t " +
            "INNER JOIN project p ON t.project_id = p.id " +
            "WHERE t.project_id IS NOT NULL " +
            "GROUP BY t.project_id, p.name, p.status")
    List<Map<String, Object>> statisticsByProject();
}
