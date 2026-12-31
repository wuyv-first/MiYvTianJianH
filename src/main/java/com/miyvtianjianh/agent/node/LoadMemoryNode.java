package com.miyvtianjianh.agent.node;

import com.miyvtianjianh.agent.MiyuGraphState;
import com.miyvtianjianh.entity.Product;
import com.miyvtianjianh.entity.Shop;
import com.miyvtianjianh.entity.UserMemory;
import com.miyvtianjianh.mapper.ProductMapper;
import com.miyvtianjianh.mapper.ShopMapper;
import com.miyvtianjianh.service.UserMemoryService;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Component
public class LoadMemoryNode implements AsyncNodeAction<MiyuGraphState> {

    public static final String NAME = "load_memory";

    private static final int PRODUCT_CONTEXT_LIMIT = 20;

    private final UserMemoryService userMemoryService;
    private final ShopMapper shopMapper;
    private final ProductMapper productMapper;
    private final Executor agentExecutor;

    public LoadMemoryNode(UserMemoryService userMemoryService,
                          ShopMapper shopMapper,
                          ProductMapper productMapper,
                          @Qualifier("agentExecutor") Executor agentExecutor) {
        this.userMemoryService = userMemoryService;
        this.shopMapper = shopMapper;
        this.productMapper = productMapper;
        this.agentExecutor = agentExecutor;
    }

    @Override
    public CompletableFuture<Map<String, Object>> apply(MiyuGraphState state) {
        Long userId = state.userId();
        List<UserMemory> memories = userMemoryService.loadActive(userId);
        String context = userMemoryService.buildMemoryContext(memories);

        if (!memories.isEmpty()) {
            List<Long> ids = memories.stream().map(UserMemory::getId).toList();
            agentExecutor.execute(() -> userMemoryService.touchHit(ids));
        }

        Map<String, Object> update = new HashMap<>();
        update.put(MiyuGraphState.KEY_MEMORY_CONTEXT, context);
        update.put(MiyuGraphState.KEY_PRODUCT_CONTEXT, buildProductContext());
        return CompletableFuture.completedFuture(update);
    }

    private String buildProductContext() {
        try {
            Shop shop = shopMapper.selectDefaultShop();
            if (shop == null) return "";
            List<Product> products = productMapper.listHot(shop.getId(), PRODUCT_CONTEXT_LIMIT);
            if (products == null || products.isEmpty()) return "";

            List<String> lines = new ArrayList<>();
            for (Product p : products) {
                StringBuilder sb = new StringBuilder("· ").append(p.getName());
                if (p.getPrice() != null) {
                    sb.append("（￥").append(p.getPrice()).append("）");
                }
                if (p.getScoreAvg() != null && p.getScoreAvg().signum() > 0) {
                    sb.append(" 评分").append(p.getScoreAvg());
                }
                String desc = p.getDescription();
                if (desc != null && !desc.isBlank()) {
                    sb.append("\n  描述：").append(trim(desc, 80));
                }
                String healing = p.getHealingDesc();
                if (healing != null && !healing.isBlank()) {
                    sb.append("\n  风味：").append(trim(healing, 60));
                }
                lines.add(sb.toString());
            }
            return String.join("\n", lines);
        } catch (Exception e) {
            log.warn("加载在售商品清单失败，本轮不注入商品信息", e);
            return "";
        }
    }

    private String trim(String text, int max) {
        String flat = text.replaceAll("\\s+", " ").trim();
        return flat.length() <= max ? flat : flat.substring(0, max) + "…";
    }
}