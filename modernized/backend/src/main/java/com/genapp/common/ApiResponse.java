package com.genapp.common;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        String returnCode,
        String message,
        T data
) {
    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>("00", message, data);
    }

    public static <T> ApiResponse<T> error(String returnCode, String message) {
        return new ApiResponse<>(returnCode, message, null);
    }
}
