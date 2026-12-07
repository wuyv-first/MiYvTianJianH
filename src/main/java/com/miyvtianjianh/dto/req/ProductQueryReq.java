package com.miyvtianjianh.dto.req;

import lombok.Data;

@Data
public class ProductQueryReq {

    private Long categoryId;

    private String emotionTag;

    private String keyword;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}