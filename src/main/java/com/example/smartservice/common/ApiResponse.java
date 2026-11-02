// 统一封装成功数据、错误信息和响应时间。
package com.example.smartservice.common;

import java.time.Instant;

public record ApiResponse<T>(boolean success, T data, ErrorBody error, Instant timestamp) {
  public record ErrorBody(String code, String message, String requestId) {}

  public static <T> ApiResponse<T> ok(T data) {
    return new ApiResponse<>(true, data, null, Instant.now());
  }

  public static ApiResponse<Void> error(String code, String message, String requestId) {
    return new ApiResponse<>(false, null, new ErrorBody(code, message, requestId), Instant.now());
  }
}
