package com.zhangbo.exam.feishu.controller;

import com.zhangbo.exam.app.vo.AccessCheckVo;
import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.feishu.service.FeishuAuthService;
import com.zhangbo.exam.feishu.vo.FeishuCallbackVo;
import com.zhangbo.exam.feishu.vo.FeishuLoginUrlVo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class FeishuAuthController {

    private final FeishuAuthService feishuAuthService;

    public FeishuAuthController(FeishuAuthService feishuAuthService) {
        this.feishuAuthService = feishuAuthService;
    }

    @GetMapping("/app/auth/feishu/login-url")
    public ApiResponse<FeishuLoginUrlVo> buildLoginUrl(@RequestParam String sessionCode,
                                                       @RequestParam String redirectUri) {
        return ApiResponse.success(feishuAuthService.buildLoginUrl(sessionCode, redirectUri));
    }

    @GetMapping("/app/auth/feishu/callback")
    public ApiResponse<FeishuCallbackVo> callback(@RequestParam String code,
                                                  @RequestParam String state) {
        return ApiResponse.success(feishuAuthService.callback(code, state));
    }

    @GetMapping("/app/session/{sessionCode}/access-check")
    public ApiResponse<AccessCheckVo> accessCheck(@PathVariable String sessionCode) {
        return ApiResponse.success(feishuAuthService.accessCheck(sessionCode));
    }
}
