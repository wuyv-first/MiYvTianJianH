package com.miyvtianjianh.dto.resp;

import lombok.Data;

@Data
public class UserResp {
    private Long id;
    private String nickname;
    private String avatar;
    private String phoneMask;
    private String sweetPref;
    private String icePref;
    private Integer saveChat;
}