package com.miyvtianjianh.dto.req;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AdminProductSaveReq {

    @NotBlank(message = "请填写商品名称")
    @Size(max = 100, message = "商品名称不能超过 100 个字符")
    private String name;

    @NotNull(message = "请选择商品分类")
    private Long categoryId;

    @NotNull(message = "请填写商品售价")
    @DecimalMin(value = "0.01", message = "售价必须大于 0")
    private BigDecimal price;

    @NotNull(message = "请填写商品库存")
    @Min(value = 0, message = "库存不能为负数")
    private Integer stock;

    @Size(max = 255, message = "主图地址过长")
    private String image;

    @Size(max = 500, message = "商品描述不能超过 500 个字符")
    private String description;

    @Size(max = 200, message = "治愈文案不能超过 200 个字符")
    private String healingDesc;

    private List<String> emotionTags;

    private Integer status;
}