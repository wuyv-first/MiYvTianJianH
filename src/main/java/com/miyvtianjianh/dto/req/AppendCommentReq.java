package com.miyvtianjianh.dto.req;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AppendCommentReq {

    @Size(max = 500, message = "追评内容不能超过500字")
    private String content;

    @Size(max = 1000, message = "图片地址过长")
    private String images;
}