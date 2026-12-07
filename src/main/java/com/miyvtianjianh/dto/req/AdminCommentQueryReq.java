package com.miyvtianjianh.dto.req;

import lombok.Data;

@Data
public class AdminCommentQueryReq {

    private Integer status;

    private Integer star;

    private String keyword;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}