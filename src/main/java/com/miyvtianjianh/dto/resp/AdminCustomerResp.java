package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminCustomerResp {

    private Long userId;

    private String nickname;

    private String avatar;

    private String phoneMask;

    private Long orderCount;

    private BigDecimal totalSpend;

    private LocalDateTime lastOrderTime;

    private Long messageCount;

    private Long unreadCount;
}