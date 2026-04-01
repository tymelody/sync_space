package com.syncspace.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.syncspace.entity.Note;
import com.syncspace.entity.Notification;
import com.syncspace.entity.User;
import com.syncspace.mapper.NotificationMapper;
import com.syncspace.mapper.UserMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationMapper notificationMapper;
    private final UserMapper userMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    public NotificationService(NotificationMapper notificationMapper, UserMapper userMapper,
                               RedisTemplate<String, Object> redisTemplate) {
        this.notificationMapper = notificationMapper;
        this.userMapper = userMapper;
        this.redisTemplate = redisTemplate;
    }

    public Notification createNotification(Long userId, Long fromUserId, String type,
                                          Long targetId, String targetType, String content) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setFromUserId(fromUserId);
        notification.setType(type);
        notification.setTargetId(targetId);
        notification.setTargetType(targetType);
        notification.setContent(content);
        notification.setIsRead(false);
        notification.setCreateTime(LocalDateTime.now());

        notificationMapper.insert(notification);

        redisTemplate.opsForZSet().add("user:" + userId + ":notifications:unread",
                notification.getId().toString(), System.currentTimeMillis());

        return notification;
    }

    public Page<Notification> getNotifications(Long userId, Integer page, Integer size) {
        Page<Notification> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
               .orderByDesc(Notification::getCreateTime);
        Page<Notification> notificationPage = notificationMapper.selectPage(pageParam, wrapper);

        for (Notification notification : notificationPage.getRecords()) {
            User fromUser = userMapper.selectById(notification.getFromUserId());
            if (fromUser != null) {
                notification.setFromUsername(fromUser.getUsername());
                notification.setFromAvatar(fromUser.getAvatar());
            }
        }

        return notificationPage;
    }

    public int getUnreadCount(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
               .eq(Notification::getIsRead, false);
        return notificationMapper.selectCount(wrapper).intValue();
    }

    public void markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification != null && notification.getUserId().equals(userId)) {
            notification.setIsRead(true);
            notificationMapper.updateById(notification);
        }
    }

    public void markAllAsRead(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
               .eq(Notification::getIsRead, false);
        List<Notification> notifications = notificationMapper.selectList(wrapper);
        for (Notification notification : notifications) {
            notification.setIsRead(true);
            notificationMapper.updateById(notification);
        }
    }
}
