package com.campusmate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusmate.entity.Notification;
import com.campusmate.vo.NotificationVO;

import java.util.List;

public interface NotificationService extends IService<Notification> {

    void createNotification(Long userId, String title, String content, String type, Long postId, Long joinId);

    List<NotificationVO> listUserNotifications(Long userId);

    void markRead(Long id, Long userId);

    void markAllRead(Long userId);
}
