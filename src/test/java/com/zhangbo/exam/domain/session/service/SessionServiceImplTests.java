package com.zhangbo.exam.domain.session.service;

import com.zhangbo.exam.admin.dto.SessionCloseDto;
import com.zhangbo.exam.admin.dto.SessionAccessLogQueryDto;
import com.zhangbo.exam.admin.dto.SessionPublishDto;
import com.zhangbo.exam.admin.dto.SessionSaveDto;
import com.zhangbo.exam.admin.vo.SessionActionResultVo;
import com.zhangbo.exam.admin.vo.SessionAccessLogListItemVo;
import com.zhangbo.exam.domain.answer.entity.AnswerAccessLogEntity;
import com.zhangbo.exam.domain.answer.mapper.AnswerAccessLogMapper;
import com.zhangbo.exam.common.exception.BizException;
import com.zhangbo.exam.domain.paper.entity.ExamPaperEntity;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.session.entity.ExamSessionEntity;
import com.zhangbo.exam.domain.session.mapper.ExamSessionMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class SessionServiceImplTests {

    @Mock
    private ExamSessionMapper examSessionMapper;

    @Mock
    private ExamPaperMapper examPaperMapper;

    @Mock
    private AnswerAccessLogMapper answerAccessLogMapper;

    @Mock
    private FeishuUserMapper feishuUserMapper;

    @Mock
    private ReportExportJobLogMapper reportExportJobLogMapper;

    @InjectMocks
    private SessionServiceImpl sessionService;

    @Test
    void shouldInsertDraftSessionWhenSavingNewSession() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(examSessionMapper.insert(any(ExamSessionEntity.class))).thenAnswer(invocation -> {
            ExamSessionEntity entity = invocation.getArgument(0);
            entity.setId(2001L);
            return 1;
        });

        Long sessionId = sessionService.save(new SessionSaveDto(
                null, 1001L, "2026年第一场竞赛", "image", "https://example.com/bg.png", 1, 1
        ));

        assertEquals(2001L, sessionId);
        ArgumentCaptor<ExamSessionEntity> captor = ArgumentCaptor.forClass(ExamSessionEntity.class);
        verify(examSessionMapper).insert(captor.capture());
        assertEquals("draft", captor.getValue().getStatus());
        assertEquals(0, captor.getValue().getManualClosedFlag());
        assertEquals(1, captor.getValue().getEnableH5Entry());
        assertEquals(1, captor.getValue().getEnableSseTrialMode());
        assertNotNull(captor.getValue().getSessionCode());
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("session", logCaptor.getValue().getTargetType());
        assertEquals("save", logCaptor.getValue().getOperationType());
        assertEquals(2001L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldUpdateDraftSessionWhenSavingExistingSession() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        ExamSessionEntity session = buildSession("draft");
        when(examSessionMapper.selectById(2001L)).thenReturn(session);

        Long sessionId = sessionService.save(new SessionSaveDto(
                2001L, 1001L, "更新后的场次", "color", "#ffffff", 1, 0
        ));

        assertEquals(2001L, sessionId);
        ArgumentCaptor<ExamSessionEntity> captor = ArgumentCaptor.forClass(ExamSessionEntity.class);
        verify(examSessionMapper).updateById(captor.capture());
        assertEquals("更新后的场次", captor.getValue().getSessionName());
        assertEquals("color", captor.getValue().getBgType());
        assertEquals(1, captor.getValue().getEnableH5Entry());
        assertEquals(0, captor.getValue().getEnableSseTrialMode());
    }

    @Test
    void shouldRejectSavingNonDraftSession() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("published"));

        assertThrows(BizException.class, () -> sessionService.save(new SessionSaveDto(
                2001L, 1001L, "更新后的场次", "color", "#ffffff", 0, 0
        )));
    }

    @Test
    void shouldPublishDraftSession() {
        ExamSessionEntity session = buildSession("draft");
        when(examSessionMapper.selectById(2001L)).thenReturn(session);
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());

        SessionActionResultVo result = sessionService.publish(new SessionPublishDto(2001L));

        assertEquals(2001L, result.sessionId());
        assertEquals("published", result.status());
        assertEquals(0, result.manualClosedFlag());
        verify(examSessionMapper).updateById(any(ExamSessionEntity.class));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("session", logCaptor.getValue().getTargetType());
        assertEquals("publish", logCaptor.getValue().getOperationType());
        assertEquals(2001L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldClosePublishedSession() {
        ExamSessionEntity session = buildSession("published");
        when(examSessionMapper.selectById(2001L)).thenReturn(session);

        SessionActionResultVo result = sessionService.close(new SessionCloseDto(2001L, "考试结束"));

        assertEquals(2001L, result.sessionId());
        assertEquals("closed", result.status());
        assertEquals(1, result.manualClosedFlag());
        verify(examSessionMapper).updateById(any(ExamSessionEntity.class));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("session", logCaptor.getValue().getTargetType());
        assertEquals("close", logCaptor.getValue().getOperationType());
        assertEquals(2001L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldRejectClosingDraftSession() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("draft"));

        assertThrows(BizException.class, () -> sessionService.close(new SessionCloseDto(2001L, "考试结束")));
    }

    @Test
    void shouldListSessionAccessLogs() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("published"));
        when(answerAccessLogMapper.selectList(any())).thenReturn(List.of(
                buildAccessLog(1L, 2001L, 3001L, "enter", LocalDateTime.of(2026, 3, 24, 12, 0)),
                buildAccessLog(2L, 2001L, 3001L, "resume", LocalDateTime.of(2026, 3, 23, 12, 0)),
                buildAccessLog(3L, 2001L, 3002L, "enter", LocalDateTime.of(2026, 3, 24, 12, 30))
        ));
        when(feishuUserMapper.selectBatchIds(List.of(3001L))).thenReturn(List.of(buildUser(3001L, "张三")));

        var result = sessionService.listAccessLogs(new SessionAccessLogQueryDto(
                2001L,
                3001L,
                "enter",
                LocalDateTime.of(2026, 3, 24, 0, 0),
                LocalDateTime.of(2026, 3, 24, 23, 59, 59),
                1,
                10
        ));

        assertEquals(1, result.getTotal());
        SessionAccessLogListItemVo item = result.getRecords().get(0);
        assertEquals(2001L, item.sessionId());
        assertEquals(3001L, item.userId());
        assertEquals("张三", item.userName());
        assertEquals("enter", item.eventType());
    }

    private ExamPaperEntity buildPaper() {
        ExamPaperEntity paper = new ExamPaperEntity();
        paper.setId(1001L);
        paper.setPaperName("企业竞赛试卷A");
        paper.setPaperMode("exam");
        return paper;
    }

    private ExamSessionEntity buildSession(String status) {
        ExamSessionEntity session = new ExamSessionEntity();
        session.setId(2001L);
        session.setPaperId(1001L);
        session.setSessionName("2026年第一场竞赛");
        session.setSessionCode("S-20260323-001");
        session.setBgType("image");
        session.setBgValue("https://example.com/bg.png");
        session.setStatus(status);
        session.setManualClosedFlag(0);
        return session;
    }

    private AnswerAccessLogEntity buildAccessLog(Long id,
                                                 Long sessionId,
                                                 Long userId,
                                                 String eventType,
                                                 LocalDateTime createdAt) {
        AnswerAccessLogEntity entity = new AnswerAccessLogEntity();
        entity.setId(id);
        entity.setSheetId(9001L);
        entity.setSessionId(sessionId);
        entity.setUserId(userId);
        entity.setEventType(eventType);
        entity.setIp("127.0.0.1");
        entity.setDeviceInfo("iPhone");
        entity.setUserAgent("Mozilla/5.0");
        entity.setRejectReason(null);
        entity.setCreatedAt(createdAt);
        return entity;
    }

    private FeishuUserEntity buildUser(Long id, String name) {
        FeishuUserEntity user = new FeishuUserEntity();
        user.setId(id);
        user.setName(name);
        return user;
    }
}
