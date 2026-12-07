package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatSessionMapper {

    @Select("SELECT * FROM t_chat_session WHERE user_id = #{userId} AND deleted = 0 ORDER BY last_message_time DESC LIMIT #{offset}, #{pageSize}")
    List<ChatSession> listByUser(@Param("userId") Long userId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT * FROM t_chat_session WHERE id = #{id} AND user_id = #{userId} AND deleted = 0")
    ChatSession selectByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    int insert(ChatSession session);

    int update(ChatSession session);

    int softDelete(@Param("id") Long id, @Param("userId") Long userId, @Param("now") long now);
}