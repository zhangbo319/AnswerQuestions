package com.zhangbo.exam.feishu;

import com.zhangbo.exam.app.vo.AccessCheckVo;
import com.zhangbo.exam.feishu.controller.FeishuAuthController;
import com.zhangbo.exam.feishu.service.FeishuAuthService;
import com.zhangbo.exam.feishu.vo.FeishuCallbackVo;
import com.zhangbo.exam.feishu.vo.FeishuLoginUrlVo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FeishuAuthController.class)
class FeishuAuthControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FeishuAuthService feishuAuthService;

    @Test
    void shouldReturnFeishuLoginUrl() throws Exception {
        when(feishuAuthService.buildLoginUrl("S001", "https://example.com/callback"))
                .thenReturn(new FeishuLoginUrlVo("https://accounts.feishu.cn/login", "state-001"));

        mockMvc.perform(get("/app/auth/feishu/login-url")
                        .param("sessionCode", "S001")
                        .param("redirectUri", "https://example.com/callback"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.loginUrl").value("https://accounts.feishu.cn/login"))
                .andExpect(jsonPath("$.data.state").value("state-001"));
    }

    @Test
    void shouldReturnAccessCheckResult() throws Exception {
        when(feishuAuthService.accessCheck("S001")).thenReturn(
                new AccessCheckVo(true, 1001L, "企业竞赛试卷A", "exam", "not_started", "not_started", true)
        );

        mockMvc.perform(get("/app/session/S001/access-check"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.allowed").value(true))
                .andExpect(jsonPath("$.data.sessionId").value(1001))
                .andExpect(jsonPath("$.data.paperMode").value("exam"));
    }

    @Test
    void shouldHandleFeishuCallback() throws Exception {
        when(feishuAuthService.callback("ou_001", "S001:state-001"))
                .thenReturn(new FeishuCallbackVo("S001", "ou_001", true));

        mockMvc.perform(get("/app/auth/feishu/callback")
                        .param("code", "ou_001")
                        .param("state", "S001:state-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sessionCode").value("S001"))
                .andExpect(jsonPath("$.data.openId").value("ou_001"))
                .andExpect(jsonPath("$.data.loggedIn").value(true));
    }
}
