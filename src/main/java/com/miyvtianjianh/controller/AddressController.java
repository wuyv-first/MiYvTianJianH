package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.dto.req.CreateAddressReq;
import com.miyvtianjianh.dto.req.UpdateAddressReq;
import com.miyvtianjianh.dto.resp.AddressResp;
import com.miyvtianjianh.security.UserContext;
import com.miyvtianjianh.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    public ApiResponse<List<AddressResp>> list() {
        return ApiResponse.ok(addressService.list(UserContext.getUserId()));
    }

    @PostMapping
    public ApiResponse<AddressResp> create(@Valid @RequestBody CreateAddressReq req) {
        return ApiResponse.ok(addressService.create(UserContext.getUserId(), req));
    }

    @PutMapping("/{id}")
    public ApiResponse<AddressResp> update(@PathVariable Long id, @RequestBody UpdateAddressReq req) {
        return ApiResponse.ok(addressService.update(UserContext.getUserId(), id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        addressService.delete(UserContext.getUserId(), id);
        return ApiResponse.ok();
    }
}