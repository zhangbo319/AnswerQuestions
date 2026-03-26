package com.zhangbo.exam.domain.session.service;

import com.zhangbo.exam.admin.dto.SessionPublishCheckDto;
import com.zhangbo.exam.admin.vo.SessionPublishCheckVo;
import com.zhangbo.exam.domain.paper.entity.ExamPaperEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperQuestionEntity;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionMapper;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.session.entity.ExamSessionEntity;
import com.zhangbo.exam.domain.session.entity.ExamSessionReceiverEntity;
import com.zhangbo.exam.domain.session.mapper.ExamSessionMapper;
import com.zhangbo.exam.domain.session.mapper.ExamSessionReceiverMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionPublishCheckServiceTests {

    @Mock
    private ExamSessionMapper examSessionMapper;

    @Mock
    private ExamPaperMapper examPaperMapper;

    @Mock
    private ExamPaperQuestionMapper examPaperQuestionMapper;

    @Mock
    private ExamSessionReceiverMapper examSessionReceiverMapper;

    @Mock
    private ReportExportJobLogMapper reportExportJobLogMapper;

    @InjectMocks
    private SessionServiceImpl sessionService;

    @Test
    void shouldReturnErrorsWhenReceiversAndQuestionsMissing() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("draft"));
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of());
        when(examSessionReceiverMapper.selectList(any())).thenReturn(List.of());

        SessionPublishCheckVo result = sessionService.publishCheck(new SessionPublishCheckDto(2001L));

        assertFalse(result.pass());
        assertTrue(result.errors().contains("接收人不能为空"));
        assertTrue(result.errors().contains("试卷题目不能为空"));
    }

    @Test
    void shouldPassPublishCheckWhenSessionReady() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("draft"));
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(buildQuestion()));
        when(examSessionReceiverMapper.selectList(any())).thenReturn(List.of(buildReceiver()));

        SessionPublishCheckVo result = sessionService.publishCheck(new SessionPublishCheckDto(2001L));

        assertTrue(result.pass());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void shouldPassPublishCheckWhenH5EntryEnabledAndReceiversMissing() {
        ExamSessionEntity session = buildSession("draft");
        session.setEnableH5Entry(1);
        when(examSessionMapper.selectById(2001L)).thenReturn(session);
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(buildQuestion()));
        when(examSessionReceiverMapper.selectList(any())).thenReturn(List.of());

        SessionPublishCheckVo result = sessionService.publishCheck(new SessionPublishCheckDto(2001L));

        assertTrue(result.pass());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void shouldReturnErrorsWhenExamScoreConfigInvalid() {
        ExamPaperEntity paper = buildPaper();
        paper.setTotalScore(100);
        paper.setPassScore(120);
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("draft"));
        when(examPaperMapper.selectById(1001L)).thenReturn(paper);
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(buildQuestionWithScore(40), buildQuestionWithScore(50)));
        when(examSessionReceiverMapper.selectList(any())).thenReturn(List.of(buildReceiver()));

        SessionPublishCheckVo result = sessionService.publishCheck(new SessionPublishCheckDto(2001L));

        assertFalse(result.pass());
        assertTrue(result.errors().contains("及格分必须在0到总分之间"));
        assertTrue(result.errors().contains("试卷总分与题目分值合计不一致"));
    }

    @Test
    void shouldReturnErrorWhenExamQuestionScoreMissing() {
        ExamPaperEntity paper = buildPaper();
        paper.setTotalScore(100);
        paper.setPassScore(60);
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession("draft"));
        when(examPaperMapper.selectById(1001L)).thenReturn(paper);
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(buildQuestionWithScore(null)));
        when(examSessionReceiverMapper.selectList(any())).thenReturn(List.of(buildReceiver()));

        SessionPublishCheckVo result = sessionService.publishCheck(new SessionPublishCheckDto(2001L));

        assertFalse(result.pass());
        assertTrue(result.errors().contains("考试试卷题目分值必须大于0"));
    }

    private ExamSessionEntity buildSession(String status) {
        ExamSessionEntity session = new ExamSessionEntity();
        session.setId(2001L);
        session.setPaperId(1001L);
        session.setStatus(status);
        return session;
    }

    private ExamPaperEntity buildPaper() {
        ExamPaperEntity paper = new ExamPaperEntity();
        paper.setId(1001L);
        paper.setPaperName("企业竞赛试卷A");
        paper.setPaperMode("exam");
        paper.setTotalScore(5);
        paper.setPassScore(3);
        return paper;
    }

    private ExamPaperQuestionEntity buildQuestion() {
        ExamPaperQuestionEntity question = new ExamPaperQuestionEntity();
        question.setId(1L);
        question.setPaperId(1001L);
        question.setStemSnapshot("题目一");
        question.setScoreSnapshot(5);
        return question;
    }

    private ExamPaperQuestionEntity buildQuestionWithScore(Integer score) {
        ExamPaperQuestionEntity question = new ExamPaperQuestionEntity();
        question.setId(1L);
        question.setPaperId(1001L);
        question.setStemSnapshot("题目一");
        question.setScoreSnapshot(score);
        return question;
    }

    private ExamSessionReceiverEntity buildReceiver() {
        ExamSessionReceiverEntity receiver = new ExamSessionReceiverEntity();
        receiver.setId(5001L);
        receiver.setSessionId(2001L);
        receiver.setUserId(10L);
        return receiver;
    }
}
