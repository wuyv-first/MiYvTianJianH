package com.miyvtianjianh.dto.req;

import lombok.Data;

@Data
public class QueryOrderPageReq {

    private String status;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}