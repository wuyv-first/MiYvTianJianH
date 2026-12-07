package com.miyvtianjianh.service;

import com.miyvtianjianh.dto.resp.AdminConversationResp;
import com.miyvtianjianh.dto.resp.ServiceMessageResp;

import java.util.List;

public interface ServiceMessageService {

    List<ServiceMessageResp> listForUser(Long userId);

    List<ServiceMessageResp> listForShop(Long shopId);

    List<AdminConversationResp> listConversations(Long shopId);

    List<ServiceMessageResp> listForShopUser(Long shopId, Long userId);

    void markHandledForUser(Long shopId, Long userId);

    ServiceMessageResp sendByUser(Long userId, String content);

    ServiceMessageResp replyByAdmin(Long shopId, Long userId, String content);

    int countUnhandled(Long shopId);

    void markHandled(Long shopId);

    void markHandledByUser(Long userId);
}