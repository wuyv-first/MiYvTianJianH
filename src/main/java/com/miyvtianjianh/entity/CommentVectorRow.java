package com.miyvtianjianh.entity;

import lombok.Data;

@Data
public class CommentVectorRow {
    private Long id;
    private Long productId;
    private Integer star;
    private String content;
    private String emotionTag;
    private Integer likeCount;
    private byte[] embedding;
}