package com.zhangbo.exam.common;

import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CommonApiTests {

    @Test
    void shouldBuildSuccessResponseWithDefaultMessage() {
        ApiResponse<String> response = ApiResponse.success("ok");

        assertEquals(0, response.getCode());
        assertEquals("success", response.getMsg());
        assertEquals("ok", response.getData());
    }

    @Test
    void shouldBuildFailureResponseFromErrorCode() {
        ApiResponse<Void> response = ApiResponse.fail(ErrorCodeEnum.PARAM_INVALID);

        assertEquals(ErrorCodeEnum.PARAM_INVALID.getCode(), response.getCode());
        assertEquals(ErrorCodeEnum.PARAM_INVALID.getMsg(), response.getMsg());
        assertNull(response.getData());
    }

    @Test
    void bizExceptionShouldExposeErrorCodeAndMessage() {
        BizException exception = new BizException(ErrorCodeEnum.SYSTEM_ERROR);

        assertEquals(ErrorCodeEnum.SYSTEM_ERROR.getCode(), exception.getCode());
        assertEquals(ErrorCodeEnum.SYSTEM_ERROR.getMsg(), exception.getMessage());
    }
}
