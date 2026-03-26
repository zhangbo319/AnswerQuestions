package com.zhangbo.exam.common.handler;

import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ApiResponse<Void> handleBizException(BizException exception) {
        log.warn("业务异常 code={}, message={}", exception.getCode(), exception.getMessage(), exception);
        return ApiResponse.fail(resolveError(exception));
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception exception) {
        log.error("未捕获系统异常", exception);
        return ApiResponse.fail(ErrorCodeEnum.SYSTEM_ERROR);
    }

    private ErrorCodeEnum resolveError(BizException exception) {
        for (ErrorCodeEnum errorCode : ErrorCodeEnum.values()) {
            if (errorCode.getCode() == exception.getCode()) {
                return errorCode;
            }
        }
        return ErrorCodeEnum.SYSTEM_ERROR;
    }
}
