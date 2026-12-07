package com.miyvtianjianh.dto.req;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserReq {

    @Size(max = 32)
    private String nickname;

    @Size(max = 255)
    private String avatar;

    private String sweetPref;

    private String icePref;

    private Integer saveChat;
}