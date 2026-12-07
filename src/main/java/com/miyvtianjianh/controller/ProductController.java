package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.common.PageResult;
import com.miyvtianjianh.dto.req.ProductQueryReq;
import com.miyvtianjianh.dto.resp.HomeResp;
import com.miyvtianjianh.dto.resp.ProductResp;
import com.miyvtianjianh.entity.Category;
import com.miyvtianjianh.mapper.CategoryMapper;
import com.miyvtianjianh.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryMapper categoryMapper;

    @GetMapping("/home")
    public ApiResponse<HomeResp> home(@RequestParam(required = false) String emotionTag) {
        return ApiResponse.ok(productService.home(emotionTag));
    }

    @GetMapping("/categories")
    public ApiResponse<List<Category>> categories() {
        HomeResp home = productService.home(null);
        if (home.getShop() == null) return ApiResponse.ok(List.of());
        return ApiResponse.ok(categoryMapper.listByShop(home.getShop().getId()));
    }

    @GetMapping("/products")
    public ApiResponse<PageResult<ProductResp>> list(ProductQueryReq req) {
        return ApiResponse.ok(productService.list(req));
    }

    @GetMapping("/products/{id}")
    public ApiResponse<ProductResp> detail(@PathVariable Long id) {
        return ApiResponse.ok(productService.getDetail(id));
    }

    @GetMapping("/products/recommend")
    public ApiResponse<PageResult<ProductResp>> recommend(
            @RequestParam(required = false) String emotionTag,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.ok(productService.recommend(emotionTag, pageNum, pageSize));
    }
}