package com.zhangbo.exam.app.service;

import com.zhangbo.exam.app.dto.AnswerSaveDto;
import com.zhangbo.exam.app.dto.AnswerSubmitDto;
import com.zhangbo.exam.app.dto.H5ConfirmNextDto;
import com.zhangbo.exam.app.dto.H5StartAnswerDto;
import com.zhangbo.exam.app.dto.H5SubmitCurrentAnswerDto;
import com.zhangbo.exam.app.vo.AnswerResultVo;
import com.zhangbo.exam.app.vo.AnswerSubmitResultVo;
import com.zhangbo.exam.app.vo.CurrentSheetVo;
import com.zhangbo.exam.app.vo.H5ConfirmNextVo;
import com.zhangbo.exam.app.vo.H5AnswerResultVo;
import com.zhangbo.exam.app.vo.H5InteractiveQuestionVo;
import com.zhangbo.exam.app.vo.H5StartAnswerVo;
import com.zhangbo.exam.app.vo.H5SubmitCurrentAnswerVo;
import com.zhangbo.exam.app.vo.QuestionnaireResultVo;
import com.zhangbo.exam.app.vo.StartExamVo;
import com.zhangbo.exam.common.exception.BizException;
import com.zhangbo.exam.app.vo.QuestionOptionVo;
import com.zhangbo.exam.domain.answer.entity.AnswerAccessLogEntity;
import com.zhangbo.exam.domain.answer.entity.AnswerItemEntity;
import com.zhangbo.exam.domain.answer.entity.AnswerSheetEntity;
import com.zhangbo.exam.domain.answer.mapper.AnswerAccessLogMapper;
import com.zhangbo.exam.domain.answer.mapper.AnswerItemMapper;
import com.zhangbo.exam.domain.answer.mapper.AnswerSheetMapper;
import com.zhangbo.exam.domain.paper.entity.ExamPaperEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperQuestionEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperQuestionOptionEntity;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionOptionMapper;
import com.zhangbo.exam.domain.session.entity.ExamSessionEntity;
import com.zhangbo.exam.domain.session.entity.ExamSessionReceiverEntity;
import com.zhangbo.exam.domain.session.mapper.ExamSessionMapper;
import com.zhangbo.exam.domain.session.mapper.ExamSessionReceiverMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnswerServiceImplTests {

    @Mock
    private FeishuUserMapper feishuUserMapper;

    @Mock
    private ExamSessionMapper examSessionMapper;

    @Mock
    private ExamSessionReceiverMapper examSessionReceiverMapper;

    @Mock
    private ExamPaperMapper examPaperMapper;

    @Mock
    private ExamPaperQuestionMapper examPaperQuestionMapper;

    @Mock
    private ExamPaperQuestionOptionMapper examPaperQuestionOptionMapper;

    @Mock
    private AnswerSheetMapper answerSheetMapper;

    @Mock
    private AnswerItemMapper answerItemMapper;

    @Mock
    private AnswerAccessLogMapper answerAccessLogMapper;

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void shouldCreateAnswerSheetWhenStartFirstTime() {
        AnswerServiceImpl service = buildService();
        mockCurrentUser("ou_001");

        when(feishuUserMapper.selectOne(any())).thenReturn(buildUser());
        when(examSessionMapper.selectOne(any())).thenReturn(buildSession());
        when(examSessionReceiverMapper.selectOne(any())).thenReturn(buildReceiver());
        when(examPaperMapper.selectById(2001L)).thenReturn(buildPaper());
        when(answerSheetMapper.selectOne(any())).thenReturn(null);
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(
                buildSingleQuestion(1L, 1),
                buildSingleQuestion(2L, 2)
        ));
        when(examPaperQuestionOptionMapper.selectList(any())).thenReturn(List.of(
                buildOption(1L, "A", "选项A", 1),
                buildOption(1L, "B", "选项B", 2),
                buildOption(2L, "C", "选项C", 1),
                buildOption(2L, "D", "选项D", 2)
        ));
        when(answerSheetMapper.insert(any(AnswerSheetEntity.class))).thenAnswer(invocation -> {
            AnswerSheetEntity entity = invocation.getArgument(0);
            entity.setId(9001L);
            return 1;
        });

        StartExamVo result = service.start("S001");

        assertEquals(9001L, result.sheetId());
        assertEquals(30, result.durationMinutes());
        assertEquals("exam", result.paperMode());
        assertEquals(2, result.questions().size());
        ArgumentCaptor<AnswerSheetEntity> sheetCaptor = ArgumentCaptor.forClass(AnswerSheetEntity.class);
        verify(answerSheetMapper).insert(sheetCaptor.capture());
        assertFalse(sheetCaptor.getValue().getQuestionOrderSnapshot().isBlank());
        assertFalse(sheetCaptor.getValue().getOptionOrderSnapshot().isBlank());
        verify(examSessionReceiverMapper).updateById(any(ExamSessionReceiverEntity.class));
        verify(answerAccessLogMapper).insert(any(AnswerAccessLogEntity.class));
    }

    @Test
    void shouldReturnCurrentSheetWhenAnswerSheetExists() {
        AnswerServiceImpl service = buildService();
        mockCurrentUser("ou_001");

        when(feishuUserMapper.selectOne(any())).thenReturn(buildUser());
        when(examSessionMapper.selectOne(any())).thenReturn(buildSession());
        when(examSessionReceiverMapper.selectOne(any())).thenReturn(buildReceiver());
        when(examPaperMapper.selectById(2001L)).thenReturn(buildPaper());
        AnswerSheetEntity sheet = buildAnswerSheet("answering");
        sheet.setQuestionOrderSnapshot("[2,1]");
        sheet.setOptionOrderSnapshot("{\"1\":[\"B\",\"A\"],\"2\":[\"D\",\"C\"]}");
        when(answerSheetMapper.selectOne(any())).thenReturn(sheet);
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(
                buildSingleQuestion(1L, 1),
                buildSingleQuestion(2L, 2)
        ));
        when(examPaperQuestionOptionMapper.selectList(any())).thenReturn(List.of(
                buildOption(1L, "A", "选项A", 1),
                buildOption(1L, "B", "选项B", 2),
                buildOption(2L, "C", "选项C", 1),
                buildOption(2L, "D", "选项D", 2)
        ));
        when(answerItemMapper.selectList(any())).thenReturn(List.of(
                buildAnswerItem(1L, "[\"A\"]"),
                buildAnswerItem(2L, "[\"D\"]")
        ));

        CurrentSheetVo result = service.current("S001");

        assertEquals(9001L, result.sheetId());
        assertEquals("answering", result.sheetStatus());
        assertEquals(2, result.questions().size());
        assertEquals(2L, result.questions().get(0).paperQuestionId());
        assertEquals("D", result.questions().get(0).options().get(0).key());
        assertEquals("D", result.questions().get(0).userAnswer().get(0));
        assertEquals(1L, result.questions().get(1).paperQuestionId());
        assertEquals("B", result.questions().get(1).options().get(0).key());
        assertEquals("A", result.questions().get(1).userAnswer().get(0));
        verify(answerAccessLogMapper).insert(any(AnswerAccessLogEntity.class));
    }

    @Test
    void shouldSaveAnswersByInsertOrUpdate() {
        AnswerServiceImpl service = buildService();
        AnswerSheetEntity sheet = buildAnswerSheet("answering");
        sheet.setQuestionOrderSnapshot("[2,1]");
        when(answerSheetMapper.selectById(9001L)).thenReturn(sheet);
        when(examPaperQuestionMapper.selectById(1L)).thenReturn(buildSingleQuestion(1L, 3));
        when(answerItemMapper.selectOne(any())).thenReturn(null);

        Integer savedCount = service.save(new AnswerSaveDto(
                9001L,
                List.of(new AnswerSaveDto.AnswerItem(1L, "single", List.of("A")))
        ));

        assertEquals(1, savedCount);
        ArgumentCaptor<AnswerItemEntity> itemCaptor = ArgumentCaptor.forClass(AnswerItemEntity.class);
        verify(answerItemMapper).insert(itemCaptor.capture());
        assertEquals(2, itemCaptor.getValue().getQuestionSortNo());
    }

    @Test
    void shouldAutoSubmitWhenCurrentFindsExpiredSheet() {
        AnswerServiceImpl service = buildService();
        mockCurrentUser("ou_001");

        when(feishuUserMapper.selectOne(any())).thenReturn(buildUser());
        when(examSessionMapper.selectOne(any())).thenReturn(buildSession());
        when(examSessionReceiverMapper.selectOne(any())).thenReturn(buildReceiver());
        when(examPaperMapper.selectById(2001L)).thenReturn(buildPaper());
        AnswerSheetEntity sheet = buildAnswerSheet("answering");
        sheet.setDeadlineTime(LocalDateTime.now().minusMinutes(1));
        when(answerSheetMapper.selectOne(any())).thenReturn(sheet);
        when(answerItemMapper.selectList(any())).thenReturn(List.of(buildAnswerItem(1L, "[\"A\"]")));
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(buildSingleQuestion(1L, 1)));
        when(examSessionReceiverMapper.selectById(501L)).thenReturn(buildReceiver());

        CurrentSheetVo result = service.current("S001");

        assertEquals("finished", result.sheetStatus());
        ArgumentCaptor<AnswerSheetEntity> sheetCaptor = ArgumentCaptor.forClass(AnswerSheetEntity.class);
        verify(answerSheetMapper).updateById(sheetCaptor.capture());
        assertEquals("timeout", sheetCaptor.getValue().getSubmitType());
        assertEquals("finished", sheetCaptor.getValue().getSheetStatus());
    }

    @Test
    void shouldRejectSaveAfterTimeoutAutoSubmit() {
        AnswerServiceImpl service = buildService();
        AnswerSheetEntity sheet = buildAnswerSheet("answering");
        sheet.setDeadlineTime(LocalDateTime.now().minusMinutes(1));
        when(answerSheetMapper.selectById(9001L)).thenReturn(sheet);
        when(examPaperMapper.selectById(2001L)).thenReturn(buildPaper());
        when(answerItemMapper.selectList(any())).thenReturn(List.of(buildAnswerItem(1L, "[\"A\"]")));
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(buildSingleQuestion(1L, 1)));
        when(examSessionReceiverMapper.selectById(501L)).thenReturn(buildReceiver());

        assertThrows(BizException.class, () -> service.save(new AnswerSaveDto(
                9001L,
                List.of(new AnswerSaveDto.AnswerItem(1L, "single", List.of("A")))
        )));

        ArgumentCaptor<AnswerSheetEntity> sheetCaptor = ArgumentCaptor.forClass(AnswerSheetEntity.class);
        verify(answerSheetMapper).updateById(sheetCaptor.capture());
        assertEquals("timeout", sheetCaptor.getValue().getSubmitType());
        assertEquals("finished", sheetCaptor.getValue().getSheetStatus());
    }

    @Test
    void shouldSubmitAndCalculateObjectiveScore() {
        AnswerServiceImpl service = buildService();
        AnswerSheetEntity sheet = buildAnswerSheet("answering");
        when(answerSheetMapper.selectById(9001L)).thenReturn(sheet);
        when(examPaperMapper.selectById(2001L)).thenReturn(buildPaper());
        when(answerItemMapper.selectList(any())).thenReturn(List.of(buildAnswerItem(1L, "[\"A\"]")));
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(buildSingleQuestion(1L, 1)));
        when(examSessionReceiverMapper.selectById(501L)).thenReturn(buildReceiver());

        AnswerSubmitResultVo result = service.submit(new AnswerSubmitDto(9001L, "normal"));

        assertEquals(9001L, result.sheetId());
        assertEquals("finished", result.sheetStatus());
        assertEquals(5, result.objectiveScore());
        assertEquals(5, result.finalScore());
        assertTrue(result.reviewPending() == false);

        ArgumentCaptor<AnswerSheetEntity> captor = ArgumentCaptor.forClass(AnswerSheetEntity.class);
        verify(answerSheetMapper).updateById(captor.capture());
        assertEquals("finished", captor.getValue().getSheetStatus());
        verify(answerItemMapper).updateById(any(AnswerItemEntity.class));
        verify(answerAccessLogMapper).insert(any(AnswerAccessLogEntity.class));
    }

    @Test
    void shouldReturnAnswerResultForCurrentUser() {
        AnswerServiceImpl service = buildService();
        mockCurrentUser("ou_001");

        when(feishuUserMapper.selectOne(any())).thenReturn(buildUser());
        when(examSessionMapper.selectOne(any())).thenReturn(buildSession());
        when(examSessionReceiverMapper.selectOne(any())).thenReturn(buildReceiver());
        when(examPaperMapper.selectById(2001L)).thenReturn(buildPaper());
        AnswerSheetEntity sheet = buildAnswerSheet("reviewing");
        sheet.setObjectiveScore(68);
        sheet.setSubjectiveScore(0);
        sheet.setFinalScore(68);
        sheet.setPassFlag(1);
        sheet.setSubmitTime(LocalDateTime.of(2026, 3, 23, 16, 30));
        when(answerSheetMapper.selectOne(any())).thenReturn(sheet);

        AnswerResultVo result = service.result("S001");

        assertEquals(9001L, result.sheetId());
        assertEquals("reviewing", result.sheetStatus());
        assertEquals(68, result.finalScore());
        assertTrue(result.reviewPending());
        assertEquals("2026-03-23T16:30", result.submitTime());
    }

    @Test
    void shouldReturnQuestionnaireResultForQuestionnairePaper() {
        AnswerServiceImpl service = buildService();
        mockCurrentUser("ou_001");

        when(feishuUserMapper.selectOne(any())).thenReturn(buildUser());
        when(examSessionMapper.selectOne(any())).thenReturn(buildSession());
        when(examSessionReceiverMapper.selectOne(any())).thenReturn(buildReceiver());
        when(examPaperMapper.selectById(2001L)).thenReturn(buildQuestionnairePaper());
        AnswerSheetEntity sheet = buildAnswerSheet("finished");
        sheet.setSubmitTime(LocalDateTime.of(2026, 3, 23, 17, 0));
        when(answerSheetMapper.selectOne(any())).thenReturn(sheet);

        QuestionnaireResultVo result = service.questionnaireResult("S001");

        assertEquals(9001L, result.sheetId());
        assertEquals("finished", result.sheetStatus());
        assertTrue(result.submitted());
        assertEquals("2026-03-23T17:00", result.submitTime());
    }

    @Test
    void shouldAllowStartWhenOpenIdStoredInSession() {
        AnswerServiceImpl service = buildService();
        mockCurrentSessionUser("ou_001");

        when(feishuUserMapper.selectOne(any())).thenReturn(buildUser());
        when(examSessionMapper.selectOne(any())).thenReturn(buildSession());
        when(examSessionReceiverMapper.selectOne(any())).thenReturn(buildReceiver());
        when(examPaperMapper.selectById(2001L)).thenReturn(buildPaper());
        when(answerSheetMapper.selectOne(any())).thenReturn(null);
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(buildSingleQuestion(1L, 1)));
        when(examPaperQuestionOptionMapper.selectList(any())).thenReturn(List.of(buildOption(1L, "A", "选项A", 1)));
        when(answerSheetMapper.insert(any(AnswerSheetEntity.class))).thenAnswer(invocation -> {
            AnswerSheetEntity entity = invocation.getArgument(0);
            entity.setId(9002L);
            return 1;
        });

        StartExamVo result = service.start("S001");

        assertEquals(9002L, result.sheetId());
        assertEquals(1, result.questions().size());
    }

    @Test
    void shouldStartH5AnswerWhenSessionAllowsH5Entry() {
        AnswerServiceImpl service = buildService();

        ExamSessionEntity session = buildSession();
        session.setEnableH5Entry(1);
        session.setEnableSseTrialMode(1);

        when(examSessionMapper.selectOne(any())).thenReturn(session);
        when(answerSheetMapper.selectOne(any())).thenReturn(null);
        when(examPaperMapper.selectById(2001L)).thenReturn(buildPaper());
        when(answerSheetMapper.insert(any(AnswerSheetEntity.class))).thenAnswer(invocation -> {
            AnswerSheetEntity entity = invocation.getArgument(0);
            entity.setId(9901L);
            return 1;
        });

        H5StartAnswerVo result = service.h5Start("S001", new H5StartAnswerDto("李四", "13800138000"));

        assertEquals(9901L, result.sheetId());
        assertEquals("李四", result.name());
        assertEquals("13800138000", result.mobile());
        assertTrue(result.interactiveMode());

        ArgumentCaptor<AnswerSheetEntity> captor = ArgumentCaptor.forClass(AnswerSheetEntity.class);
        verify(answerSheetMapper).insert(captor.capture());
        assertEquals("h5", captor.getValue().getEntryType());
        assertEquals("李四", captor.getValue().getH5Name());
        assertEquals("13800138000", captor.getValue().getH5Mobile());
        assertEquals(1, captor.getValue().getInteractiveMode());
        assertEquals(0, captor.getValue().getCurrentQuestionIndex());
    }

    @Test
    void shouldRejectH5AnswerWhenSameMobileAlreadyStartedToday() {
        AnswerServiceImpl service = buildService();

        ExamSessionEntity session = buildSession();
        session.setEnableH5Entry(1);

        AnswerSheetEntity existing = new AnswerSheetEntity();
        existing.setId(9902L);

        when(examSessionMapper.selectOne(any())).thenReturn(session);
        when(answerSheetMapper.selectOne(any())).thenReturn(existing);

        assertThrows(BizException.class, () -> service.h5Start("S001", new H5StartAnswerDto("李四", "13800138000")));
    }

    @Test
    void shouldLoadCurrentH5InteractiveQuestionBySnapshotOrder() {
        AnswerServiceImpl service = buildService();

        ExamSessionEntity session = buildSession();
        session.setEnableH5Entry(1);
        session.setEnableSseTrialMode(1);
        AnswerSheetEntity sheet = buildH5AnswerSheet();
        sheet.setQuestionOrderSnapshot("[2,1]");
        sheet.setOptionOrderSnapshot("{\"1\":[\"B\",\"A\"],\"2\":[\"D\",\"C\"]}");

        when(examSessionMapper.selectOne(any())).thenReturn(session);
        when(answerSheetMapper.selectById(9901L)).thenReturn(sheet);
        when(examPaperMapper.selectById(2001L)).thenReturn(buildPaper());
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(
                buildSingleQuestion(1L, 1),
                buildSingleQuestion(2L, 2)
        ));
        when(examPaperQuestionOptionMapper.selectList(any())).thenReturn(List.of(
                buildOption(1L, "A", "选项A", 1),
                buildOption(1L, "B", "选项B", 2),
                buildOption(2L, "C", "选项C", 1),
                buildOption(2L, "D", "选项D", 2)
        ));

        H5InteractiveQuestionVo result = service.h5CurrentQuestion("S001", 9901L);

        assertEquals(9901L, result.sheetId());
        assertEquals(2L, result.paperQuestionId());
        assertEquals(1, result.questionNo());
        assertEquals(2, result.totalQuestionCount());
        assertEquals("题目2", result.stem());
        assertEquals("D", result.options().get(0).key());
    }

    @Test
    void shouldSubmitCurrentH5QuestionAndReturnImmediateFeedback() {
        AnswerServiceImpl service = buildService();

        ExamSessionEntity session = buildSession();
        session.setEnableH5Entry(1);
        session.setEnableSseTrialMode(1);
        AnswerSheetEntity sheet = buildH5AnswerSheet();
        sheet.setQuestionOrderSnapshot("[2,1]");
        sheet.setOptionOrderSnapshot("{\"1\":[\"B\",\"A\"],\"2\":[\"D\",\"C\"]}");

        when(examSessionMapper.selectOne(any())).thenReturn(session);
        when(answerSheetMapper.selectById(9901L)).thenReturn(sheet);
        when(examPaperMapper.selectById(2001L)).thenReturn(buildPaper());
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(
                buildSingleQuestion(1L, 1),
                buildSingleQuestion(2L, 2)
        ));
        when(answerItemMapper.selectOne(any())).thenReturn(null);
        when(answerItemMapper.insert(any(AnswerItemEntity.class))).thenAnswer(invocation -> {
            AnswerItemEntity entity = invocation.getArgument(0);
            entity.setId(8801L);
            return 1;
        });

        H5SubmitCurrentAnswerVo result = service.h5SubmitCurrentAnswer(new H5SubmitCurrentAnswerDto(
                "S001",
                9901L,
                2L,
                "single",
                List.of("D")
        ));

        assertEquals(9901L, result.sheetId());
        assertEquals(2L, result.paperQuestionId());
        assertEquals(5, result.score());
        assertEquals("解析2", result.analysis());
        assertEquals(List.of("D"), result.correctAnswers());
        assertTrue(result.hasNextQuestion());
        assertFalse(result.manualReviewRequired());
        verify(answerItemMapper).insert(argThat((AnswerItemEntity item) ->
                Objects.equals(item.getPaperQuestionId(), 2L)
                        && Objects.equals(item.getFinalScore(), 5)
                        && Objects.equals(item.getCorrectFlag(), 1)
        ));
    }

    @Test
    void shouldConfirmNextH5QuestionAndAdvanceIndex() {
        AnswerServiceImpl service = buildService();

        ExamSessionEntity session = buildSession();
        session.setEnableH5Entry(1);
        session.setEnableSseTrialMode(1);
        AnswerSheetEntity sheet = buildH5AnswerSheet();
        sheet.setQuestionOrderSnapshot("[2,1]");
        when(examSessionMapper.selectOne(any())).thenReturn(session);
        when(answerSheetMapper.selectById(9901L)).thenReturn(sheet);
        when(examPaperMapper.selectById(2001L)).thenReturn(buildPaper());
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(
                buildSingleQuestion(1L, 1),
                buildSingleQuestion(2L, 2)
        ));
        when(answerItemMapper.selectOne(any())).thenReturn(buildAnswerItem(2L, "[\"D\"]"));

        H5ConfirmNextVo result = service.h5ConfirmNext(new H5ConfirmNextDto("S001", 9901L));

        assertEquals(9901L, result.sheetId());
        assertEquals(1, result.currentQuestionIndex());
        assertTrue(result.hasNextQuestion());
        assertFalse(result.finished());
        verify(answerSheetMapper).updateById(argThat((AnswerSheetEntity entity) ->
                Objects.equals(entity.getId(), 9901L)
                        && Objects.equals(entity.getCurrentQuestionIndex(), 1)
        ));
    }

    @Test
    void shouldReturnH5AnswerResult() {
        AnswerServiceImpl service = buildService();

        ExamSessionEntity session = buildSession();
        session.setEnableH5Entry(1);
        AnswerSheetEntity sheet = buildH5AnswerSheet();
        sheet.setSheetStatus("finished");
        sheet.setObjectiveScore(15);
        sheet.setSubjectiveScore(0);
        sheet.setFinalScore(15);
        sheet.setSubmitTime(LocalDateTime.of(2026, 3, 24, 17, 30));

        when(examSessionMapper.selectOne(any())).thenReturn(session);
        when(answerSheetMapper.selectById(9901L)).thenReturn(sheet);
        when(examPaperMapper.selectById(2001L)).thenReturn(buildPaper());

        H5AnswerResultVo result = service.h5Result("S001", 9901L);

        assertEquals(9901L, result.sheetId());
        assertEquals("李四", result.name());
        assertEquals("13800138000", result.mobile());
        assertEquals("finished", result.sheetStatus());
        assertEquals(15, result.finalScore());
        assertFalse(result.reviewPending());
        assertEquals("2026-03-24T17:30", result.submitTime());
    }

    private AnswerServiceImpl buildService() {
        return new AnswerServiceImpl(
                feishuUserMapper,
                examSessionMapper,
                examSessionReceiverMapper,
                examPaperMapper,
                examPaperQuestionMapper,
                examPaperQuestionOptionMapper,
                answerSheetMapper,
                answerItemMapper,
                answerAccessLogMapper
        );
    }

    private void mockCurrentUser(String openId) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Feishu-Open-Id", openId);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    private void mockCurrentSessionUser(String openId) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("CURRENT_FEISHU_OPEN_ID", openId);
        request.setSession(session);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    private FeishuUserEntity buildUser() {
        FeishuUserEntity user = new FeishuUserEntity();
        user.setId(10L);
        user.setOpenId("ou_001");
        user.setName("张三");
        return user;
    }

    private ExamSessionEntity buildSession() {
        ExamSessionEntity session = new ExamSessionEntity();
        session.setId(1001L);
        session.setPaperId(2001L);
        session.setSessionCode("S001");
        session.setStatus("published");
        return session;
    }

    private ExamSessionReceiverEntity buildReceiver() {
        ExamSessionReceiverEntity receiver = new ExamSessionReceiverEntity();
        receiver.setId(501L);
        receiver.setSessionId(1001L);
        receiver.setUserId(10L);
        receiver.setReceiveStatus("sent");
        receiver.setAnswerStatus("not_started");
        return receiver;
    }

    private ExamPaperEntity buildPaper() {
        ExamPaperEntity paper = new ExamPaperEntity();
        paper.setId(2001L);
        paper.setPaperName("企业竞赛试卷A");
        paper.setPaperMode("exam");
        paper.setDurationMinutes(30);
        paper.setPassScore(3);
        return paper;
    }

    private ExamPaperEntity buildQuestionnairePaper() {
        ExamPaperEntity paper = new ExamPaperEntity();
        paper.setId(2001L);
        paper.setPaperName("企业问卷A");
        paper.setPaperMode("questionnaire");
        paper.setDurationMinutes(null);
        paper.setPassScore(null);
        return paper;
    }

    private ExamPaperQuestionEntity buildSingleQuestion(Long id, Integer sortNo) {
        ExamPaperQuestionEntity question = new ExamPaperQuestionEntity();
        question.setId(id);
        question.setPaperId(2001L);
        question.setQuestionType("single");
        question.setStemSnapshot("题目" + id);
        question.setCorrectAnswerSnapshot(id == 1L ? "[\"A\"]" : "[\"D\"]");
        question.setAnalysisSnapshot("解析" + id);
        question.setScoreSnapshot(5);
        question.setRequiredFlag(1);
        question.setDefaultSortNo(sortNo);
        return question;
    }

    private ExamPaperQuestionOptionEntity buildOption(Long paperQuestionId, String key, String text, Integer sortNo) {
        ExamPaperQuestionOptionEntity option = new ExamPaperQuestionOptionEntity();
        option.setId(11L);
        option.setPaperQuestionId(paperQuestionId);
        option.setOptionKey(key);
        option.setOptionText(text);
        option.setSortNo(sortNo);
        return option;
    }

    private AnswerSheetEntity buildAnswerSheet(String status) {
        AnswerSheetEntity sheet = new AnswerSheetEntity();
        sheet.setId(9001L);
        sheet.setSessionId(1001L);
        sheet.setPaperId(2001L);
        sheet.setReceiverId(501L);
        sheet.setUserId(10L);
        sheet.setSheetStatus(status);
        sheet.setStartTime(LocalDateTime.now().minusMinutes(10));
        sheet.setDeadlineTime(LocalDateTime.now().plusMinutes(20));
        return sheet;
    }

    private AnswerSheetEntity buildH5AnswerSheet() {
        AnswerSheetEntity sheet = new AnswerSheetEntity();
        sheet.setId(9901L);
        sheet.setSessionId(1001L);
        sheet.setPaperId(2001L);
        sheet.setEntryType("h5");
        sheet.setH5Name("李四");
        sheet.setH5Mobile("13800138000");
        sheet.setInteractiveMode(1);
        sheet.setCurrentQuestionIndex(0);
        sheet.setSheetStatus("answering");
        sheet.setStartTime(LocalDateTime.now().minusMinutes(5));
        sheet.setDeadlineTime(LocalDateTime.now().plusMinutes(25));
        return sheet;
    }

    private AnswerItemEntity buildAnswerItem(Long paperQuestionId, String userAnswer) {
        AnswerItemEntity item = new AnswerItemEntity();
        item.setId(7001L);
        item.setSheetId(9001L);
        item.setPaperQuestionId(paperQuestionId);
        item.setQuestionType("single");
        item.setQuestionSortNo(1);
        item.setUserAnswer(userAnswer);
        return item;
    }
}
