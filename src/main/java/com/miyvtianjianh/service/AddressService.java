package com.miyvtianjianh.service;

import com.miyvtianjianh.dto.req.CreateAddressReq;
import com.miyvtianjianh.dto.req.UpdateAddressReq;
import com.miyvtianjianh.dto.resp.AddressResp;

import java.util.List;

public interface AddressService {

    List<AddressResp> list(Long userId);

    AddressResp create(Long userId, CreateAddressReq req);

    AddressResp update(Long userId, Long id, UpdateAddressReq req);

    void delete(Long userId, Long id);
}