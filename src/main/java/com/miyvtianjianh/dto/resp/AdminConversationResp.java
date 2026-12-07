package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminConversationResp {

    private Long userId;

    private String nickname;

    private String avatar;

    private String phoneMask;

    private Long messageCount;

    private Long unreadCount;

    private String lastContent;

    private String lastRole;

    private LocalDateTime lastTime;
}