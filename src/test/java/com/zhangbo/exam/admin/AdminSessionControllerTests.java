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
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

@WebMvcTest(AdminSessionController.class)
class AdminSessionControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SessionService sessionService;

    @MockBean
    private SessionReceiverService sessionReceiverService;

    @Test
    void shouldSaveSession() throws Exception {
        when(sessionService.save(any(SessionSaveDto.class))).thenReturn(2001L);

        mockMvc.perform(post("/admin/session/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new SessionSaveDto(null, 1001L, "2026年第一场竞赛", "image", "https://example.com/bg.png")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(2001));
    }

    @Test
    void shouldPublishSession() throws Exception {
        when(sessionService.publish(any(SessionPublishDto.class)))
                .thenReturn(new SessionActionResultVo(2001L, "published", 0, true));

        mockMvc.perform(post("/admin/session/publish")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SessionPublishDto(2001L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sessionId").value(2001))
                .andExpect(jsonPath("$.data.status").value("published"))
                .andExpect(jsonPath("$.data.success").value(true));
    }

    @Test
    void shouldCloseSession() throws Exception {
        when(sessionService.close(any(SessionCloseDto.class)))
                .thenReturn(new SessionActionResultVo(2001L, "closed", 1, true));

        mockMvc.perform(post("/admin/session/close")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SessionCloseDto(2001L, "考试结束"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sessionId").value(2001))
                .andExpect(jsonPath("$.data.status").value("closed"))
                .andExpect(jsonPath("$.data.manualClosedFlag").value(1))
                .andExpect(jsonPath("$.data.success").value(true));
    }

    @Test
    void shouldReturnSessionAccessLogs() throws Exception {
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
    }
}
