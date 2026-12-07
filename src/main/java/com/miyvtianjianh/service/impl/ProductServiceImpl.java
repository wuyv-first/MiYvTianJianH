package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.PageResult;
import com.miyvtianjianh.dto.req.ProductQueryReq;
import com.miyvtianjianh.dto.resp.CategoryResp;
import com.miyvtianjianh.dto.resp.HomeResp;
import com.miyvtianjianh.dto.resp.ProductResp;
import com.miyvtianjianh.entity.Category;
import com.miyvtianjianh.entity.Product;
import com.miyvtianjianh.entity.Shop;
import com.miyvtianjianh.mapper.CategoryMapper;
import com.miyvtianjianh.mapper.ProductEmotionMapper;
import com.miyvtianjianh.mapper.ProductMapper;
import com.miyvtianjianh.mapper.ShopMapper;
import com.miyvtianjianh.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ShopMapper shopMapper;
    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final ProductEmotionMapper productEmotionMapper;

    @Override
    public HomeResp home(String emotionTag) {
        Shop shop = shopMapper.selectDefaultShop();
        if (shop == null) {
            return new HomeResp();
        }
        List<Category> cats = categoryMapper.listByShop(shop.getId());
        List<Product> hot = productMapper.listHot(shop.getId(), 8);

        HomeResp resp = new HomeResp();
        HomeResp.ShopInfo si = new HomeResp.ShopInfo();
        si.setId(shop.getId());
        si.setName(shop.getName());
        si.setAddress(shop.getAddress());
        si.setBusinessHours(shop.getBusinessHours());
        resp.setShop(si);
        resp.setCategories(cats.stream().map(c -> {
            CategoryResp r = new CategoryResp();
            r.setId(c.getId());
            r.setName(c.getName());
            r.setSortNo(c.getSortNo());
            return r;
        }).collect(Collectors.toList()));
        Product rec = pickRecommend(shop.getId(), emotionTag, hot);
        resp.setRecommend(rec == null ? null : toResp(rec));
        resp.setHotProducts(hot.stream().map(this::toResp).collect(Collectors.toList()));
        return resp;
    }

    private Product pickRecommend(Long shopId, String emotionTag, List<Product> hot) {
        if (emotionTag != null && !emotionTag.isBlank()) {
            List<Product> matched = productMapper.listByEmotion(shopId, emotionTag.trim(), 1);
            if (!matched.isEmpty()) return matched.get(0);
        }
        return hot.isEmpty() ? null : hot.get(0);
    }

    @Override
    public ProductResp getDetail(Long id) {
        Shop shop = shopMapper.selectDefaultShop();
        if (shop == null) return null;
        Product p = productMapper.selectByIdAndShop(id, shop.getId());
        return p == null ? null : toResp(p);
    }

    @Override
    public PageResult<ProductResp> list(ProductQueryReq req) {
        Shop shop = shopMapper.selectDefaultShop();
        if (shop == null) return PageResult.empty();
        int pageNum = req.getPageNum() == null ? 1 : req.getPageNum();
        int pageSize = req.getPageSize() == null ? 10 : req.getPageSize();
        int offset = (pageNum - 1) * pageSize;
        long total = productMapper.countPage(shop.getId(), req.getCategoryId(), req.getEmotionTag(), req.getKeyword());
        List<Product> list = productMapper.listPage(shop.getId(), req.getCategoryId(), req.getEmotionTag(), req.getKeyword(), offset, pageSize);
        List<ProductResp> rows = list.stream().map(this::toResp).collect(Collectors.toList());
        return new PageResult<>(total, rows, pageNum, pageSize);
    }

    @Override
    public PageResult<ProductResp> recommend(String emotionTag, int pageNum, int pageSize) {
        ProductQueryReq req = new ProductQueryReq();
        req.setEmotionTag(emotionTag);
        req.setPageNum(pageNum);
        req.setPageSize(pageSize);
        return list(req);
    }

    private ProductResp toResp(Product p) {
        ProductResp r = new ProductResp();
        r.setId(p.getId());
        r.setCategoryId(p.getCategoryId());
        r.setName(p.getName());
        r.setImage(p.getImage());
        r.setDescription(p.getDescription());
        r.setHealingDesc(p.getHealingDesc());
        r.setPrice(p.getPrice() == null ? BigDecimal.ZERO : p.getPrice());
        r.setStock(p.getStock() == null ? 0 : p.getStock());
        r.setSoldCount(p.getSoldCount() == null ? 0 : p.getSoldCount());
        r.setScoreAvg(p.getScoreAvg() == null ? BigDecimal.ZERO : p.getScoreAvg());
        r.setStatus(p.getStatus());
        if (p.getEmotionTags() != null && !p.getEmotionTags().isEmpty()) {
            r.setEmotionTags(Arrays.asList(p.getEmotionTags().split(",")));
        } else {
            r.setEmotionTags(Collections.emptyList());
        }
        return r;
    }
}
