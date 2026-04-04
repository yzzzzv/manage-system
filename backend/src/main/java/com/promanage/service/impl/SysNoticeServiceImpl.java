package com.promanage.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.promanage.entity.SysNotice;
import com.promanage.mapper.SysNoticeMapper;
import com.promanage.service.SysNoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysNoticeServiceImpl extends ServiceImpl<SysNoticeMapper, SysNotice> implements SysNoticeService {
    @Override
    public int getUnreadCount() {
        long loginIdAsLong = StpUtil.getLoginIdAsLong();
        return Math.toIntExact(this.lambdaQuery()
                .eq(SysNotice::getReceiverId,loginIdAsLong)
                .eq(SysNotice::getIsRead,0)
                .count());
    }

    @Override
    public List<SysNotice> getNotices(Integer type, Integer isRead) {
        long userId = StpUtil.getLoginIdAsLong();

        LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysNotice::getReceiverId, userId);
        wrapper.eq(type != null, SysNotice::getType, type);
        wrapper.eq(isRead != null, SysNotice::getIsRead, isRead);
        wrapper.orderByDesc(SysNotice::getCreateTime);

        return this.list(wrapper);
    }

    @Override
    public void markAsRead(Long id) {
        long userId = StpUtil.getLoginIdAsLong();

        SysNotice notice = this.getById(id);
        if (notice!=null && notice.getReceiverId().equals(userId)){
            notice.setIsRead(1);
            this.updateById(notice);
        }
    }

    @Override
    public void markAllAsRead() {
        long userId = StpUtil.getLoginIdAsLong();

        this.lambdaUpdate()
                .eq(SysNotice::getReceiverId,userId)
                .eq(SysNotice::getIsRead,0)
                .set(SysNotice::getIsRead,1)
                .update();
    }
}
