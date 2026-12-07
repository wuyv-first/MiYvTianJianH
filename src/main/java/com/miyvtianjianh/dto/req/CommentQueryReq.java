package com.miyvtianjianh.dto.req;

import lombok.Data;

@Data
public class CommentQueryReq {

    private String emotionTag;

    private Long productId;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}