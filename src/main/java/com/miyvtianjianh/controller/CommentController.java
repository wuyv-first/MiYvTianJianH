package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.dto.req.AppendCommentReq;
import com.miyvtianjianh.dto.req.CommentQueryReq;
import com.miyvtianjianh.dto.req.CreateCommentReq;
import com.miyvtianjianh.dto.resp.CommentLikeResp;
import com.miyvtianjianh.dto.resp.CommentSummaryResp;
import com.miyvtianjianh.common.PageResult;
import com.miyvtianjianh.entity.CommentAppend;
import com.miyvtianjianh.entity.ProductComment;
import com.miyvtianjianh.security.UserContext;
import com.miyvtianjianh.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping
    public ApiResponse<PageResult<ProductComment>> list(CommentQueryReq req) {
        return ApiResponse.ok(commentService.list(req, UserContext.getUserId()));
    }

    @GetMapping("/summary")
    public ApiResponse<CommentSummaryResp> summary(@RequestParam Long productId) {
        return ApiResponse.ok(commentService.summary(productId));
    }

    @GetMapping("/mine")
    public ApiResponse<PageResult<ProductComment>> mine(CommentQueryReq req) {
        return ApiResponse.ok(commentService.listMine(UserContext.getUserId(), req));
    }

    @PostMapping("/create")
    public ApiResponse<ProductComment> create(@Valid @RequestBody CreateCommentReq req) {
        return ApiResponse.ok(commentService.create(UserContext.getUserId(), req));
    }

    @PostMapping("/{id}/append")
    public ApiResponse<CommentAppend> append(@PathVariable Long id, @Valid @RequestBody AppendCommentReq req) {
        return ApiResponse.ok(commentService.append(UserContext.getUserId(), id, req));
    }

    @PostMapping("/{id}/like")
    public ApiResponse<CommentLikeResp> like(@PathVariable Long id) {
        return ApiResponse.ok(commentService.like(UserContext.getUserId(), id));
    }

    @DeleteMapping("/{id}/like")
    public ApiResponse<CommentLikeResp> unlike(@PathVariable Long id) {
        return ApiResponse.ok(commentService.unlike(UserContext.getUserId(), id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        commentService.delete(UserContext.getUserId(), id);
        return ApiResponse.ok();
    }
}