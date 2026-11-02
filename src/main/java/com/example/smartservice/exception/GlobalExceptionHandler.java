// 将业务异常和参数校验错误转换为统一的接口响应。
package com.example.smartservice.exception;

import com.example.smartservice.common.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.*;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(BusinessException.class)
  ResponseEntity<ApiResponse<Void>> business(BusinessException e) {
    return ResponseEntity.status(e.status())
        .body(ApiResponse.error(e.code(), e.getMessage(), MDC.get("requestId")));
  }

  @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
  ResponseEntity<ApiResponse<Void>> validation(Exception e) {
    return ResponseEntity.badRequest()
        .body(ApiResponse.error("VALIDATION_ERROR", "请求参数不合法", MDC.get("requestId")));
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<ApiResponse<Void>> unknown(Exception e) {
    log.error("Unhandled request error requestId={}", MDC.get("requestId"), e);
    return ResponseEntity.status(500)
        .body(ApiResponse.error("INTERNAL_ERROR", "系统暂时不可用", MDC.get("requestId")));
  }
}
