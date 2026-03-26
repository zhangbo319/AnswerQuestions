package com.zhangbo.exam.common.exception;

import com.zhangbo.exam.common.enums.ErrorCodeEnum;

public class BizException extends RuntimeException {

    private final int code;

    public BizException(ErrorCodeEnum errorCode) {
        super(errorCode.getMsg());
        this.code = errorCode.getCode();
    }

    public int getCode() {
        return code;
    }
}
