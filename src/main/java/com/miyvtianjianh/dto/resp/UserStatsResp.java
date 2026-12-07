package com.miyvtianjianh.dto.resp;

import lombok.Data;

@Data
public class UserStatsResp {

    private long cups;
    private long comments;
    private long coupons;
    private long pendingComments;
    private long orders;
}