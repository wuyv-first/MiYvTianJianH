package com.miyvtianjianh.service;

import com.miyvtianjianh.dto.req.UpdateUserReq;
import com.miyvtianjianh.dto.resp.ConsumptionSummaryResp;
import com.miyvtianjianh.dto.resp.DailyConsumptionResp;
import com.miyvtianjianh.dto.resp.ProductConsumptionResp;
import com.miyvtianjianh.dto.resp.UserResp;
import com.miyvtianjianh.dto.resp.UserStatsResp;

import java.util.List;

public interface UserService {

    UserResp getCurrent(Long userId);

    UserResp updateCurrent(Long userId, UpdateUserReq req);

    UserStatsResp getStats(Long userId);

    ConsumptionSummaryResp getConsumptionSummary(Long userId);

    List<ProductConsumptionResp> listProductConsumption(Long userId);

    List<DailyConsumptionResp> listDailyConsumption(Long userId);
}