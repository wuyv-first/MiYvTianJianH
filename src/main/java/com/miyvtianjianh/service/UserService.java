package com.miyvtianjianh.service;

import com.miyvtianjianh.dto.req.UpdateUserReq;
import com.miyvtianjianh.dto.resp.UserResp;
import com.miyvtianjianh.dto.resp.UserStatsResp;

public interface UserService {

    UserResp getCurrent(Long userId);

    UserResp updateCurrent(Long userId, UpdateUserReq req);

    UserStatsResp getStats(Long userId);
}