package com.kebi.supermarket.service;

import com.kebi.supermarket.mapper.NotificationMapper;
import com.kebi.supermarket.model.Notification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 消息通知服务类
 */
@Service
public class NotificationService {
    
    @Autowired
    private NotificationMapper notificationMapper;
    
    /**
     * 发送通知
     */
    public Notification sendNotification(Long userId, String type, String title, String content) {
        Notification notification = new Notification(userId, type, title, content);
        notificationMapper.insert(notification);
        return notification;
    }
    
    /**
     * 获取用户所有通知
     */
    public List<Notification> getUserNotifications(Long userId) {
        return notificationMapper.findByUserId(userId);
    }
    
    /**
     * 获取用户未读通知数量
     */
    public int getUnreadCount(Long userId) {
        return notificationMapper.countUnreadByUserId(userId);
    }
    
    /**
     * 标记通知为已读
     */
    public boolean markAsRead(Long notificationId) {
        return notificationMapper.markAsRead(notificationId) > 0;
    }
    
    /**
     * 标记所有通知为已读
     */
    public boolean markAllAsRead(Long userId) {
        return notificationMapper.markAllAsRead(userId) > 0;
    }
    
    /**
     * 删除通知
     */
    public boolean deleteNotification(Long notificationId) {
        return notificationMapper.deleteById(notificationId) > 0;
    }
    
    /**
     * 清空所有通知
     */
    public boolean clearAllNotifications(Long userId) {
        return notificationMapper.deleteAllByUserId(userId) > 0;
    }
    
    /**
     * 发送订单通知
     */
    public Notification sendOrderNotification(Long userId, String orderInfo) {
        return sendNotification(userId, "ORDER", "订单更新", orderInfo);
    }
    
    /**
     * 发送促销通知
     */
    public Notification sendPromotionNotification(Long userId, String promotionInfo) {
        return sendNotification(userId, "PROMOTION", "促销活动", promotionInfo);
    }
    
    /**
     * 发送系统通知
     */
    public Notification sendSystemNotification(Long userId, String systemInfo) {
        return sendNotification(userId, "SYSTEM", "系统消息", systemInfo);
    }
    
    /**
     * 发送会员通知
     */
    public Notification sendMemberNotification(Long userId, String memberInfo) {
        return sendNotification(userId, "MEMBER", "会员专享", memberInfo);
    }
}
