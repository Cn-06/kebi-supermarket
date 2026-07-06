package com.kebi.supermarket.controller;

import com.kebi.supermarket.model.Notification;
import com.kebi.supermarket.service.NotificationService;
import com.kebi.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息通知控制器
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    /**
     * 获取当前用户通知列表
     */
    @GetMapping("/list")
    public Result<List<Notification>> getNotifications(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        List<Notification> notifications = notificationService.getUserNotifications(userId);
        return Result.success(notifications);
    }
    
    /**
     * 获取未读通知数量
     */
    @GetMapping("/unread-count")
    public Result<Map<String, Integer>> getUnreadCount(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        int count = notificationService.getUnreadCount(userId);
        Map<String, Integer> result = new HashMap<>();
        result.put("unreadCount", count);
        return Result.success(result);
    }
    
    /**
     * 标记通知为已读
     */
    @PostMapping("/mark-read/{id}")
    public Result<Void> markAsRead(@PathVariable Long id) {
        boolean success = notificationService.markAsRead(id);
        return success ? Result.success() : Result.error("标记失败");
    }
    
    /**
     * 标记所有通知为已读
     */
    @PostMapping("/mark-all-read")
    public Result<Void> markAllAsRead(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        boolean success = notificationService.markAllAsRead(userId);
        return success ? Result.success() : Result.error("标记失败");
    }
    
    /**
     * 删除通知
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteNotification(@PathVariable Long id) {
        boolean success = notificationService.deleteNotification(id);
        return success ? Result.success() : Result.error("删除失败");
    }
    
    /**
     * 清空所有通知
     */
    @DeleteMapping("/clear-all")
    public Result<Void> clearAll(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        boolean success = notificationService.clearAllNotifications(userId);
        return success ? Result.success() : Result.error("清空失败");
    }
}
