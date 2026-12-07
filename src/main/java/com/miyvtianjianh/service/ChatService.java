package com.miyvtianjianh.service;

import com.miyvtianjianh.dto.req.ChatSendReq;
import com.miyvtianjianh.dto.resp.ChatMessageResp;
import com.miyvtianjianh.dto.resp.ChatSessionResp;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

public interface ChatService {

    ChatSessionResp createSession(Long userId);

    List<ChatSessionResp> listSessions(Long userId, int pageNum, int pageSize);

    List<ChatMessageResp> listMessages(Long userId, Long sessionId);

    void deleteSession(Long userId, Long sessionId);

    void streamChat(Long userId, ChatSendReq req, SseEmitter emitter);
}