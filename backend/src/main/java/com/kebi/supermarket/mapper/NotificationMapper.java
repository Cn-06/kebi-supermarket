package com.kebi.supermarket.mapper;

import com.kebi.supermarket.model.Notification;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 消息通知Mapper接口
 */
@Mapper
public interface NotificationMapper {
    
    /**
     * 插入通知
     */
    @Insert("INSERT INTO notifications (user_id, type, title, content, status, create_time) " +
            "VALUES (#{userId}, #{type}, #{title}, #{content}, #{status}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Notification notification);
    
    /**
     * 查询用户的所有通知
     */
    @Select("SELECT * FROM notifications WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Notification> findByUserId(Long userId);
    
    /**
     * 查询用户未读通知数量
     */
    @Select("SELECT COUNT(*) FROM notifications WHERE user_id = #{userId} AND status = 'UNREAD'")
    int countUnreadByUserId(Long userId);
    
    /**
     * 将通知标记为已读
     */
    @Update("UPDATE notifications SET status = 'READ', read_time = NOW() WHERE id = #{id}")
    int markAsRead(Long id);
    
    /**
     * 将用户所有通知标记为已读
     */
    @Update("UPDATE notifications SET status = 'READ', read_time = NOW() " +
            "WHERE user_id = #{userId} AND status = 'UNREAD'")
    int markAllAsRead(Long userId);
    
    /**
     * 删除通知
     */
    @Delete("DELETE FROM notifications WHERE id = #{id}")
    int deleteById(Long id);
    
    /**
     * 清空用户所有通知
     */
    @Delete("DELETE FROM notifications WHERE user_id = #{userId}")
    int deleteAllByUserId(Long userId);
}
