package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.BusinessException;
import com.miyvtianjianh.common.ErrorCode;
import com.miyvtianjianh.common.IdGenerator;
import com.miyvtianjianh.dto.req.CreateAddressReq;
import com.miyvtianjianh.dto.req.UpdateAddressReq;
import com.miyvtianjianh.dto.resp.AddressResp;
import com.miyvtianjianh.entity.UserAddress;
import com.miyvtianjianh.mapper.UserAddressMapper;
import com.miyvtianjianh.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final UserAddressMapper addressMapper;
    private final IdGenerator idGenerator;

    @Override
    public List<AddressResp> list(Long userId) {
        return addressMapper.listByUser(userId).stream().map(this::toResp).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AddressResp create(Long userId, CreateAddressReq req) {
        if (req.getIsDefault() != null && req.getIsDefault() == 1) {
            addressMapper.clearDefault(userId);
        }
        UserAddress a = new UserAddress();
        a.setId(idGenerator.nextId());
        a.setUserId(userId);
        a.setReceiverName(req.getReceiverName());
        a.setPhoneCipher(req.getPhone() == null ? null : req.getPhone().getBytes(StandardCharsets.UTF_8));
        if (req.getPhone() != null && req.getPhone().length() >= 7) {
            a.setPhoneMask(req.getPhone().substring(0, 3) + "****" + req.getPhone().substring(7));
        }
        a.setRegion(req.getRegion());
        a.setDetail(req.getDetail());
        a.setIsDefault(req.getIsDefault() == null ? 0 : req.getIsDefault());
        addressMapper.insert(a);
        return toResp(a);
    }

    @Override
    @Transactional
    public AddressResp update(Long userId, Long id, UpdateAddressReq req) {
        UserAddress a = addressMapper.selectByIdAndUser(id, userId);
        if (a == null) throw new BusinessException(ErrorCode.ADDRESS_NOT_FOUND);
        if (req.getReceiverName() != null) a.setReceiverName(req.getReceiverName());
        if (req.getPhone() != null) {
            a.setPhoneCipher(req.getPhone().getBytes(StandardCharsets.UTF_8));
            if (req.getPhone().length() >= 7) {
                a.setPhoneMask(req.getPhone().substring(0, 3) + "****" + req.getPhone().substring(7));
            }
        }
        if (req.getRegion() != null) a.setRegion(req.getRegion());
        if (req.getDetail() != null) a.setDetail(req.getDetail());
        if (req.getIsDefault() != null) {
            if (req.getIsDefault() == 1) addressMapper.clearDefault(userId);
            a.setIsDefault(req.getIsDefault());
        }
        addressMapper.update(a);
        return toResp(a);
    }

    @Override
    public void delete(Long userId, Long id) {
        UserAddress a = addressMapper.selectByIdAndUser(id, userId);
        if (a == null) throw new BusinessException(ErrorCode.ADDRESS_NOT_FOUND);
        addressMapper.softDelete(id, userId, System.currentTimeMillis());
    }

    private AddressResp toResp(UserAddress a) {
        AddressResp r = new AddressResp();
        r.setId(a.getId());
        r.setReceiverName(a.getReceiverName());
        r.setPhoneMask(a.getPhoneMask());
        r.setRegion(a.getRegion());
        r.setDetail(a.getDetail());
        r.setIsDefault(a.getIsDefault());
        return r;
    }
}