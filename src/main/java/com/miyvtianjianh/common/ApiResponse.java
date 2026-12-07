package com.miyvtianjianh.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private int code;
    private String message;
    private T data;

    public static <T> ApiResponse<T> ok() {
        return build(ErrorCode.SUCCESS, null);
    }

    public static <T> ApiResponse<T> ok(T data) {
        return build(ErrorCode.SUCCESS, data);
    }

    public static <T> ApiResponse<T> error(ErrorCode errorCode) {
        return build(errorCode, null);
    }

    public static <T> ApiResponse<T> error(ErrorCode errorCode, T data) {
        return build(errorCode, data);
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        ApiResponse<T> resp = new ApiResponse<>();
        resp.code = code;
        resp.message = message;
        return resp;
    }

    private static <T> ApiResponse<T> build(ErrorCode ec, T data) {
        ApiResponse<T> resp = new ApiResponse<>();
        resp.code = ec.code;
        resp.message = ec.message;
        resp.data = data;
        return resp;
    }
}