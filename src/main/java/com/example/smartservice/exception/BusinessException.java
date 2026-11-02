// 用业务错误码和 HTTP 状态描述可识别的失败原因。
package com.example.smartservice.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {
  private final String code;
  private final HttpStatus status;

  public BusinessException(String code, String message, HttpStatus status) {
    super(message);
    this.code = code;
    this.status = status;
  }

  public String code() {
    return code;
  }

  public HttpStatus status() {
    return status;
  }

  public static BusinessException notFound(String message) {
    return new BusinessException("NOT_FOUND", message, HttpStatus.NOT_FOUND);
  }

  public static BusinessException conflict(String message) {
    return new BusinessException("CONFLICT", message, HttpStatus.CONFLICT);
  }

  public static BusinessException forbidden() {
    return new BusinessException("FORBIDDEN", "无权访问该资源", HttpStatus.FORBIDDEN);
  }
}
