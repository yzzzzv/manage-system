package com.promanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.promanage.entity.TaskComment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 任务评论Mapper
 */
@Mapper
public interface TaskCommentMapper extends BaseMapper<TaskComment> {
}
