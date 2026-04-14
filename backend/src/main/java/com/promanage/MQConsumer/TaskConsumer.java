package com.promanage.MQConsumer;
import com.promanage.entity.SysNotice;
import com.promanage.common.MQConstants;
import com.promanage.entity.Task;
import com.promanage.mapper.SysNoticeMapper;
import com.promanage.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;

import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class TaskConsumer {
    private final TaskMapper taskMapper;
    private final SysNoticeMapper noticeMapper;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = MQConstants.TASK_QUEUE, durable = "true"),
            exchange = @Exchange(value = MQConstants.TASK_EXCHANGE, type = "direct", durable = "true"),
            key = MQConstants.TASK_ROUTING_KEY
    ))
    public void handleTaskUpdate(Map<String, Object> message) {
        Long taskId = ((Number) message.get("taskId")).longValue();
        Integer newStatus = (Integer) message.get("newStatus");
        String taskTitle = (String) message.get("taskTitle");
        Long creatorId = ((Number) message.get("creatorId")).longValue();
        Long currentUserId = ((Number) message.get("currentUserId")).longValue();

        log.info("收到任务状态变更通知：taskId={}, title={}, newStatus={}", taskId, taskTitle, newStatus);

        Task task = taskMapper.selectById(taskId);
        if (task != null) {
            task.setUpdateTime(LocalDateTime.now());
            taskMapper.updateById(task);

            log.info("任务 {} 的状态已从 {} 变更为 {}", taskTitle, task.getStatus(), newStatus);

            // 如果任务完成（状态=2）且创建人不是当前用户，发送通知
            if (newStatus == 2 && creatorId != null && !creatorId.equals(currentUserId)) {
                sendNotice(creatorId, currentUserId, taskTitle, taskId);
            }
        }
    }

    private void sendNotice(Long receiverId, Long senderId, String taskTitle, Long taskId) {
        SysNotice notice = new SysNotice();
        notice.setSenderId(senderId);
        notice.setReceiverId(receiverId);
        notice.setType(1);
        notice.setTitle("任务完成通知");
        notice.setContent("您创建的任务【" + taskTitle + "】已被完成");
        notice.setIsRead(0);
        notice.setRelatedId(taskId);
        notice.setCreateTime(LocalDateTime.now());

        noticeMapper.insert(notice);
        log.info("已发送任务完成通知：创建人 ID={}, 任务={}", receiverId, taskTitle);
    }
}
