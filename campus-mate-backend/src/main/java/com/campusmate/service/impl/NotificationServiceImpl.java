package com.campusmate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusmate.entity.Notification;
import com.campusmate.mapper.NotificationMapper;
import com.campusmate.service.NotificationService;
import com.campusmate.vo.NotificationVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    @Override
    public void createNotification(Long userId, String title, String content, String type, Long postId, Long joinId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setPostId(postId);
        notification.setJoinId(joinId);
        notification.setIsRead(0);
        save(notification);
    }

    @Override
    public List<NotificationVO> listUserNotifications(Long userId) {
        return list(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreateTime))
                .stream()
                .map(this::toVO)
                .toList();
    }

    @Override
    public void markRead(Long id, Long userId) {
        Notification notification = getById(id);
        if (notification == null) {
            throw new IllegalArgumentException("通知不存在");
        }
        if (!notification.getUserId().equals(userId)) {
            throw new IllegalArgumentException("只能操作自己的通知");
        }
        notification.setIsRead(1);
        updateById(notification);
    }

    @Override
    public void markAllRead(Long userId) {
        update(new LambdaUpdateWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .set(Notification::getIsRead, 1));
    }

    private NotificationVO toVO(Notification notification) {
        NotificationVO vo = new NotificationVO();
        BeanUtils.copyProperties(notification, vo);
        return vo;
    }
}
