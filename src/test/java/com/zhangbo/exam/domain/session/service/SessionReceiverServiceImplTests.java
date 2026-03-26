package com.zhangbo.exam.domain.session.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhangbo.exam.admin.dto.SessionReceiverImportDto;
import com.zhangbo.exam.admin.dto.SessionSendCardBatchQueryDto;
import com.zhangbo.exam.admin.dto.SessionSendCardDto;
import com.zhangbo.exam.admin.dto.SessionSendCardBatchRetryDto;
import com.zhangbo.exam.admin.dto.SessionSendCardLogQueryDto;
import com.zhangbo.exam.admin.vo.SessionReceiverImportResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchRetryResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchRetryItemVo;
import com.zhangbo.exam.admin.vo.SessionSendCardLogItemVo;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchSummaryVo;
import com.zhangbo.exam.admin.vo.SessionSendCardRetryResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardResultVo;
import com.zhangbo.exam.common.exception.BizException;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.paper.entity.ExamPaperEntity;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.session.entity.ExamSessionEntity;
import com.zhangbo.exam.domain.session.entity.ExamSessionReceiverEntity;
import com.zhangbo.exam.domain.session.entity.SessionReceiverSendLogEntity;
import com.zhangbo.exam.domain.session.mapper.ExamSessionMapper;
import com.zhangbo.exam.domain.session.mapper.ExamSessionReceiverMapper;
import com.zhangbo.exam.domain.session.mapper.SessionReceiverSendLogMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import com.zhangbo.exam.feishu.service.FeishuCardSendResult;
import com.zhangbo.exam.feishu.service.FeishuOpenApiClient;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionReceiverServiceImplTests {

    @Mock
    private ExamSessionMapper examSessionMapper;

    @Mock
    private ExamSessionReceiverMapper examSessionReceiverMapper;

    @Mock
    private FeishuUserMapper feishuUserMapper;

    @Mock
    private ExamPaperMapper examPaperMapper;

    @Mock
    private FeishuOpenApiClient feishuOpenApiClient;

    @Mock
    private ReportExportJobLogMapper reportExportJobLogMapper;

    @Mock
    private SessionReceiverSendLogMapper sessionReceiverSendLogMapper;

    @InjectMocks
    private SessionReceiverServiceImpl sessionReceiverService;

    @Test
    void shouldImportSessionReceiversByUserIds() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("published"));
        when(feishuUserMapper.selectBatchIds(List.of(10L, 11L))).thenReturn(List.of(buildUser(10L), buildUser(11L)));
        when(examSessionReceiverMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        SessionReceiverImportResultVo result = sessionReceiverService.importReceivers(
                new SessionReceiverImportDto(2001L, List.of(10L, 11L))
        );

        assertEquals(2001L, result.sessionId());
        assertEquals(2, result.importedCount());
        assertEquals(2, result.totalCount());
        verify(examSessionReceiverMapper, times(2)).insert(any(ExamSessionReceiverEntity.class));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("session", logCaptor.getValue().getTargetType());
        assertEquals("import_receivers", logCaptor.getValue().getOperationType());
        assertEquals(2001L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldSendCardsAndUpdateReceiverStatus() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("published"));
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(examSessionReceiverMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildReceiver(5001L, 2001L, 10L),
                buildReceiver(5002L, 2001L, 11L)
        ));
        when(feishuUserMapper.selectBatchIds(List.of(10L, 11L))).thenReturn(List.of(buildUser(10L), buildUser(11L)));
        when(feishuOpenApiClient.sendExamCard(any(), any(), any()))
                .thenReturn(new FeishuCardSendResult("msg_001"));

        SessionSendCardResultVo result = sessionReceiverService.sendCards(new SessionSendCardDto(2001L, List.of(10L, 11L)));

        assertEquals(2001L, result.sessionId());
        assertEquals(2, result.sentCount());
        assertEquals(2, result.totalCount());
        assertEquals(true, result.success());
        assertNotNull(result.batchNo());
        ArgumentCaptor<ExamSessionReceiverEntity> captor = ArgumentCaptor.forClass(ExamSessionReceiverEntity.class);
        verify(examSessionReceiverMapper, times(2)).updateById(captor.capture());
        assertEquals("sent", captor.getAllValues().get(0).getReceiveStatus());
        assertEquals("msg_001", captor.getAllValues().get(0).getCardMessageId());
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper, atLeastOnce()).insert(logCaptor.capture());
        assertEquals("session", logCaptor.getAllValues().get(logCaptor.getAllValues().size() - 1).getTargetType());
        assertEquals("send_card", logCaptor.getAllValues().get(logCaptor.getAllValues().size() - 1).getOperationType());
        assertEquals(2001L, logCaptor.getAllValues().get(logCaptor.getAllValues().size() - 1).getTargetId());
        boolean hasReceiverLog = logCaptor.getAllValues().stream()
                .anyMatch(log -> "session_receiver".equals(log.getTargetType())
                        && "send_card_item".equals(log.getOperationType())
                        && Objects.equals(5001L, log.getTargetId())
                        && Integer.valueOf(1).equals(log.getSuccessFlag())
                        && Integer.valueOf(0).equals(log.getErrorCode())
                        && "msg_001".equals(log.getCardMessageId()));
        assertEquals(true, hasReceiverLog);
        ArgumentCaptor<SessionReceiverSendLogEntity> sendLogCaptor = ArgumentCaptor.forClass(SessionReceiverSendLogEntity.class);
        verify(sessionReceiverSendLogMapper, times(2)).insert(sendLogCaptor.capture());
        assertTrue(sendLogCaptor.getAllValues().stream().allMatch(log -> log.getBatchNo() != null && !log.getBatchNo().isBlank()));
        assertEquals(null, sendLogCaptor.getAllValues().get(0).getRawErrorCode());
    }

    @Test
    void shouldMarkReceiverFailedWhenSendCardFails() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("published"));
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(examSessionReceiverMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildReceiver(5001L, 2001L, 10L),
                buildReceiver(5002L, 2001L, 11L)
        ));
        when(feishuUserMapper.selectBatchIds(List.of(10L, 11L))).thenReturn(List.of(buildUser(10L), buildUser(11L)));
        when(feishuOpenApiClient.sendExamCard("ou_10", "S-20260323-001", "企业竞赛试卷A"))
                .thenReturn(new FeishuCardSendResult("msg_001"));
        when(feishuOpenApiClient.sendExamCard("ou_11", "S-20260323-001", "企业竞赛试卷A"))
                .thenThrow(new BizException(com.zhangbo.exam.common.enums.ErrorCodeEnum.FEISHU_AUTH_FAILED));

        SessionSendCardResultVo result = sessionReceiverService.sendCards(new SessionSendCardDto(2001L, List.of(10L, 11L)));

        assertEquals(1, result.sentCount());
        assertEquals(2, result.totalCount());
        assertEquals(false, result.success());
        assertNotNull(result.batchNo());
        ArgumentCaptor<ExamSessionReceiverEntity> captor = ArgumentCaptor.forClass(ExamSessionReceiverEntity.class);
        verify(examSessionReceiverMapper, times(2)).updateById(captor.capture());
        assertEquals("sent", captor.getAllValues().get(0).getReceiveStatus());
        assertEquals("failed", captor.getAllValues().get(1).getReceiveStatus());
        assertEquals("飞书授权失败", captor.getAllValues().get(1).getSendErrorMessage());
        assertEquals(20002, captor.getAllValues().get(1).getSendErrorCode());
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper, atLeastOnce()).insert(logCaptor.capture());
        boolean hasFailedReceiverLog = logCaptor.getAllValues().stream()
                .anyMatch(log -> "session_receiver".equals(log.getTargetType())
                        && "send_card_item".equals(log.getOperationType())
                        && Objects.equals(5002L, log.getTargetId())
                        && Integer.valueOf(0).equals(log.getSuccessFlag())
                        && Integer.valueOf(20002).equals(log.getErrorCode())
                        && "飞书授权失败".equals(log.getErrorMessage())
                        && log.getContentJson() != null
                        && log.getContentJson().contains("\"success\":false"));
        assertEquals(true, hasFailedReceiverLog);
        ArgumentCaptor<SessionReceiverSendLogEntity> sendLogCaptor = ArgumentCaptor.forClass(SessionReceiverSendLogEntity.class);
        verify(sessionReceiverSendLogMapper, times(2)).insert(sendLogCaptor.capture());
        assertEquals("20002", sendLogCaptor.getAllValues().get(1).getRawErrorCode());
    }

    @Test
    void shouldRetrySingleFailedCard() {
        ExamSessionReceiverEntity failedReceiver = buildReceiver(5001L, 2001L, 10L);
        failedReceiver.setReceiveStatus("failed");
        failedReceiver.setReceiveTime(LocalDateTime.of(2026, 3, 24, 13, 30));
        when(examSessionReceiverMapper.selectById(5001L)).thenReturn(failedReceiver);
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("published"));
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(feishuUserMapper.selectById(10L)).thenReturn(buildUser(10L));
        when(feishuOpenApiClient.sendExamCard("ou_10", "S-20260323-001", "企业竞赛试卷A"))
                .thenReturn(new FeishuCardSendResult("msg_retry_001"));

        SessionSendCardRetryResultVo result = sessionReceiverService.retrySendCard(5001L);

        assertEquals(2001L, result.sessionId());
        assertEquals(5001L, result.receiverId());
        assertEquals("sent", result.receiveStatus());
        assertEquals("msg_retry_001", result.cardMessageId());
        assertEquals(true, result.success());
        assertNotNull(result.batchNo());
        verify(examSessionReceiverMapper).updateById(any(ExamSessionReceiverEntity.class));
        verify(reportExportJobLogMapper, atLeastOnce()).insert(any(ReportExportJobLogEntity.class));
        ArgumentCaptor<SessionReceiverSendLogEntity> sendLogCaptor = ArgumentCaptor.forClass(SessionReceiverSendLogEntity.class);
        verify(sessionReceiverSendLogMapper).insert(sendLogCaptor.capture());
        assertTrue(sendLogCaptor.getValue().getBatchNo() != null && !sendLogCaptor.getValue().getBatchNo().isBlank());
    }

    @Test
    void shouldKeepSendErrorMessageWhenRetrySingleFailedCardStillFails() {
        ExamSessionReceiverEntity failedReceiver = buildReceiver(5001L, 2001L, 10L);
        failedReceiver.setReceiveStatus("failed");
        when(examSessionReceiverMapper.selectById(5001L)).thenReturn(failedReceiver);
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("published"));
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(feishuUserMapper.selectById(10L)).thenReturn(buildUser(10L));
        when(feishuOpenApiClient.sendExamCard("ou_10", "S-20260323-001", "企业竞赛试卷A"))
                .thenThrow(new BizException(com.zhangbo.exam.common.enums.ErrorCodeEnum.FEISHU_AUTH_FAILED));

        SessionSendCardRetryResultVo result = sessionReceiverService.retrySendCard(5001L);

        assertEquals("failed", result.receiveStatus());
        assertEquals(20002, result.errorCode());
        assertNotNull(result.batchNo());
        ArgumentCaptor<ExamSessionReceiverEntity> captor = ArgumentCaptor.forClass(ExamSessionReceiverEntity.class);
        verify(examSessionReceiverMapper).updateById(captor.capture());
        assertEquals("飞书授权失败", captor.getValue().getSendErrorMessage());
        assertEquals(20002, captor.getValue().getSendErrorCode());
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper, atLeastOnce()).insert(logCaptor.capture());
        boolean hasRetryReceiverLog = logCaptor.getAllValues().stream()
                .anyMatch(log -> "session_receiver".equals(log.getTargetType())
                        && "retry_send_card_item".equals(log.getOperationType())
                        && Objects.equals(5001L, log.getTargetId())
                        && Integer.valueOf(0).equals(log.getSuccessFlag())
                        && Integer.valueOf(20002).equals(log.getErrorCode())
                        && "飞书授权失败".equals(log.getErrorMessage())
                        && log.getContentJson() != null
                        && log.getContentJson().contains("\"success\":false"));
        assertEquals(true, hasRetryReceiverLog);
        ArgumentCaptor<SessionReceiverSendLogEntity> sendLogCaptor = ArgumentCaptor.forClass(SessionReceiverSendLogEntity.class);
        verify(sessionReceiverSendLogMapper).insert(sendLogCaptor.capture());
        assertEquals("20002", sendLogCaptor.getValue().getRawErrorCode());
    }

    @Test
    void shouldRejectRetryWhenReceiverStatusIsNotFailed() {
        ExamSessionReceiverEntity receiver = buildReceiver(5001L, 2001L, 10L);
        receiver.setReceiveStatus("sent");
        when(examSessionReceiverMapper.selectById(5001L)).thenReturn(receiver);

        assertThrows(BizException.class, () -> sessionReceiverService.retrySendCard(5001L));
    }

    @Test
    void shouldBatchRetryFailedCards() {
        ExamSessionReceiverEntity first = buildReceiver(5001L, 2001L, 10L);
        first.setReceiveStatus("failed");
        ExamSessionReceiverEntity second = buildReceiver(5002L, 2001L, 11L);
        second.setReceiveStatus("sent");
        when(examSessionReceiverMapper.selectById(5001L)).thenReturn(first);
        when(examSessionReceiverMapper.selectById(5002L)).thenReturn(second);
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("published"));
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(feishuUserMapper.selectById(10L)).thenReturn(buildUser(10L));
        when(feishuOpenApiClient.sendExamCard("ou_10", "S-20260323-001", "企业竞赛试卷A"))
                .thenReturn(new FeishuCardSendResult("msg_batch_retry_001"));

        SessionSendCardBatchRetryResultVo result = sessionReceiverService.batchRetrySendCards(
                new SessionSendCardBatchRetryDto(List.of(5001L, 5002L))
        );

        assertEquals(2, result.totalCount());
        assertEquals(1, result.successCount());
        assertEquals(1, result.failedCount());
        assertEquals(true, result.success());
        assertNotNull(result.batchNo());
        assertEquals(2, result.items().size());
        SessionSendCardBatchRetryItemVo firstItem = result.items().get(0);
        assertEquals(5001L, firstItem.receiverId());
        assertEquals(true, firstItem.success());
        SessionSendCardBatchRetryItemVo secondItem = result.items().get(1);
        assertEquals(5002L, secondItem.receiverId());
        assertEquals(false, secondItem.success());
        assertTrue(secondItem.errorMessage() != null && !secondItem.errorMessage().isBlank());
        assertEquals(30008, secondItem.errorCode());
    }

    @Test
    void shouldListSendCardLogsForReceiver() {
        SessionReceiverSendLogEntity firstLog = new SessionReceiverSendLogEntity();
        firstLog.setReceiverId(5001L);
        firstLog.setOperationType("send_card_item");
        firstLog.setSuccessFlag(1);
        firstLog.setCardMessageId("msg_001");
        firstLog.setErrorCode(0);
        firstLog.setBatchNo("SEND-001");
        firstLog.setCreatedAt(LocalDateTime.of(2026, 3, 24, 13, 30));
        SessionReceiverSendLogEntity secondLog = new SessionReceiverSendLogEntity();
        secondLog.setReceiverId(5001L);
        secondLog.setOperationType("retry_send_card_item");
        secondLog.setSuccessFlag(0);
        secondLog.setErrorCode(20002);
        secondLog.setRawErrorCode("20002");
        secondLog.setErrorMessage("飞书授权失败");
        secondLog.setBatchNo("RETRY-001");
        secondLog.setCreatedAt(LocalDateTime.of(2026, 3, 24, 14, 0));
        when(sessionReceiverSendLogMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(firstLog, secondLog));

        List<SessionSendCardLogItemVo> result = sessionReceiverService.listSendCardLogs(5001L);

        assertEquals(2, result.size());
        assertEquals("send_card_item", result.get(0).operationType());
        assertEquals(true, result.get(0).success());
        assertEquals("msg_001", result.get(0).cardMessageId());
        assertEquals(0, result.get(0).errorCode());
        assertEquals("SEND-001", result.get(0).batchNo());
        assertEquals("retry_send_card_item", result.get(1).operationType());
        assertEquals(false, result.get(1).success());
        assertEquals(20002, result.get(1).errorCode());
        assertEquals("20002", result.get(1).rawErrorCode());
        assertEquals("飞书授权失败", result.get(1).errorMessage());
    }

    @Test
    void shouldListSendCardLogsForBatchNo() {
        SessionReceiverSendLogEntity firstLog = new SessionReceiverSendLogEntity();
        firstLog.setReceiverId(5001L);
        firstLog.setOperationType("send_card_item");
        firstLog.setSuccessFlag(1);
        firstLog.setCardMessageId("msg_001");
        firstLog.setErrorCode(0);
        firstLog.setBatchNo("SEND-BATCH-001");
        firstLog.setCreatedAt(LocalDateTime.of(2026, 3, 24, 13, 30));
        SessionReceiverSendLogEntity secondLog = new SessionReceiverSendLogEntity();
        secondLog.setReceiverId(5002L);
        secondLog.setOperationType("send_card_item");
        secondLog.setSuccessFlag(0);
        secondLog.setErrorCode(20002);
        secondLog.setRawErrorCode("raw-20002");
        secondLog.setErrorMessage("飞书授权失败");
        secondLog.setBatchNo("SEND-BATCH-001");
        secondLog.setCreatedAt(LocalDateTime.of(2026, 3, 24, 13, 31));
        when(sessionReceiverSendLogMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(firstLog, secondLog));

        List<SessionSendCardLogItemVo> result = sessionReceiverService.listSendCardLogsByBatchNo("SEND-BATCH-001");

        assertEquals(2, result.size());
        assertEquals(5001L, result.get(0).receiverId());
        assertEquals("SEND-BATCH-001", result.get(0).batchNo());
        assertEquals(5002L, result.get(1).receiverId());
        assertEquals("raw-20002", result.get(1).rawErrorCode());
    }

    @Test
    void shouldListSendCardLogPageWithFilters() {
        SessionReceiverSendLogEntity secondLog = new SessionReceiverSendLogEntity();
        secondLog.setReceiverId(5001L);
        secondLog.setOperationType("retry_send_card_item");
        secondLog.setSuccessFlag(0);
        secondLog.setErrorCode(20002);
        secondLog.setRawErrorCode("20002");
        secondLog.setErrorMessage("飞书授权失败");
        secondLog.setBatchNo("RETRY-002");
        secondLog.setCreatedAt(LocalDateTime.of(2026, 3, 24, 14, 0));
        Page<SessionReceiverSendLogEntity> page = new Page<>(1, 20);
        page.setTotal(1);
        page.setRecords(List.of(secondLog));
        when(sessionReceiverSendLogMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        PageResponse<SessionSendCardLogItemVo> result = sessionReceiverService.listSendCardLogs(
                new SessionSendCardLogQueryDto(
                        5001L,
                        "retry_send_card_item",
                        false,
                        20002,
                        "20002",
                        "RETRY-002",
                        LocalDateTime.of(2026, 3, 24, 13, 45),
                        LocalDateTime.of(2026, 3, 24, 14, 15),
                        1,
                        20
                )
        );

        assertEquals(1, result.getTotal());
        assertEquals("retry_send_card_item", result.getRecords().get(0).operationType());
        assertEquals(false, result.getRecords().get(0).success());
        assertEquals(20002, result.getRecords().get(0).errorCode());
        assertEquals("20002", result.getRecords().get(0).rawErrorCode());
        assertEquals("RETRY-002", result.getRecords().get(0).batchNo());
        assertEquals("飞书授权失败", result.getRecords().get(0).errorMessage());
    }

    @Test
    void shouldPaginateSendCardLogPageAfterFiltering() {
        SessionReceiverSendLogEntity secondLog = new SessionReceiverSendLogEntity();
        secondLog.setReceiverId(5001L);
        secondLog.setOperationType("send_card_item");
        secondLog.setSuccessFlag(1);
        secondLog.setCardMessageId("msg_002");
        secondLog.setErrorCode(0);
        secondLog.setBatchNo("SEND-002");
        secondLog.setCreatedAt(LocalDateTime.of(2026, 3, 24, 13, 5));
        Page<SessionReceiverSendLogEntity> page = new Page<>(2, 1);
        page.setTotal(3);
        page.setRecords(List.of(secondLog));
        when(sessionReceiverSendLogMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        PageResponse<SessionSendCardLogItemVo> result = sessionReceiverService.listSendCardLogs(
                new SessionSendCardLogQueryDto(
                        5001L,
                        "send_card_item",
                        true,
                        0,
                        null,
                        "SEND-002",
                        null,
                        null,
                        2,
                        1
                )
        );

        assertEquals(3, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals("msg_002", result.getRecords().get(0).cardMessageId());
        assertEquals("SEND-002", result.getRecords().get(0).batchNo());
        verify(sessionReceiverSendLogMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        verify(reportExportJobLogMapper, never()).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    void shouldFilterSendCardLogPageByRawErrorCodeAndBatchNo() {
        SessionReceiverSendLogEntity log = new SessionReceiverSendLogEntity();
        log.setReceiverId(5001L);
        log.setOperationType("retry_send_card_item");
        log.setSuccessFlag(0);
        log.setErrorCode(20002);
        log.setRawErrorCode("raw-20002");
        log.setErrorMessage("飞书授权失败");
        log.setBatchNo("RETRY-BATCH-001");
        log.setCreatedAt(LocalDateTime.of(2026, 3, 24, 14, 30));
        Page<SessionReceiverSendLogEntity> page = new Page<>(1, 20);
        page.setTotal(1);
        page.setRecords(List.of(log));
        when(sessionReceiverSendLogMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        PageResponse<SessionSendCardLogItemVo> result = sessionReceiverService.listSendCardLogs(
                new SessionSendCardLogQueryDto(
                        5001L,
                        "retry_send_card_item",
                        false,
                        20002,
                        "raw-20002",
                        "RETRY-BATCH-001",
                        LocalDateTime.of(2026, 3, 24, 14, 0),
                        LocalDateTime.of(2026, 3, 24, 15, 0),
                        1,
                        20
                )
        );

        assertEquals(1, result.getTotal());
        assertEquals("raw-20002", result.getRecords().get(0).rawErrorCode());
        assertEquals("RETRY-BATCH-001", result.getRecords().get(0).batchNo());
        verify(sessionReceiverSendLogMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    void shouldListSendCardBatchLogPage() {
        SessionReceiverSendLogEntity log = new SessionReceiverSendLogEntity();
        log.setReceiverId(5002L);
        log.setOperationType("send_card_item");
        log.setSuccessFlag(0);
        log.setErrorCode(20002);
        log.setRawErrorCode("raw-20002");
        log.setErrorMessage("飞书授权失败");
        log.setBatchNo("SEND-BATCH-001");
        log.setCreatedAt(LocalDateTime.of(2026, 3, 24, 13, 31));
        Page<SessionReceiverSendLogEntity> page = new Page<>(1, 20);
        page.setTotal(1);
        page.setRecords(List.of(log));
        when(sessionReceiverSendLogMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        PageResponse<SessionSendCardLogItemVo> result = sessionReceiverService.listSendCardLogsByBatch(
                new SessionSendCardLogQueryDto(
                        null,
                        null,
                        false,
                        20002,
                        "raw-20002",
                        "SEND-BATCH-001",
                        LocalDateTime.of(2026, 3, 24, 13, 0),
                        LocalDateTime.of(2026, 3, 24, 14, 0),
                        1,
                        20
                )
        );

        assertEquals(1, result.getTotal());
        assertEquals(5002L, result.getRecords().get(0).receiverId());
        assertEquals("SEND-BATCH-001", result.getRecords().get(0).batchNo());
        verify(sessionReceiverSendLogMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    void shouldRejectSendCardBatchLogPageWithoutBatchNo() {
        assertThrows(BizException.class, () -> sessionReceiverService.listSendCardLogsByBatch(
                new SessionSendCardLogQueryDto(
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        1,
                        20
                )
        ));
    }

    @Test
    void shouldReturnSendCardBatchSummary() {
        SessionReceiverSendLogEntity firstLog = new SessionReceiverSendLogEntity();
        firstLog.setSessionId(2001L);
        firstLog.setReceiverId(5001L);
        firstLog.setSuccessFlag(1);
        firstLog.setBatchNo("SEND-BATCH-001");
        firstLog.setCreatedAt(LocalDateTime.of(2026, 3, 24, 13, 0));
        SessionReceiverSendLogEntity secondLog = new SessionReceiverSendLogEntity();
        secondLog.setSessionId(2001L);
        secondLog.setReceiverId(5002L);
        secondLog.setSuccessFlag(0);
        secondLog.setErrorCode(20002);
        secondLog.setErrorMessage("飞书授权失败");
        secondLog.setBatchNo("SEND-BATCH-001");
        secondLog.setCreatedAt(LocalDateTime.of(2026, 3, 24, 13, 5));
        when(sessionReceiverSendLogMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(firstLog, secondLog));

        SessionSendCardBatchSummaryVo result = sessionReceiverService.getSendCardBatchSummary("SEND-BATCH-001");

        assertEquals("SEND-BATCH-001", result.batchNo());
        assertEquals(2001L, result.sessionId());
        assertEquals(2, result.totalCount());
        assertEquals(1, result.successCount());
        assertEquals(1, result.failedCount());
        assertEquals(20002, result.latestErrorCode());
        assertEquals("飞书授权失败", result.latestErrorMessage());
        assertEquals(LocalDateTime.of(2026, 3, 24, 13, 0), result.startedAt());
        assertEquals(LocalDateTime.of(2026, 3, 24, 13, 5), result.finishedAt());
    }

    @Test
    void shouldReturnSendCardBatchSummaryPage() {
        when(sessionReceiverSendLogMapper.countBatchSummaries(
                2001L,
                "SEND-BATCH-001",
                LocalDateTime.of(2026, 3, 24, 12, 0),
                LocalDateTime.of(2026, 3, 24, 14, 0),
                true,
                20002,
                "raw-20002",
                "partial_failed"
        )).thenReturn(1L);
        when(sessionReceiverSendLogMapper.selectBatchSummaries(
                2001L,
                "SEND-BATCH-001",
                LocalDateTime.of(2026, 3, 24, 12, 0),
                LocalDateTime.of(2026, 3, 24, 14, 0),
                true,
                20002,
                "raw-20002",
                "partial_failed",
                0L,
                20L
        )).thenReturn(List.of(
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
        ));

        PageResponse<SessionSendCardBatchSummaryVo> result = sessionReceiverService.listSendCardBatchSummaries(
                new SessionSendCardBatchQueryDto(
                        2001L,
                        "SEND-BATCH-001",
                        true,
                        20002,
                        "raw-20002",
                        "partial_failed",
                        LocalDateTime.of(2026, 3, 24, 12, 0),
                        LocalDateTime.of(2026, 3, 24, 14, 0),
                        1,
                        20
                )
        );

        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals("SEND-BATCH-001", result.getRecords().get(0).batchNo());
        assertEquals(2001L, result.getRecords().get(0).sessionId());
        assertEquals(2, result.getRecords().get(0).totalCount());
        assertEquals(1, result.getRecords().get(0).successCount());
        assertEquals(1, result.getRecords().get(0).failedCount());
        assertEquals("partial_failed", result.getRecords().get(0).batchStatus());
        assertEquals(20002, result.getRecords().get(0).latestErrorCode());
        assertEquals("raw-20002", result.getRecords().get(0).latestRawErrorCode());
        assertEquals("飞书授权失败", result.getRecords().get(0).latestErrorMessage());
        verify(sessionReceiverSendLogMapper, never()).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    void shouldRejectImportForMissingSession() {
        when(examSessionMapper.selectById(2001L)).thenReturn(null);

        assertThrows(BizException.class, () -> sessionReceiverService.importReceivers(
                new SessionReceiverImportDto(2001L, List.of(10L))
        ));
    }

    @Test
    void shouldImportSessionReceiversFromExcelByEmployeeNoHeader() throws Exception {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("published"));
        when(feishuUserMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(buildUserWithEmployeeNo(10L, "E001")));
        when(examSessionReceiverMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        SessionReceiverImportResultVo result = sessionReceiverService.importReceiversFromExcel(
                2001L,
                buildExcelFile(
                        new String[]{"employeeNo"},
                        new String[][]{{"E001"}}
                )
        );

        assertEquals(2001L, result.sessionId());
        assertEquals(1, result.importedCount());
        assertEquals(1, result.totalCount());
        verify(examSessionReceiverMapper).insert(any(ExamSessionReceiverEntity.class));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("session", logCaptor.getValue().getTargetType());
        assertEquals("import_receivers", logCaptor.getValue().getOperationType());
        assertEquals(2001L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldImportSessionReceiversFromExcelByFirstColumnUserIdWhenHeaderMissing() throws Exception {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("published"));
        when(feishuUserMapper.selectBatchIds(List.of(10L, 11L))).thenReturn(List.of(buildUser(10L), buildUser(11L)));
        when(examSessionReceiverMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        SessionReceiverImportResultVo result = sessionReceiverService.importReceiversFromExcel(
                2001L,
                buildExcelFile(
                        null,
                        new String[][]{{"10"}, {"11"}}
                )
        );

        assertEquals(2, result.importedCount());
        assertEquals(2, result.totalCount());
        verify(examSessionReceiverMapper, times(2)).insert(any(ExamSessionReceiverEntity.class));
    }

    private ExamSessionEntity buildSession(String status) {
        ExamSessionEntity session = new ExamSessionEntity();
        session.setId(2001L);
        session.setPaperId(1001L);
        session.setSessionName("2026年第一场竞赛");
        session.setSessionCode("S-20260323-001");
        session.setStatus(status);
        return session;
    }

    private ExamPaperEntity buildPaper() {
        ExamPaperEntity paper = new ExamPaperEntity();
        paper.setId(1001L);
        paper.setPaperName("企业竞赛试卷A");
        paper.setPaperMode("exam");
        return paper;
    }

    private FeishuUserEntity buildUser(Long id) {
        FeishuUserEntity user = new FeishuUserEntity();
        user.setId(id);
        user.setOpenId("ou_" + id);
        user.setName("用户" + id);
        return user;
    }

    private FeishuUserEntity buildUserWithEmployeeNo(Long id, String employeeNo) {
        FeishuUserEntity user = buildUser(id);
        user.setEmployeeNo(employeeNo);
        return user;
    }

    private ExamSessionReceiverEntity buildReceiver(Long id, Long sessionId, Long userId) {
        ExamSessionReceiverEntity receiver = new ExamSessionReceiverEntity();
        receiver.setId(id);
        receiver.setSessionId(sessionId);
        receiver.setUserId(userId);
        receiver.setReceiveStatus("pending");
        receiver.setAnswerStatus("not_started");
        return receiver;
    }

    private MockMultipartFile buildExcelFile(String[] header, String[][] rows) throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("receivers");
            int rowIndex = 0;
            if (header != null) {
                var headerRow = sheet.createRow(rowIndex++);
                for (int i = 0; i < header.length; i++) {
                    headerRow.createCell(i).setCellValue(header[i]);
                }
            }
            for (String[] rowData : rows) {
                var row = sheet.createRow(rowIndex++);
                for (int i = 0; i < rowData.length; i++) {
                    row.createCell(i).setCellValue(rowData[i]);
                }
            }
            workbook.write(outputStream);
            return new MockMultipartFile(
                    "file",
                    "receivers.xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    outputStream.toByteArray()
            );
        }
    }
}
