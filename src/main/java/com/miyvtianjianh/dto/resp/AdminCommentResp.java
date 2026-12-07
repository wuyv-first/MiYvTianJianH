package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminCommentResp {

    private Long id;
    private Long orderItemId;
    private Long orderId;
    private String orderNo;
    private Long userId;
    private String userMask;
    private String nickname;
    private String avatar;
    private Long productId;
    private String productName;
    private String productImage;
    private Integer star;
    private String content;
    private String emotionTag;
    private Integer likeCount;
    private Integer isAnonymous;
    private String merchantReply;
    private LocalDateTime replyTime;
    private Integer isTop;
    private Integer status;
    private LocalDateTime createdTime;
}