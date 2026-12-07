package com.miyvtianjianh.service;

import com.miyvtianjianh.dto.req.DrainageCodeReq;
import com.miyvtianjianh.dto.resp.DrainageCodeResp;

public interface DrainageService {

    DrainageCodeResp generate(Long userId, DrainageCodeReq req);
}