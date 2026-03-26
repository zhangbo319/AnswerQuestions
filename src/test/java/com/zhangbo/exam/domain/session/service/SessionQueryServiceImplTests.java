package com.zhangbo.exam.domain.session.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhangbo.exam.admin.dto.SessionQueryDto;
import com.zhangbo.exam.admin.dto.SessionReceiverQueryDto;
import com.zhangbo.exam.admin.vo.SessionDetailVo;
import com.zhangbo.exam.admin.vo.SessionListItemVo;
import com.zhangbo.exam.admin.vo.SessionReceiverListItemVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.paper.entity.ExamPaperEntity;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.session.entity.ExamSessionEntity;
import com.zhangbo.exam.domain.session.entity.ExamSessionReceiverEntity;
import com.zhangbo.exam.domain.session.mapper.ExamSessionMapper;
import com.zhangbo.exam.domain.session.mapper.ExamSessionReceiverMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionQueryServiceImplTests {

    @Mock
    private ExamSessionMapper examSessionMapper;

    @Mock
    private ExamPaperMapper examPaperMapper;

    @Mock
    private ExamSessionReceiverMapper examSessionReceiverMapper;

    @Mock
    private FeishuUserMapper feishuUserMapper;

    @Mock
    private ReportExportJobLogMapper reportExportJobLogMapper;

    @InjectMocks
    private SessionServiceImpl sessionService;

    @InjectMocks
    private SessionReceiverServiceImpl sessionReceiverService;

    @Test
    void shouldMapSessionList() {
        ExamSessionEntity session = buildSession();
        Page<ExamSessionEntity> page = new Page<>(1, 20);
        page.setTotal(1);
        page.setRecords(List.of(session));

        when(examSessionMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);
        when(examPaperMapper.selectBatchIds(List.of(1001L))).thenReturn(List.of(buildPaper()));

        PageResponse<SessionListItemVo> result = sessionService.list(new SessionQueryDto("竞赛", "published", 1, 20));

        assertEquals(1, result.getTotal());
        assertEquals("2026年第一场竞赛", result.getRecords().get(0).sessionName());
        assertEquals("企业竞赛试卷A", result.getRecords().get(0).paperName());
    }

    @Test
    void shouldMapSessionDetail() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());

        SessionDetailVo result = sessionService.detail(2001L);

        assertEquals(2001L, result.id());
        assertEquals("S-20260323-001", result.sessionCode());
        assertEquals("published", result.status());
    }

    @Test
    void shouldMapReceiverList() {
        Page<ExamSessionReceiverEntity> page = new Page<>(1, 20);
        page.setTotal(1);
        page.setRecords(List.of(buildReceiver()));

        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        when(feishuUserMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(buildUser()));
        when(examSessionReceiverMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);
        when(feishuUserMapper.selectBatchIds(List.of(10L))).thenReturn(List.of(buildUser()));

        PageResponse<SessionReceiverListItemVo> result = sessionReceiverService.list(
                new SessionReceiverQueryDto(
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
                )
        );

        assertEquals(1, result.getTotal());
        assertEquals("张三", result.getRecords().get(0).userName());
        assertEquals("sent", result.getRecords().get(0).receiveStatus());
        assertEquals("msg_001", result.getRecords().get(0).cardMessageId());
        assertEquals("发送成功", result.getRecords().get(0).sendErrorMessage());
        assertEquals(0, result.getRecords().get(0).sendErrorCode());
    }

    @Test
    void shouldFilterReceiverListByMissingCardMessageIdAndReceiveTimeRange() {
        Page<ExamSessionReceiverEntity> page = new Page<>(1, 20);
        page.setTotal(1);
        page.setRecords(List.of(buildFailedReceiver()));

        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        when(examSessionReceiverMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);
        when(feishuUserMapper.selectBatchIds(List.of(11L))).thenReturn(List.of(buildFailedUser()));

        PageResponse<SessionReceiverListItemVo> result = sessionReceiverService.list(
                new SessionReceiverQueryDto(
                        2001L,
                        null,
                        "failed",
                        11L,
                        "not_started",
                        "授权",
                        20002,
                        false,
                        LocalDateTime.of(2026, 3, 24, 13, 30),
                        LocalDateTime.of(2026, 3, 24, 13, 45),
                        1,
                        20
                )
        );

        assertEquals(1, result.getTotal());
        assertEquals("李四", result.getRecords().get(0).userName());
        assertEquals("failed", result.getRecords().get(0).receiveStatus());
        assertEquals("飞书授权失败", result.getRecords().get(0).sendErrorMessage());
        assertEquals(20002, result.getRecords().get(0).sendErrorCode());
    }

    @Test
    void shouldFilterReceiverListByAnswerStatus() {
        Page<ExamSessionReceiverEntity> page = new Page<>(1, 20);
        page.setTotal(1);
        page.setRecords(List.of(buildAnsweredReceiver()));

        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        when(examSessionReceiverMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);
        when(feishuUserMapper.selectBatchIds(List.of(12L))).thenReturn(List.of(buildAnsweredUser()));

        PageResponse<SessionReceiverListItemVo> result = sessionReceiverService.list(
                new SessionReceiverQueryDto(
                        2001L,
                        null,
                        null,
                        null,
                        "submitted",
                        null,
                        null,
                        null,
                        null,
                        null,
                        1,
                        20
                )
        );

        assertEquals(1, result.getTotal());
        assertEquals("王五", result.getRecords().get(0).userName());
        assertEquals("submitted", result.getRecords().get(0).answerStatus());
    }

    @Test
    void shouldFilterReceiverListBySendErrorKeyword() {
        Page<ExamSessionReceiverEntity> page = new Page<>(1, 20);
        page.setTotal(1);
        page.setRecords(List.of(buildFailedReceiver()));

        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        when(examSessionReceiverMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);
        when(feishuUserMapper.selectBatchIds(List.of(11L))).thenReturn(List.of(buildFailedUser()));

        PageResponse<SessionReceiverListItemVo> result = sessionReceiverService.list(
                new SessionReceiverQueryDto(
                        2001L,
                        null,
                        null,
                        null,
                        null,
                        "授权",
                        20002,
                        null,
                        null,
                        null,
                        1,
                        20
                )
        );

        assertEquals(1, result.getTotal());
        assertEquals("李四", result.getRecords().get(0).userName());
        assertEquals("飞书授权失败", result.getRecords().get(0).sendErrorMessage());
        assertEquals(20002, result.getRecords().get(0).sendErrorCode());
    }

    @Test
    void shouldPaginateReceiverListAfterFiltering() {
        Page<ExamSessionReceiverEntity> page = new Page<>(2, 1);
        page.setTotal(3);
        page.setRecords(List.of(buildSecondReceiver()));

        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        when(examSessionReceiverMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);
        when(feishuUserMapper.selectBatchIds(List.of(12L))).thenReturn(List.of(buildAnsweredUser()));

        PageResponse<SessionReceiverListItemVo> result = sessionReceiverService.list(
                new SessionReceiverQueryDto(
                        2001L,
                        null,
                        "sent",
                        null,
                        null,
                        null,
                        0,
                        true,
                        null,
                        null,
                        2,
                        1
                )
        );

        assertEquals(3, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals("王五", result.getRecords().get(0).userName());
    }

    @Test
    void shouldReturnEmptyPageWhenKeywordMatchesNoUsers() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        when(feishuUserMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        PageResponse<SessionReceiverListItemVo> result = sessionReceiverService.list(
                new SessionReceiverQueryDto(
                        2001L,
                        "不存在的用户",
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
        );

        assertEquals(0, result.getTotal());
        assertEquals(0, result.getRecords().size());
        verify(examSessionReceiverMapper, never()).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    private ExamSessionEntity buildSession() {
        ExamSessionEntity session = new ExamSessionEntity();
        session.setId(2001L);
        session.setPaperId(1001L);
        session.setSessionName("2026年第一场竞赛");
        session.setSessionCode("S-20260323-001");
        session.setStatus("published");
        session.setBgType("image");
        session.setBgValue("https://example.com/bg.png");
        session.setManualClosedFlag(0);
        return session;
    }

    private ExamPaperEntity buildPaper() {
        ExamPaperEntity paper = new ExamPaperEntity();
        paper.setId(1001L);
        paper.setPaperName("企业竞赛试卷A");
        return paper;
    }

    private ExamSessionReceiverEntity buildReceiver() {
        ExamSessionReceiverEntity receiver = new ExamSessionReceiverEntity();
        receiver.setId(5001L);
        receiver.setSessionId(2001L);
        receiver.setUserId(10L);
        receiver.setReceiveStatus("sent");
        receiver.setAnswerStatus("not_started");
        receiver.setCardMessageId("msg_001");
        receiver.setReceiveTime(LocalDateTime.of(2026, 3, 24, 13, 0));
        receiver.setSendErrorMessage("发送成功");
        receiver.setSendErrorCode(0);
        return receiver;
    }

    private ExamSessionReceiverEntity buildFailedReceiver() {
        ExamSessionReceiverEntity receiver = new ExamSessionReceiverEntity();
        receiver.setId(5002L);
        receiver.setSessionId(2001L);
        receiver.setUserId(11L);
        receiver.setReceiveStatus("failed");
        receiver.setAnswerStatus("not_started");
        receiver.setReceiveTime(LocalDateTime.of(2026, 3, 24, 13, 40));
        receiver.setSendErrorMessage("飞书授权失败");
        receiver.setSendErrorCode(20002);
        return receiver;
    }

    private FeishuUserEntity buildUser() {
        FeishuUserEntity user = new FeishuUserEntity();
        user.setId(10L);
        user.setName("张三");
        user.setEmployeeNo("10001");
        user.setPrimaryDepartmentName("技术部");
        return user;
    }

    private FeishuUserEntity buildFailedUser() {
        FeishuUserEntity user = new FeishuUserEntity();
        user.setId(11L);
        user.setName("李四");
        user.setEmployeeNo("10002");
        user.setPrimaryDepartmentName("运营部");
        return user;
    }

    private ExamSessionReceiverEntity buildAnsweredReceiver() {
        ExamSessionReceiverEntity receiver = new ExamSessionReceiverEntity();
        receiver.setId(5003L);
        receiver.setSessionId(2001L);
        receiver.setUserId(12L);
        receiver.setReceiveStatus("sent");
        receiver.setAnswerStatus("submitted");
        receiver.setCardMessageId("msg_003");
        receiver.setReceiveTime(LocalDateTime.of(2026, 3, 24, 15, 0));
        receiver.setSendErrorMessage("发送成功");
        receiver.setSendErrorCode(0);
        return receiver;
    }

    private ExamSessionReceiverEntity buildSecondReceiver() {
        return buildAnsweredReceiver();
    }

    private ExamSessionReceiverEntity buildThirdReceiver() {
        ExamSessionReceiverEntity receiver = new ExamSessionReceiverEntity();
        receiver.setId(5004L);
        receiver.setSessionId(2001L);
        receiver.setUserId(13L);
        receiver.setReceiveStatus("sent");
        receiver.setAnswerStatus("not_started");
        receiver.setCardMessageId("msg_004");
        receiver.setReceiveTime(LocalDateTime.of(2026, 3, 24, 16, 0));
        receiver.setSendErrorMessage("发送成功");
        receiver.setSendErrorCode(0);
        return receiver;
    }

    private FeishuUserEntity buildAnsweredUser() {
        FeishuUserEntity user = new FeishuUserEntity();
        user.setId(12L);
        user.setName("王五");
        user.setEmployeeNo("10003");
        user.setPrimaryDepartmentName("市场部");
        return user;
    }

    private FeishuUserEntity buildThirdUser() {
        FeishuUserEntity user = new FeishuUserEntity();
        user.setId(13L);
        user.setName("赵六");
        user.setEmployeeNo("10004");
        user.setPrimaryDepartmentName("人事部");
        return user;
    }
}
