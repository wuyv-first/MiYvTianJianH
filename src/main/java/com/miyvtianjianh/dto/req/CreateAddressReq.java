package com.miyvtianjianh.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateAddressReq {

    @NotBlank
    @Size(max = 32)
    private String receiverName;

    @NotBlank
    @Size(max = 11)
    private String phone;

    @NotBlank
    @Size(max = 128)
    private String region;

    @NotBlank
    @Size(max = 255)
    private String detail;

    private Integer isDefault;
}