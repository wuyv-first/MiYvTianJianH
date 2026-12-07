package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatMessageMapper {

    @Select("SELECT * FROM t_chat_message WHERE session_id = #{sessionId} AND user_id = #{userId} ORDER BY seq ASC")
    List<ChatMessage> listBySession(@Param("sessionId") Long sessionId, @Param("userId") Long userId);

    int insert(ChatMessage message);
}