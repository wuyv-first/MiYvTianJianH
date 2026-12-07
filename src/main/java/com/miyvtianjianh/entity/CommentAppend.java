package com.miyvtianjianh.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentAppend {

    private Long id;
    private Long commentId;
    private Long userId;
    private String content;
    private String images;
    private LocalDateTime createdTime;
}