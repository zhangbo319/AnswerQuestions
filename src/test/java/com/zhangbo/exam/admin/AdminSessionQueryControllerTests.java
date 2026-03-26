package com.zhangbo.exam.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.admin.controller.AdminSessionController;
import com.zhangbo.exam.admin.dto.SessionQueryDto;
import com.zhangbo.exam.admin.dto.SessionReceiverQueryDto;
import com.zhangbo.exam.admin.vo.SessionDetailVo;
import com.zhangbo.exam.admin.vo.SessionListItemVo;
import com.zhangbo.exam.admin.vo.SessionReceiverListItemVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.session.service.SessionReceiverService;
import com.zhangbo.exam.domain.session.service.SessionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminSessionController.class)
class AdminSessionQueryControllerTests {

    private static final String AUTHORIZATION = "Bearer token-001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SessionService sessionService;

    @MockBean
    private SessionReceiverService sessionReceiverService;

    @MockBean
    private AdminPermissionGuard adminPermissionGuard;

    @Test
    void shouldReturnSessionList() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:list");
        when(sessionService.list(any(SessionQueryDto.class))).thenReturn(
                new PageResponse<>(1, List.of(new SessionListItemVo(
                        2001L, "2026年第一场竞赛", "S-20260323-001", "published", "企业竞赛试卷A", 0, 1, 1
                )))
        );

        mockMvc.perform(post("/admin/session/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SessionQueryDto("竞赛", "published", 1, 20))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].sessionName").value("2026年第一场竞赛"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:list");
    }

    @Test
    void shouldReturnSessionDetail() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:list");
        when(sessionService.detail(eq(2001L))).thenReturn(
                new SessionDetailVo(2001L, 1001L, "2026年第一场竞赛", "S-20260323-001", "published", "image", "https://example.com/bg.png", 0, 1, 1)
        );

        mockMvc.perform(get("/admin/session/2001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").value(2001))
                .andExpect(jsonPath("$.data.status").value("published"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:list");
    }

    @Test
    void shouldReturnSessionReceiverList() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:list");
        when(sessionReceiverService.list(any(SessionReceiverQueryDto.class))).thenReturn(
                new PageResponse<>(1, List.of(new SessionReceiverListItemVo(
                        5001L, 10L, "张三", "10001", "技术部", "sent", "not_started", "msg_001",
                        LocalDateTime.of(2026, 3, 24, 13, 0), "发送成功", 0
                )))
        );

        mockMvc.perform(post("/admin/session/receiver/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SessionReceiverQueryDto(
                                2001L,
                                "张三",
                                "sent",
                                10L,
                                "not_started",
                                null,
                                null,
                                true,
                                LocalDateTime.of(2026, 3, 24, 12, 0),
                                LocalDateTime.of(2026, 3, 24, 14, 0),
                                1,
                                20
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].userName").value("张三"))
                .andExpect(jsonPath("$.data.records[0].receiveStatus").value("sent"))
                .andExpect(jsonPath("$.data.records[0].cardMessageId").value("msg_001"))
                .andExpect(jsonPath("$.data.records[0].sendErrorCode").value(0))
                .andExpect(jsonPath("$.data.records[0].sendErrorMessage").value("发送成功"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:list");
    }
}
