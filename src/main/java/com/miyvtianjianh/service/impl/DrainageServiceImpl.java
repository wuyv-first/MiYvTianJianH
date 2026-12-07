package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.IdGenerator;
import com.miyvtianjianh.dto.req.DrainageCodeReq;
import com.miyvtianjianh.dto.resp.DrainageCodeResp;
import com.miyvtianjianh.entity.DrainageCode;
import com.miyvtianjianh.mapper.DrainageCodeMapper;
import com.miyvtianjianh.service.DrainageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DrainageServiceImpl implements DrainageService {

    private final DrainageCodeMapper drainageCodeMapper;
    private final IdGenerator idGenerator;

    @Value("${miyvtianjian.pc.base-url:http://localhost:5173}")
    private String pcBaseUrl;

    @Override
    public DrainageCodeResp generate(Long userId, DrainageCodeReq req) {
        DrainageCode code = new DrainageCode();
        code.setId(idGenerator.nextId());
        code.setCode(UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        code.setType("PC");
        code.setUserId(userId);
        code.setSessionId(req.getSessionId());
        code.setProductId(req.getProductId());
        code.setExpireTime(LocalDateTime.now().plusDays(7));
        code.setMaxUse(100);
        drainageCodeMapper.insert(code);

        DrainageCodeResp resp = new DrainageCodeResp();
        resp.setCode(code.getCode());
        resp.setUrl(pcBaseUrl + "/d/" + code.getCode());
        resp.setQrcode("https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=" + resp.getUrl());
        return resp;
    }
}