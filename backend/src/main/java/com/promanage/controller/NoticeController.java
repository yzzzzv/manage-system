package com.promanage.controller;

import com.promanage.common.Result;
import com.promanage.entity.SysNotice;
import com.promanage.service.SysNoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.ResultMap;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Tag(name = "消息通知")
@RestController
@RequestMapping("/notice")
@RequiredArgsConstructor
public class NoticeController {
    private final SysNoticeService sysNoticeService;

    @Operation(summary = "获取未读消息数量")
    @GetMapping("/unread-count")
    public Result<Map<String , Integer>>getUnreadCount(){
      int count = sysNoticeService.getUnreadCount();
      Map<String, Integer> data = new HashMap<>();
      data.put("count",count);
      return Result.success(data);
    }

    @Operation(summary = "获取消息列表")
    @GetMapping("/list")
    public Result<List<SysNotice>> getNotices(
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer isRead){
        return Result.success(sysNoticeService.getNotices(type,isRead));
    }


    @Operation(summary = "标记为已读")
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id){
        sysNoticeService.markAsRead(id);
        return Result.success();
    }

    @Operation(summary = "全部标记为已读")
    @PutMapping("/read-all")
    public Result<Void> markAllAsRead(){
        sysNoticeService.markAllAsRead();
        return Result.success();
    }
}
