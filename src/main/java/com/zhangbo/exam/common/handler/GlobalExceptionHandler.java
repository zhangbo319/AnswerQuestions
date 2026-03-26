package com.zhangbo.exam.common.handler;

import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ApiResponse<Void> handleBizException(BizException exception) {
        return ApiResponse.fail(resolveError(exception));
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception exception) {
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
