package com.miyvtianjianh.dto.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MerchantLoginReq {

    @NotNull(message = "账号不能为空")
    private String username;

    @NotNull(message = "密码不能为空")
    private String password;
}