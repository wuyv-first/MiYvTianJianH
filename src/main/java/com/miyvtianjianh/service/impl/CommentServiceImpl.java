package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.BusinessException;
import com.miyvtianjianh.common.ErrorCode;
import com.miyvtianjianh.common.IdGenerator;
import com.miyvtianjianh.common.OrderConstants;
import com.miyvtianjianh.common.PageResult;
import com.miyvtianjianh.dto.req.AppendCommentReq;
import com.miyvtianjianh.dto.req.CommentQueryReq;
import com.miyvtianjianh.dto.req.CreateCommentReq;
import com.miyvtianjianh.dto.resp.CommentLikeResp;
import com.miyvtianjianh.dto.resp.CommentSummaryResp;
import com.miyvtianjianh.entity.CommentAppend;
import com.miyvtianjianh.entity.OrderInfo;
import com.miyvtianjianh.entity.OrderItem;
import com.miyvtianjianh.entity.ProductComment;
import com.miyvtianjianh.mapper.CommentMapper;
import com.miyvtianjianh.mapper.OrderItemMapper;
import com.miyvtianjianh.mapper.OrderMapper;
import com.miyvtianjianh.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final IdGenerator idGenerator;
    private final CommentVectorService vectorService;

    @Override
    public PageResult<ProductComment> list(CommentQueryReq req) {
        return list(req, null);
    }

    @Override
    public PageResult<ProductComment> list(CommentQueryReq req, Long userId) {
        int pageNum = req.getPageNum() == null ? 1 : req.getPageNum();
        int pageSize = req.getPageSize() == null ? 10 : req.getPageSize();
        int offset = (pageNum - 1) * pageSize;
        long total = commentMapper.countPage(req.getEmotionTag(), req.getProductId());
        List<ProductComment> rows = commentMapper.listPage(req.getEmotionTag(), req.getProductId(), offset, pageSize);
        enrich(rows, userId);
        return new PageResult<>(total, rows, pageNum, pageSize);
    }

    @Override
    public CommentSummaryResp summary(Long productId) {
        CommentSummaryResp resp = new CommentSummaryResp();
        resp.setProductId(productId);
        Map<Integer, Long> starCounts = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            starCounts.put(i, 0L);
        }
        long total = 0L;
        List<Map<String, Object>> rows = commentMapper.countStarGroupByProduct(productId);
        for (Map<String, Object> row : rows) {
            Object starObj = row.get("star");
            Object cntObj = row.get("cnt");
            if (starObj == null || cntObj == null) continue;
            int star = ((Number) starObj).intValue();
            long cnt = ((Number) cntObj).longValue();
            starCounts.put(star, cnt);
            total += cnt;
        }
        resp.setTotal(total);
        resp.setStarCounts(starCounts);
        BigDecimal avg = commentMapper.avgStarByProduct(productId);
        resp.setAvgStar(avg == null ? 0D : Math.round(avg.doubleValue() * 10) / 10D);
        return resp;
    }

    @Override
    public PageResult<ProductComment> listMine(Long userId, CommentQueryReq req) {
        int pageNum = req.getPageNum() == null ? 1 : req.getPageNum();
        int pageSize = req.getPageSize() == null ? 10 : req.getPageSize();
        int offset = (pageNum - 1) * pageSize;
        long total = commentMapper.countMine(userId);
        List<ProductComment> rows = commentMapper.listMinePage(userId, offset, pageSize);
        enrich(rows, userId);
        return new PageResult<>(total, rows, pageNum, pageSize);
    }

    private void enrich(List<ProductComment> rows, Long userId) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        List<Long> ids = new ArrayList<>(rows.size());
        for (ProductComment row : rows) {
            ids.add(row.getId());
        }
        List<CommentAppend> appends = commentMapper.listAppendsByCommentIds(ids);
        Map<Long, List<CommentAppend>> appendMap = new HashMap<>();
        for (CommentAppend append : appends) {
            appendMap.computeIfAbsent(append.getCommentId(), k -> new ArrayList<>()).add(append);
        }
        Set<Long> likedIds = Collections.emptySet();
        if (userId != null) {
            List<Long> liked = commentMapper.listLikedCommentIds(userId, ids);
            likedIds = new HashSet<>(liked);
        }
        for (ProductComment row : rows) {
            List<CommentAppend> list = appendMap.get(row.getId());
            row.setAppends(list == null ? Collections.emptyList() : list);
            row.setLiked(likedIds.contains(row.getId()));
            if (Integer.valueOf(1).equals(row.getIsAnonymous())) {
                row.setNickname("匿名顾客");
                row.setAvatar("");
            } else if (row.getNickname() == null || row.getNickname().isBlank()) {
                row.setNickname("顾客");
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductComment create(Long userId, CreateCommentReq req) {
        OrderItem item = orderItemMapper.selectById(req.getOrderItemId());
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单明细不存在");
        }
        OrderInfo order = orderMapper.selectById(item.getOrderId());
        if (order == null || order.getDeleted() != 0) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!OrderConstants.STATUS_COMPLETED.equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "订单未完成，暂不可评价");
        }
        if (Integer.valueOf(1).equals(item.getCommented())) {
            throw new BusinessException(ErrorCode.ALREADY_COMMENTED);
        }

        ProductComment comment = new ProductComment();
        comment.setId(idGenerator.nextId());
        comment.setOrderItemId(item.getId());
        comment.setOrderId(item.getOrderId());
        comment.setUserId(userId);
        comment.setProductId(item.getProductId());
        comment.setShopId(item.getShopId());
        comment.setStar(req.getStar());
        comment.setContent(req.getContent() == null ? "" : req.getContent());
        comment.setEmotionTag(req.getEmotionTag() == null ? "" : req.getEmotionTag());
        comment.setImages(req.getImages() == null ? "" : req.getImages());
        comment.setIsAnonymous(req.getIsAnonymous() == null ? 1 : req.getIsAnonymous());
        comment.setStatus(1);
        comment.setCreatedTime(LocalDateTime.now());

        commentMapper.insert(comment);
        orderItemMapper.updateCommentStatus(item.getId(), 1, comment.getId());
        vectorService.indexAfterCommit(comment.getId(), comment.getContent());
        comment.setLiked(false);
        comment.setAppends(Collections.emptyList());
        return comment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long commentId) {
        ProductComment comment = commentMapper.selectById(commentId);
        if (comment == null || !comment.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评价不存在");
        }
        commentMapper.deleteAppendsByCommentId(commentId);
        commentMapper.softDelete(commentId, System.currentTimeMillis());
        orderItemMapper.updateCommentStatus(comment.getOrderItemId(), 0, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentLikeResp like(Long userId, Long commentId) {
        ProductComment comment = requireComment(commentId);
        if (commentMapper.countLike(commentId, userId) == 0) {
            try {
                commentMapper.insertLike(idGenerator.nextId(), commentId, userId);
                commentMapper.addLikeCount(commentId, 1);
            } catch (DuplicateKeyException ignored) {
            }
        }
        return buildLikeResp(commentId, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentLikeResp unlike(Long userId, Long commentId) {
        requireComment(commentId);
        int removed = commentMapper.deleteLike(commentId, userId);
        if (removed > 0) {
            commentMapper.addLikeCount(commentId, -1);
        }
        return buildLikeResp(commentId, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentAppend append(Long userId, Long commentId, AppendCommentReq req) {
        ProductComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评价不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.DATA_OWNERSHIP_FAIL, "仅评价作者可追评");
        }
        String content = req.getContent() == null ? "" : req.getContent().trim();
        String images = req.getImages() == null ? "" : req.getImages().trim();
        if (content.isEmpty() && images.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "追评内容不能为空");
        }
        CommentAppend append = new CommentAppend();
        append.setId(idGenerator.nextId());
        append.setCommentId(commentId);
        append.setUserId(userId);
        append.setContent(content);
        append.setImages(images);
        append.setCreatedTime(LocalDateTime.now());
        commentMapper.insertAppend(append);
        return append;
    }

    private ProductComment requireComment(Long commentId) {
        ProductComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评价不存在");
        }
        return comment;
    }

    private CommentLikeResp buildLikeResp(Long commentId, boolean liked) {
        ProductComment comment = commentMapper.selectById(commentId);
        CommentLikeResp resp = new CommentLikeResp();
        resp.setLikeCount(comment == null || comment.getLikeCount() == null ? 0 : comment.getLikeCount());
        resp.setLiked(liked);
        return resp;
    }
}