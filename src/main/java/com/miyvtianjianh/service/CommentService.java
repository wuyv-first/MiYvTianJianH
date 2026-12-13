package com.miyvtianjianh.service;

import com.miyvtianjianh.common.PageResult;
import com.miyvtianjianh.dto.req.AppendCommentReq;
import com.miyvtianjianh.dto.req.CommentQueryReq;
import com.miyvtianjianh.dto.req.CreateCommentReq;
import com.miyvtianjianh.dto.resp.CommentLikeResp;
import com.miyvtianjianh.dto.resp.CommentSummaryResp;
import com.miyvtianjianh.entity.CommentAppend;
import com.miyvtianjianh.entity.ProductComment;

public interface CommentService {

    PageResult<ProductComment> list(CommentQueryReq req);

    PageResult<ProductComment> list(CommentQueryReq req, Long userId);

    CommentSummaryResp summary(Long productId);

    ProductComment create(Long userId, CreateCommentReq req);

    PageResult<ProductComment> listMine(Long userId, CommentQueryReq req);

    void delete(Long userId, Long commentId);

    CommentLikeResp like(Long userId, Long commentId);

    CommentLikeResp unlike(Long userId, Long commentId);

    CommentAppend append(Long userId, Long commentId, AppendCommentReq req);
}