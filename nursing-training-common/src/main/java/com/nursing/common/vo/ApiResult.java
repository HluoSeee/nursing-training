package com.nursing.common.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class ApiResult<T> implements Serializable {
    private int code;
    private String message;
    private T data;
    private long timestamp;

    public static <T> ApiResult<T> ok() {
        return new ApiResult<>(200, "success", null, System.currentTimeMillis());
    }

    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(200, "success", data, System.currentTimeMillis());
    }

    public static <T> ApiResult<T> ok(String message, T data) {
        return new ApiResult<>(200, message, data, System.currentTimeMillis());
    }

    public static <T> ApiResult<T> fail(int code, String message) {
        return new ApiResult<>(code, message, null, System.currentTimeMillis());
    }

    public static <T> ApiResult<T> fail(String message) {
        return new ApiResult<>(500, message, null, System.currentTimeMillis());
    }
}
