package com.zhangbo.exam.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.admin.controller.AdminSessionController;
import com.zhangbo.exam.admin.dto.SessionAccessLogQueryDto;
import com.zhangbo.exam.admin.dto.SessionCloseDto;
import com.zhangbo.exam.admin.dto.SessionPublishDto;
import com.zhangbo.exam.admin.dto.SessionSaveDto;
import com.zhangbo.exam.admin.vo.SessionActionResultVo;
import com.zhangbo.exam.admin.vo.SessionAccessLogListItemVo;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

@WebMvcTest(AdminSessionController.class)
class AdminSessionControllerTests {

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
    void shouldSaveSession() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:edit");
        when(sessionService.save(any(SessionSaveDto.class))).thenReturn(2001L);

        mockMvc.perform(post("/admin/session/save")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new SessionSaveDto(null, 1001L, "2026年第一场竞赛", "image", "https://example.com/bg.png", 1, 1)
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(2001));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:edit");
    }

    @Test
    void shouldPublishSession() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:publish");
        when(sessionService.publish(any(SessionPublishDto.class)))
                .thenReturn(new SessionActionResultVo(2001L, "published", 0, true));

        mockMvc.perform(post("/admin/session/publish")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SessionPublishDto(2001L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sessionId").value(2001))
                .andExpect(jsonPath("$.data.status").value("published"))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:publish");
    }

    @Test
    void shouldCloseSession() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:close");
        when(sessionService.close(any(SessionCloseDto.class)))
                .thenReturn(new SessionActionResultVo(2001L, "closed", 1, true));

        mockMvc.perform(post("/admin/session/close")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SessionCloseDto(2001L, "考试结束"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sessionId").value(2001))
                .andExpect(jsonPath("$.data.status").value("closed"))
                .andExpect(jsonPath("$.data.manualClosedFlag").value(1))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:close");
    }

    @Test
    void shouldReturnSessionAccessLogs() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:list");
        when(sessionService.listAccessLogs(any(SessionAccessLogQueryDto.class))).thenReturn(
                new PageResponse<>(1, List.of(
                        new SessionAccessLogListItemVo(
                                1L,
                                9001L,
                                2001L,
                                3001L,
                                "张三",
                                "enter",
                                "127.0.0.1",
                                "iPhone",
                                "Mozilla/5.0",
                                null,
                                LocalDateTime.of(2026, 3, 24, 12, 0)
                        )
                ))
        );

        mockMvc.perform(post("/admin/session/access-log/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new SessionAccessLogQueryDto(
                                        2001L,
                                        3001L,
                                        "enter",
                                        LocalDateTime.of(2026, 3, 24, 0, 0),
                                        LocalDateTime.of(2026, 3, 24, 23, 59, 59),
                                        1,
                                        10
                                )
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].sessionId").value(2001))
                .andExpect(jsonPath("$.data.records[0].userName").value("张三"))
                .andExpect(jsonPath("$.data.records[0].eventType").value("enter"));

        verify(sessionService).listAccessLogs(argThat((SessionAccessLogQueryDto dto) ->
                dto.sessionId().equals(2001L)
                        && dto.userId().equals(3001L)
                        && "enter".equals(dto.eventType())
                        && LocalDateTime.of(2026, 3, 24, 0, 0).equals(dto.createdAtFrom())
                        && LocalDateTime.of(2026, 3, 24, 23, 59, 59).equals(dto.createdAtTo())
                        && dto.pageNo().equals(1)
                        && dto.pageSize().equals(10)
        ));
        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:list");
    }
}
