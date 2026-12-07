package com.miyvtianjianh.dto.req;

import lombok.Data;

@Data
public class AdminProductQueryReq {

    private String keyword;

    private Integer status;

    private Boolean lowStock;

    private Integer threshold = 200;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}