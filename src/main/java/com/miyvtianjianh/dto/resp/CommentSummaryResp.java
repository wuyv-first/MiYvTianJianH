package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.util.Map;

@Data
public class CommentSummaryResp {

    private Long productId;
    private long total;
    private double avgStar;
    private Map<Integer, Long> starCounts;
}