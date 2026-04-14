package com.promanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.promanage.entity.SysNotice;

import java.util.List;

public interface SysNoticeService extends IService<SysNotice> {
    int getUnreadCount();

    List<SysNotice> getNotices(Integer type, Integer isRead);

    void markAsRead(Long id);

    void markAllAsRead();

}
