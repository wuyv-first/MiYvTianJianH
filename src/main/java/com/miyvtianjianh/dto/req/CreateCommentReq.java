package com.miyvtianjianh.dto.req;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateCommentReq {

    @NotNull
    private Long orderItemId;

    @NotNull
    @Min(1)
    @Max(5)
    private Integer star;

    @Size(max = 1000)
    private String content;

    @Size(max = 20)
    private String emotionTag;

    @Size(max = 1000)
    private String images;

    private Integer isAnonymous = 1;
}