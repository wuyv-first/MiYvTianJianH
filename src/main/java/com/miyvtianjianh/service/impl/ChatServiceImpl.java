package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.BusinessException;
import com.miyvtianjianh.common.ErrorCode;
import com.miyvtianjianh.common.IdGenerator;
import com.miyvtianjianh.dto.req.ChatSendReq;
import com.miyvtianjianh.dto.resp.ChatMessageResp;
import com.miyvtianjianh.dto.resp.ChatSessionResp;
import com.miyvtianjianh.entity.ChatMessage;
import com.miyvtianjianh.entity.ChatSession;
import com.miyvtianjianh.mapper.ChatMessageMapper;
import com.miyvtianjianh.mapper.ChatSessionMapper;
import com.miyvtianjianh.service.AiChatService;
import com.miyvtianjianh.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private static final int LAST_MESSAGE_MAX_LEN = 190;

    private final ChatSessionMapper sessionMapper;
    private final ChatMessageMapper messageMapper;
    private final IdGenerator idGenerator;
    private final AiChatService aiChatService;
    private final TransactionTemplate transactionTemplate;

    private List<dev.langchain4j.data.message.ChatMessage> buildHistory(Long userId, Long sessionId) {
        List<ChatMessage> rows = messageMapper.listBySession(sessionId, userId);
        List<dev.langchain4j.data.message.ChatMessage> history = new ArrayList<>();
        int start = Math.max(0, rows.size() - 10);
        for (int i = start; i < rows.size(); i++) {
            ChatMessage r = rows.get(i);
            String text = new String(r.getContentCipher(), StandardCharsets.UTF_8);
            if ("assistant".equals(r.getRole())) {
                history.add(dev.langchain4j.data.message.AiMessage.from(text));
            } else {
                history.add(dev.langchain4j.data.message.UserMessage.from(text));
            }
        }
        return history;
    }

    @Override
    @Transactional
    public ChatSessionResp createSession(Long userId) {
        ChatSession s = new ChatSession();
        s.setId(idGenerator.nextId());
        s.setUserId(userId);
        s.setSource("PC");
        s.setTitle("新对话");
        s.setLastMessage("");
        s.setMessageCount(0);
        s.setLastSeq(0);
        s.setModelVersion("v1");
        s.setPromptVersion("v1");
        s.setStatus(1);
        sessionMapper.insert(s);
        return toSessionResp(s);
    }

    @Override
    public List<ChatSessionResp> listSessions(Long userId, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<ChatSession> list = sessionMapper.listByUser(userId, offset, pageSize);
        return list.stream().map(this::toSessionResp).toList();
    }

    @Override
    public List<ChatMessageResp> listMessages(Long userId, Long sessionId) {
        ChatSession s = sessionMapper.selectByIdAndUser(sessionId, userId);
        if (s == null) throw new BusinessException(ErrorCode.CHAT_SESSION_NOT_FOUND);
        List<ChatMessage> list = messageMapper.listBySession(sessionId, userId);
        return list.stream().map(this::toMessageResp).toList();
    }

    @Override
    public void deleteSession(Long userId, Long sessionId) {
        ChatSession s = sessionMapper.selectByIdAndUser(sessionId, userId);
        if (s == null) throw new BusinessException(ErrorCode.CHAT_SESSION_NOT_FOUND);
        sessionMapper.softDelete(sessionId, userId, System.currentTimeMillis());
    }


    @Override
    public void streamChat(Long userId, ChatSendReq req, SseEmitter emitter) {
        try {
            String source = resolveSource(req.getSource());
            boolean isNew = req.getSessionId() == null || req.getSessionId() == 0L
                    || sessionMapper.selectByIdAndUser(req.getSessionId(), userId) == null;
            ChatSession session = resolveSession(userId, req, source);
            if (isNew) {
                emitter.send(SseEmitter.event().name("session").data(toSessionResp(session)));
            }

            final ChatSession finalSession = session;

            ChatMessage userMsg = transactionTemplate.execute(st ->
                    saveUserMessage(userId, finalSession, req.getContent(), req.getEmotionTag()));
            emitter.send(SseEmitter.event().name("user").data(toMessageResp(userMsg)));

            List<dev.langchain4j.data.message.ChatMessage> history = buildHistory(userId, finalSession.getId());

            final java.util.concurrent.atomic.AtomicBoolean clientGone = new java.util.concurrent.atomic.AtomicBoolean(false);

            aiChatService.streamChat(userId, finalSession.getId(), history, req.getContent(),
                    delta -> {                                   // onDelta
                        if (clientGone.get()) return;
                        try {
                            Map<String, String> d = new HashMap<>();
                            d.put("text", delta);
                            emitter.send(SseEmitter.event().name("delta").data(d));
                        } catch (IOException | IllegalStateException e) {
                            clientGone.set(true);
                            log.info("客户端已断开，继续生成并落库 sessionId={}", finalSession.getId());
                        }
                    },
                    fullText -> {                                // onComplete
                        try {
                            ChatMessage botMsg = transactionTemplate.execute(st ->
                                    saveAssistantMessage(userId, finalSession, fullText));
                            if (!clientGone.get()) {
                                try {
                                    Map<String, Object> done = new HashMap<>();
                                    done.put("full_text", fullText);
                                    done.put("safety_flag", botMsg == null ? 0 : botMsg.getSafetyFlag());
                                    emitter.send(SseEmitter.event().name("done").data(done));
                                    emitter.complete();
                                } catch (IOException | IllegalStateException ignore) {
                                    clientGone.set(true);
                                }
                            } else {
                                emitter.complete();
                            }
                        } catch (Exception e) {
                            if (!clientGone.get()) emitter.completeWithError(e);
                        }
                    },
                    err -> {                                     // onError
                        if (clientGone.get()) {
                            emitter.complete();
                            return;
                        }
                        try {
                            Map<String, Object> errData = new HashMap<>();
                            errData.put("code", 500);
                            errData.put("message", "小蜜这会儿有点忙，稍后再聊好吗");
                            emitter.send(SseEmitter.event().name("error").data(errData));
                            emitter.complete();
                        } catch (Exception ignore) {}
                    });
        } catch (BusinessException be) {
            try {
                Map<String, Object> errData = new HashMap<>();
                errData.put("code", be.getCode());
                errData.put("message", be.getMessage());
                emitter.send(SseEmitter.event().name("error").data(errData));
                emitter.complete();
            } catch (Exception ignore) {}
        } catch (Exception e) {
            log.error("streamChat error", e);
            try {
                Map<String, Object> errData = new HashMap<>();
                errData.put("code", 500);
                errData.put("message", e.getMessage());
                emitter.send(SseEmitter.event().name("error").data(errData));
                emitter.complete();
            } catch (Exception ignore) {}
        }
    }

    private static final Set<String> VALID_EMOTIONS = Set.of("", "low", "tired", "anxious", "happy", "lonely", "daily");

    private String resolveSource(String source) {
        if (source == null) return "PC";
        String s = source.trim().toUpperCase();
        return "APP".equals(s) ? "APP" : "PC";
    }

    private String sanitizeEmotion(String tag) {
        if (tag == null) return "daily";
        return VALID_EMOTIONS.contains(tag) ? tag : "daily";
    }

    private String guessEmotion(String text) {
        if (text.contains("开心") || text.contains("喜欢")) return "happy";
        if (text.contains("累") || text.contains("疲惫")) return "tired";
        if (text.contains("焦虑") || text.contains("担心")) return "anxious";
        if (text.contains("孤独") || text.contains("一个人")) return "lonely";
        return "daily";
    }

    private ChatSessionResp toSessionResp(ChatSession s) {
        ChatSessionResp r = new ChatSessionResp();
        r.setId(s.getId());
        r.setTitle(s.getTitle());
        r.setLastMessage(s.getLastMessage());
        r.setLastMessageTime(s.getLastMessageTime());
        r.setMessageCount(s.getMessageCount());
        return r;
    }

    private ChatMessageResp toMessageResp(ChatMessage m) {
        ChatMessageResp r = new ChatMessageResp();
        r.setId(m.getId());
        r.setSeq(m.getSeq());
        r.setRole(m.getRole());
        r.setContent(m.getContentCipher() == null ? "" : new String(m.getContentCipher(), StandardCharsets.UTF_8));
        r.setEmotionTag(m.getEmotionTag());
        r.setCreatedTime(m.getCreatedTime());
        return r;
    }
    private ChatSession resolveSession(Long userId, ChatSendReq req, String source) {
        if (req.getSessionId() != null && req.getSessionId() != 0L) {
            ChatSession existing = sessionMapper.selectByIdAndUser(req.getSessionId(), userId);
            if (existing != null) return existing;
        }
        ChatSession s = new ChatSession();
        s.setId(idGenerator.nextId());
        s.setUserId(userId);
        s.setSource(source);
        s.setTitle(req.getContent().length() > 20 ? req.getContent().substring(0, 20) : req.getContent());
        s.setLastMessage("");
        s.setMessageCount(0);
        s.setLastSeq(0);
        s.setModelVersion("v1");
        s.setPromptVersion("v1");
        s.setStatus(1);
        sessionMapper.insert(s);
        s.setVersion(0);
        return s;
    }

    private ChatMessage saveUserMessage(Long userId, ChatSession session, String content, String emotionTag) {
        int nextSeq = session.getLastSeq() == null ? 1 : session.getLastSeq() + 1;
        ChatMessage m = new ChatMessage();
        m.setId(idGenerator.nextId());
        m.setSessionId(session.getId());
        m.setUserId(userId);
        m.setSeq(nextSeq);
        m.setRole("user");
        m.setContentCipher(content.getBytes(StandardCharsets.UTF_8));
        m.setEmotionTag(sanitizeEmotion(emotionTag));
        m.setTokenCount(0);
        m.setHasRecommend(0);
        m.setFinishState(1);
        m.setSafetyFlag(0);
        messageMapper.insert(m);

        session.setLastSeq(nextSeq);
        session.setMessageCount((session.getMessageCount() == null ? 0 : session.getMessageCount()) + 1);
        session.setLastMessage(summarize(content, LAST_MESSAGE_MAX_LEN));
        session.setLastMessageTime(LocalDateTime.now());
        sessionMapper.update(session);
        return m;
    }

    private ChatMessage saveAssistantMessage(Long userId, ChatSession session, String text) {
        int seq = (session.getLastSeq() == null ? 0 : session.getLastSeq()) + 1;
        ChatMessage m = new ChatMessage();
        m.setId(idGenerator.nextId());
        m.setSessionId(session.getId());
        m.setUserId(userId);
        m.setSeq(seq);
        m.setRole("assistant");
        m.setContentCipher(text.getBytes(StandardCharsets.UTF_8));
        m.setEmotionTag(guessEmotion(text));
        m.setTokenCount(text.length());
        m.setHasRecommend(0);
        m.setFinishState(1);
        m.setSafetyFlag(0);
        messageMapper.insert(m);

        session.setLastSeq(seq);
        session.setMessageCount((session.getMessageCount() == null ? 0 : session.getMessageCount()) + 1);
        session.setLastMessage(summarize(text, LAST_MESSAGE_MAX_LEN));
        session.setLastMessageTime(LocalDateTime.now());
        sessionMapper.update(session);
        return m;
    }

    private static String summarize(String text, int maxCodePoints) {
        if (text == null || text.isBlank()) return "";
        String flat = text.replaceAll("\\s+", " ").trim();
        if (flat.codePointCount(0, flat.length()) <= maxCodePoints) return flat;
        int end = flat.offsetByCodePoints(0, maxCodePoints - 1);
        return flat.substring(0, end) + "…";
    }

}