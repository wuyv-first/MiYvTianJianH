package com.miyvtianjianh.service;

import com.miyvtianjianh.dto.req.ProductQueryReq;
import com.miyvtianjianh.dto.resp.HomeResp;
import com.miyvtianjianh.dto.resp.ProductResp;
import com.miyvtianjianh.common.PageResult;

public interface ProductService {

    HomeResp home(String emotionTag);

    ProductResp getDetail(Long id);

    PageResult<ProductResp> list(ProductQueryReq req);

    PageResult<ProductResp> recommend(String emotionTag, int pageNum, int pageSize);
}