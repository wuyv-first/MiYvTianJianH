package com.miyvtianjianh.dto.req;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateAddressReq {

    @Size(max = 32)
    private String receiverName;

    @Size(max = 11)
    private String phone;

    @Size(max = 128)
    private String region;

    @Size(max = 255)
    private String detail;

    private Integer isDefault;
}