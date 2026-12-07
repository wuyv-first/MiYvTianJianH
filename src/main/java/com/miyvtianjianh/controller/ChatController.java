package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.dto.req.ChatSendReq;
import com.miyvtianjianh.dto.resp.ChatMessageResp;
import com.miyvtianjianh.dto.resp.ChatSessionResp;
import com.miyvtianjianh.security.UserContext;
import com.miyvtianjianh.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final ExecutorService chatExecutor = Executors.newCachedThreadPool();

    @PostMapping("/sessions")
    public ApiResponse<ChatSessionResp> createSession() {
        return ApiResponse.ok(chatService.createSession(UserContext.getUserId()));
    }

    @GetMapping("/sessions")
    public ApiResponse<List<ChatSessionResp>> listSessions(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        return ApiResponse.ok(chatService.listSessions(UserContext.getUserId(), pageNum, pageSize));
    }

    @GetMapping("/sessions/{id}/messages")
    public ApiResponse<List<ChatMessageResp>> listMessages(@PathVariable Long id) {
        return ApiResponse.ok(chatService.listMessages(UserContext.getUserId(), id));
    }

    @DeleteMapping("/sessions/{id}")
    public ApiResponse<Void> deleteSession(@PathVariable Long id) {
        chatService.deleteSession(UserContext.getUserId(), id);
        return ApiResponse.ok();
    }

    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(@Valid @RequestBody ChatSendReq req) {
        SseEmitter emitter = new SseEmitter(120_000L);
        Long userId = UserContext.getUserId();
        chatExecutor.execute(() -> chatService.streamChat(userId, req, emitter));
        return emitter;
    }
}