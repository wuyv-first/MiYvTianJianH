package com.miyvtianjianh.dto.req;

import lombok.Data;

@Data
public class AdminOrderQueryReq {

    private String status;

    private String keyword;

    private String date;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}