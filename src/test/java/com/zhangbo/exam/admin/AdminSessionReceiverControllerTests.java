package com.zhangbo.exam.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.admin.controller.AdminSessionReceiverController;
import com.zhangbo.exam.admin.support.AdminSessionSendCardLogListSupport;
import com.zhangbo.exam.admin.dto.SessionReceiverImportDto;
import com.zhangbo.exam.admin.dto.SessionSendCardBatchQueryDto;
import com.zhangbo.exam.admin.dto.SessionSendCardDto;
import com.zhangbo.exam.admin.dto.SessionSendCardLogQueryDto;
import com.zhangbo.exam.admin.vo.SessionSendCardLogItemVo;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchRetryResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchRetryItemVo;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchSummaryVo;
import com.zhangbo.exam.admin.vo.SessionReceiverImportResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardRetryResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardResultVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.session.service.SessionReceiverService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminSessionReceiverController.class)
class AdminSessionReceiverControllerTests {

    private static final String AUTHORIZATION = "Bearer token-001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SessionReceiverService sessionReceiverService;

    @MockBean
    private AdminPermissionGuard adminPermissionGuard;

    @Test
    void shouldImportSessionReceivers() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:import");
        when(sessionReceiverService.importReceivers(any(SessionReceiverImportDto.class)))
                .thenReturn(new SessionReceiverImportResultVo(2001L, 2, 2, true));

        mockMvc.perform(post("/admin/session/receiver/import")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SessionReceiverImportDto(2001L, List.of(10L, 11L)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sessionId").value(2001))
                .andExpect(jsonPath("$.data.importedCount").value(2))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:import");
    }

    @Test
    void shouldImportSessionReceiversFromExcel() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:import");
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "receivers.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "fake".getBytes()
        );
        when(sessionReceiverService.importReceiversFromExcel(eq(2001L), any()))
                .thenReturn(new SessionReceiverImportResultVo(2001L, 2, 2, true));

        mockMvc.perform(multipart("/admin/session/receiver/import")
                        .file(file)
                        .header("Authorization", AUTHORIZATION)
                        .param("sessionId", "2001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sessionId").value(2001))
                .andExpect(jsonPath("$.data.importedCount").value(2))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:import");
    }

    @Test
    void shouldSendCardsForSessionReceivers() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:send");
        when(sessionReceiverService.sendCards(any(SessionSendCardDto.class)))
                .thenReturn(new SessionSendCardResultVo(2001L, 2, 2, "SEND-001", true));

        mockMvc.perform(post("/admin/session/send-card")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SessionSendCardDto(2001L, List.of(10L, 11L)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sessionId").value(2001))
                .andExpect(jsonPath("$.data.sentCount").value(2))
                .andExpect(jsonPath("$.data.batchNo").value("SEND-001"))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:send");
    }

    @Test
    void shouldRetrySingleFailedCard() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:send");
        when(sessionReceiverService.retrySendCard(5001L))
                .thenReturn(new SessionSendCardRetryResultVo(2001L, 5001L, "sent", "msg_002", 0, "RETRY-001", true));

        mockMvc.perform(post("/admin/session/send-card/retry/5001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sessionId").value(2001))
                .andExpect(jsonPath("$.data.receiverId").value(5001))
                .andExpect(jsonPath("$.data.receiveStatus").value("sent"))
                .andExpect(jsonPath("$.data.cardMessageId").value("msg_002"))
                .andExpect(jsonPath("$.data.batchNo").value("RETRY-001"))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:send");
    }

    @Test
    void shouldBatchRetryFailedCards() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:send");
        when(sessionReceiverService.batchRetrySendCards(any()))
                .thenReturn(new SessionSendCardBatchRetryResultVo(
                        2,
                        1,
                        1,
                        "RETRY-BATCH-001",
                        true,
                        List.of(
                                new SessionSendCardBatchRetryItemVo(5001L, true, "sent", "msg_001", null, 0),
                                new SessionSendCardBatchRetryItemVo(5002L, false, "failed", null, "飞书授权失败", 20002)
                        )
                ));

        mockMvc.perform(post("/admin/session/send-card/retry/batch")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(AdminSessionReceiverBatchRetrySupport.requestJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.totalCount").value(2))
                .andExpect(jsonPath("$.data.successCount").value(1))
                .andExpect(jsonPath("$.data.failedCount").value(1))
                .andExpect(jsonPath("$.data.batchNo").value("RETRY-BATCH-001"))
                .andExpect(jsonPath("$.data.success").value(true))
                .andExpect(jsonPath("$.data.items[0].receiverId").value(5001))
                .andExpect(jsonPath("$.data.items[1].errorMessage").value("飞书授权失败"))
                .andExpect(jsonPath("$.data.items[1].errorCode").value(20002));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "session:send");
    }

    @Test
    void shouldReturnSendCardLogsForReceiver() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "sendcard:batch:list");
        when(sessionReceiverService.listSendCardLogs(5001L)).thenReturn(List.of(
                new SessionSendCardLogItemVo(5001L, "send_card_item", true, "msg_001", null, 0, null, "SEND-001",
                        LocalDateTime.of(2026, 3, 24, 13, 30)),
                new SessionSendCardLogItemVo(5001L, "retry_send_card_item", false, null, "飞书授权失败", 20002, "20002", "RETRY-001",
                        LocalDateTime.of(2026, 3, 24, 14, 0))
        ));

        mockMvc.perform(get("/admin/session/send-card/logs/5001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].receiverId").value(5001))
                .andExpect(jsonPath("$.data[0].operationType").value("send_card_item"))
                .andExpect(jsonPath("$.data[0].batchNo").value("SEND-001"))
                .andExpect(jsonPath("$.data[0].errorCode").value(0))
                .andExpect(jsonPath("$.data[1].success").value(false))
                .andExpect(jsonPath("$.data[1].errorCode").value(20002))
                .andExpect(jsonPath("$.data[1].rawErrorCode").value("20002"))
                .andExpect(jsonPath("$.data[1].errorMessage").value("飞书授权失败"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "sendcard:batch:list");
    }

    @Test
    void shouldReturnSendCardLogsForBatch() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "sendcard:batch:list");
        when(sessionReceiverService.listSendCardLogsByBatchNo("SEND-BATCH-001")).thenReturn(List.of(
                new SessionSendCardLogItemVo(5001L, "send_card_item", true, "msg_001", null, 0, null, "SEND-BATCH-001",
                        LocalDateTime.of(2026, 3, 24, 13, 30)),
                new SessionSendCardLogItemVo(5002L, "send_card_item", false, null, "飞书授权失败", 20002, "raw-20002", "SEND-BATCH-001",
                        LocalDateTime.of(2026, 3, 24, 13, 31))
        ));

        mockMvc.perform(get("/admin/session/send-card/batch-logs/SEND-BATCH-001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].receiverId").value(5001))
                .andExpect(jsonPath("$.data[0].batchNo").value("SEND-BATCH-001"))
                .andExpect(jsonPath("$.data[1].receiverId").value(5002))
                .andExpect(jsonPath("$.data[1].errorCode").value(20002))
                .andExpect(jsonPath("$.data[1].rawErrorCode").value("raw-20002"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "sendcard:batch:list");
    }

    @Test
    void shouldReturnSendCardLogPage() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "sendcard:batch:list");
        when(sessionReceiverService.listSendCardLogs(any(SessionSendCardLogQueryDto.class))).thenReturn(
                new PageResponse<>(1, List.of(
                        new SessionSendCardLogItemVo(5001L, "retry_send_card_item", false, null, "飞书授权失败", 20002, "20002", "RETRY-002",
                                LocalDateTime.of(2026, 3, 24, 14, 0))
                ))
        );

        mockMvc.perform(post("/admin/session/send-card/log/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(AdminSessionSendCardLogListSupport.requestJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].receiverId").value(5001))
                .andExpect(jsonPath("$.data.records[0].operationType").value("retry_send_card_item"))
                .andExpect(jsonPath("$.data.records[0].success").value(false))
                .andExpect(jsonPath("$.data.records[0].errorCode").value(20002))
                .andExpect(jsonPath("$.data.records[0].rawErrorCode").value("20002"))
                .andExpect(jsonPath("$.data.records[0].batchNo").value("RETRY-002"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "sendcard:batch:list");
    }

    @Test
    void shouldReturnSendCardBatchLogPage() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "sendcard:batch:list");
        when(sessionReceiverService.listSendCardLogsByBatch(any(SessionSendCardLogQueryDto.class))).thenReturn(
                new PageResponse<>(1, List.of(
                        new SessionSendCardLogItemVo(5002L, "send_card_item", false, null, "飞书授权失败", 20002, "raw-20002", "SEND-BATCH-001",
                                LocalDateTime.of(2026, 3, 24, 13, 31))
                ))
        );

        mockMvc.perform(post("/admin/session/send-card/batch-log/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "batchNo": "SEND-BATCH-001",
                                  "success": false,
                                  "errorCode": 20002,
                                  "rawErrorCode": "raw-20002",
                                  "createdAtFrom": "2026-03-24T13:00:00",
                                  "createdAtTo": "2026-03-24T14:00:00",
                                  "pageNo": 1,
                                  "pageSize": 20
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].receiverId").value(5002))
                .andExpect(jsonPath("$.data.records[0].batchNo").value("SEND-BATCH-001"))
                .andExpect(jsonPath("$.data.records[0].errorCode").value(20002))
                .andExpect(jsonPath("$.data.records[0].rawErrorCode").value("raw-20002"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "sendcard:batch:list");
    }

    @Test
    void shouldReturnSendCardBatchSummary() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "sendcard:batch:list");
        when(sessionReceiverService.getSendCardBatchSummary("SEND-BATCH-001"))
                .thenReturn(new SessionSendCardBatchSummaryVo(
                        "SEND-BATCH-001",
                        2001L,
                        2,
                        1,
                        1,
                        "partial_failed",
                        20002,
                        "raw-20002",
                        "飞书授权失败",
                        LocalDateTime.of(2026, 3, 24, 13, 0),
                        LocalDateTime.of(2026, 3, 24, 13, 5)
                ));

        mockMvc.perform(get("/admin/session/send-card/batch-summary/SEND-BATCH-001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.batchNo").value("SEND-BATCH-001"))
                .andExpect(jsonPath("$.data.sessionId").value(2001))
                .andExpect(jsonPath("$.data.totalCount").value(2))
                .andExpect(jsonPath("$.data.successCount").value(1))
                .andExpect(jsonPath("$.data.failedCount").value(1))
                .andExpect(jsonPath("$.data.batchStatus").value("partial_failed"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "sendcard:batch:list");
    }

    @Test
    void shouldReturnSendCardBatchList() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "sendcard:batch:list");
        when(sessionReceiverService.listSendCardBatchSummaries(any(SessionSendCardBatchQueryDto.class)))
                .thenReturn(new PageResponse<>(1, List.of(
                        new SessionSendCardBatchSummaryVo(
                                "SEND-BATCH-001",
                                2001L,
                                2,
                                1,
                                1,
                                "partial_failed",
                                20002,
                                "raw-20002",
                                "飞书授权失败",
                                LocalDateTime.of(2026, 3, 24, 13, 0),
                                LocalDateTime.of(2026, 3, 24, 13, 5)
                        )
                )));

        mockMvc.perform(post("/admin/session/send-card/batch/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sessionId": 2001,
                                  "batchNo": "SEND-BATCH",
                                  "hasFailed": true,
                                  "errorCode": 20002,
                                  "rawErrorCode": "raw-20002",
                                  "batchStatus": "partial_failed",
                                  "createdAtFrom": "2026-03-24T12:00:00",
                                  "createdAtTo": "2026-03-24T14:00:00",
                                  "pageNo": 1,
                                  "pageSize": 20
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].batchNo").value("SEND-BATCH-001"))
                .andExpect(jsonPath("$.data.records[0].sessionId").value(2001))
                .andExpect(jsonPath("$.data.records[0].successCount").value(1))
                .andExpect(jsonPath("$.data.records[0].failedCount").value(1))
                .andExpect(jsonPath("$.data.records[0].batchStatus").value("partial_failed"))
                .andExpect(jsonPath("$.data.records[0].latestErrorCode").value(20002))
                .andExpect(jsonPath("$.data.records[0].latestRawErrorCode").value("raw-20002"))
                .andExpect(jsonPath("$.data.records[0].latestErrorMessage").value("飞书授权失败"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "sendcard:batch:list");
    }
}
