package com.miyvtianjianh.dto.resp;

import lombok.Data;

@Data
public class AddressResp {
    private Long id;
    private String receiverName;
    private String phoneMask;
    private String region;
    private String detail;
    private Integer isDefault;
}