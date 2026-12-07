package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.util.List;

@Data
public class HomeResp {
    private ShopInfo shop;
    private List<CategoryResp> categories;
    private ProductResp recommend;
    private List<ProductResp> hotProducts;

    @Data
    public static class ShopInfo {
        private Long id;
        private String name;
        private String address;
        private String businessHours;
    }
}