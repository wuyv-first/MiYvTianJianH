package com.miyvtianjianh.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProductComment {
    private Long id;
    private Long orderItemId;
    private Long orderId;
    private Long userId;
    private Long productId;
    private Long shopId;
    private Integer star;
    private String content;
    private String emotionTag;
    private String images;
    private Integer likeCount;
    private Integer isAnonymous;
    private String merchantReply;
    private LocalDateTime replyTime;
    private Integer isTop;
    private Integer status;
    private Integer version;
    private Long deleted;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private String productName;
    private String productImage;
    private String nickname;
    private String avatar;
    private Boolean liked;
    private List<CommentAppend> appends;
}