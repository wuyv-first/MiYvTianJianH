package com.miyvtianjianh.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {
    private Long id;
    private String phoneHash;
    private byte[] phoneCipher;
    private String phoneMask;
    private String wechatOpenid;
    private String nickname;
    private String avatar;
    private String sweetPref;
    private String icePref;
    private Integer saveChat;
    private Integer status;
    private Integer version;
    private Long deleted;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}