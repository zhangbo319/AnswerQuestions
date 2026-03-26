package com.zhangbo.exam.feishu.service;

import com.zhangbo.exam.app.vo.AccessCheckVo;
import com.zhangbo.exam.common.exception.BizException;
import com.zhangbo.exam.feishu.config.FeishuAuthProperties;
import com.zhangbo.exam.feishu.vo.FeishuCallbackVo;
import com.zhangbo.exam.feishu.vo.FeishuLoginUrlVo;
import com.zhangbo.exam.domain.paper.entity.ExamPaperEntity;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.session.entity.ExamSessionEntity;
import com.zhangbo.exam.domain.session.entity.ExamSessionReceiverEntity;
import com.zhangbo.exam.domain.session.mapper.ExamSessionMapper;
import com.zhangbo.exam.domain.session.mapper.ExamSessionReceiverMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeishuAuthServiceImplTests {

    @Mock
    private FeishuUserMapper feishuUserMapper;

    @Mock
    private ExamSessionMapper examSessionMapper;

    @Mock
    private ExamSessionReceiverMapper examSessionReceiverMapper;

    @Mock
    private ExamPaperMapper examPaperMapper;

    @Mock
    private FeishuOpenApiClient feishuOpenApiClient;

    @Mock
    private ReportExportJobLogMapper reportExportJobLogMapper;

    private final FeishuAuthProperties feishuAuthProperties = new FeishuAuthProperties();

    private FeishuAuthServiceImpl service;

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void shouldBuildConfiguredFeishuLoginUrl() {
        feishuAuthProperties.setAppId("cli_test");
        feishuAuthProperties.setBaseUrl("https://accounts.feishu.cn/open-apis/authen/v1/index");
        service = new FeishuAuthServiceImpl(
                feishuUserMapper,
                examSessionMapper,
                examSessionReceiverMapper,
                examPaperMapper,
                feishuAuthProperties,
                feishuOpenApiClient,
                reportExportJobLogMapper
        );
        when(examSessionMapper.selectOne(any())).thenReturn(buildSession());

        FeishuLoginUrlVo result = service.buildLoginUrl("S001", "https://example.com/callback");

        assertFalse(result.state().isBlank());
        assertTrue(result.state().startsWith("S001:"));
        assertNotEquals("", result.loginUrl());
        assertTrue(result.loginUrl().contains("?app_id=cli_test&redirect_uri=https%3A%2F%2Fexample.com%2Fcallback"));
        assertTrue(result.loginUrl().contains("state=" + result.state()));
        verify(reportExportJobLogMapper).insert(any(ReportExportJobLogEntity.class));
    }

    @Test
    void shouldRejectAccessCheckWhenCurrentUserHeaderMissing() {
        service = new FeishuAuthServiceImpl(
                feishuUserMapper,
                examSessionMapper,
                examSessionReceiverMapper,
                examPaperMapper,
                feishuAuthProperties,
                feishuOpenApiClient,
                reportExportJobLogMapper
        );
        RequestContextHolder.resetRequestAttributes();

        assertThrows(BizException.class, () -> service.accessCheck("S001"));
    }

    @Test
    void shouldReturnAllowedAccessCheckWhenReceiverMatches() {
        service = new FeishuAuthServiceImpl(
                feishuUserMapper,
                examSessionMapper,
                examSessionReceiverMapper,
                examPaperMapper,
                feishuAuthProperties,
                feishuOpenApiClient,
                reportExportJobLogMapper
        );
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Feishu-Open-Id", "ou_001");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        FeishuUserEntity user = new FeishuUserEntity();
        user.setId(10L);
        user.setOpenId("ou_001");

        ExamSessionEntity session = new ExamSessionEntity();
        session.setId(1001L);
        session.setPaperId(2001L);
        session.setSessionCode("S001");
        session.setStatus("published");

        ExamPaperEntity paper = new ExamPaperEntity();
        paper.setId(2001L);
        paper.setPaperName("企业竞赛试卷A");
        paper.setPaperMode("exam");

        ExamSessionReceiverEntity receiver = new ExamSessionReceiverEntity();
        receiver.setSessionId(1001L);
        receiver.setUserId(10L);
        receiver.setReceiveStatus("sent");
        receiver.setAnswerStatus("not_started");

        when(feishuUserMapper.selectOne(any())).thenReturn(user);
        when(examSessionMapper.selectOne(any())).thenReturn(session);
        when(examPaperMapper.selectById(2001L)).thenReturn(paper);
        when(examSessionReceiverMapper.selectOne(any())).thenReturn(receiver);

        AccessCheckVo result = service.accessCheck("S001");

        assertTrue(result.allowed());
        assertEquals(1001L, result.sessionId());
        assertEquals("企业竞赛试卷A", result.paperName());
        assertEquals("exam", result.paperMode());
        assertEquals("sent", result.receiverStatus());
        assertEquals("not_started", result.sheetStatus());
        assertTrue(result.needStart());
        verify(reportExportJobLogMapper).insert(any(ReportExportJobLogEntity.class));
    }

    @Test
    void shouldStoreOpenIdIntoSessionWhenCallbackInvoked() {
        service = new FeishuAuthServiceImpl(
                feishuUserMapper,
                examSessionMapper,
                examSessionReceiverMapper,
                examPaperMapper,
                feishuAuthProperties,
                feishuOpenApiClient,
                reportExportJobLogMapper
        );
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        when(feishuOpenApiClient.exchangeUserAccessToken("auth_code_001"))
                .thenReturn(FeishuAuthOpenApiClientTestsSupport.tokenInfo());
        when(feishuOpenApiClient.getUserInfo("user_access_token_001"))
                .thenReturn(FeishuAuthOpenApiClientTestsSupport.userInfo());
        when(feishuUserMapper.selectOne(any())).thenReturn(null);
        when(examSessionMapper.selectOne(any())).thenReturn(buildSession());

        FeishuCallbackVo result = service.callback("auth_code_001", "S001:state-001");

        assertEquals("S001", result.sessionCode());
        assertEquals("ou_001", result.openId());
        assertTrue(result.loggedIn());
        assertEquals("ou_001", session.getAttribute("CURRENT_FEISHU_OPEN_ID"));
        verify(feishuUserMapper).insert(any(FeishuUserEntity.class));
        verify(reportExportJobLogMapper).insert(any(ReportExportJobLogEntity.class));
    }

    @Test
    void shouldWriteOperationLogWhenCallbackFails() {
        service = new FeishuAuthServiceImpl(
                feishuUserMapper,
                examSessionMapper,
                examSessionReceiverMapper,
                examPaperMapper,
                feishuAuthProperties,
                feishuOpenApiClient,
                reportExportJobLogMapper
        );
        when(examSessionMapper.selectOne(any())).thenReturn(buildSession());
        when(feishuOpenApiClient.exchangeUserAccessToken("auth_code_001"))
                .thenThrow(new BizException(com.zhangbo.exam.common.enums.ErrorCodeEnum.FEISHU_AUTH_FAILED));

        assertThrows(BizException.class, () -> service.callback("auth_code_001", "S001:state-001"));

        verify(reportExportJobLogMapper).insert(any(ReportExportJobLogEntity.class));
        verify(feishuUserMapper, never()).insert(any(FeishuUserEntity.class));
    }

    @Test
    void shouldPreferSessionOpenIdWhenAccessChecking() {
        service = new FeishuAuthServiceImpl(
                feishuUserMapper,
                examSessionMapper,
                examSessionReceiverMapper,
                examPaperMapper,
                feishuAuthProperties,
                feishuOpenApiClient,
                reportExportJobLogMapper
        );
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("CURRENT_FEISHU_OPEN_ID", "ou_001");
        request.setSession(session);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        FeishuUserEntity user = new FeishuUserEntity();
        user.setId(10L);
        user.setOpenId("ou_001");

        ExamSessionEntity sessionEntity = new ExamSessionEntity();
        sessionEntity.setId(1001L);
        sessionEntity.setPaperId(2001L);
        sessionEntity.setSessionCode("S001");
        sessionEntity.setStatus("published");

        ExamPaperEntity paper = new ExamPaperEntity();
        paper.setId(2001L);
        paper.setPaperName("企业竞赛试卷A");
        paper.setPaperMode("exam");

        ExamSessionReceiverEntity receiver = new ExamSessionReceiverEntity();
        receiver.setSessionId(1001L);
        receiver.setUserId(10L);
        receiver.setReceiveStatus("sent");
        receiver.setAnswerStatus("not_started");

        when(feishuUserMapper.selectOne(any())).thenReturn(user);
        when(examSessionMapper.selectOne(any())).thenReturn(sessionEntity);
        when(examPaperMapper.selectById(2001L)).thenReturn(paper);
        when(examSessionReceiverMapper.selectOne(any())).thenReturn(receiver);

        AccessCheckVo result = service.accessCheck("S001");

        assertTrue(result.allowed());
        assertEquals(1001L, result.sessionId());
        verify(reportExportJobLogMapper).insert(any(ReportExportJobLogEntity.class));
    }

    @Test
    void shouldWriteOperationLogWhenAccessCheckFails() {
        service = new FeishuAuthServiceImpl(
                feishuUserMapper,
                examSessionMapper,
                examSessionReceiverMapper,
                examPaperMapper,
                feishuAuthProperties,
                feishuOpenApiClient,
                reportExportJobLogMapper
        );
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Feishu-Open-Id", "ou_001");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        when(feishuUserMapper.selectOne(any())).thenReturn(buildUser());
        when(examSessionMapper.selectOne(any())).thenReturn(buildSession());
        when(examSessionReceiverMapper.selectOne(any())).thenReturn(null);

        assertThrows(BizException.class, () -> service.accessCheck("S001"));

        verify(reportExportJobLogMapper).insert(any(ReportExportJobLogEntity.class));
    }

    @Test
    void shouldWriteDistinctOperationTypesForFeishuAuthActions() {
        service = new FeishuAuthServiceImpl(
                feishuUserMapper,
                examSessionMapper,
                examSessionReceiverMapper,
                examPaperMapper,
                feishuAuthProperties,
                feishuOpenApiClient,
                reportExportJobLogMapper
        );
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Feishu-Open-Id", "ou_001");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        when(examSessionMapper.selectOne(any())).thenReturn(buildSession());
        when(feishuUserMapper.selectOne(any())).thenReturn(buildUser());
        when(examPaperMapper.selectById(2001L)).thenReturn(buildPaper());
        when(examSessionReceiverMapper.selectOne(any())).thenReturn(buildReceiver());
        when(feishuOpenApiClient.exchangeUserAccessToken("auth_code_001"))
                .thenReturn(FeishuAuthOpenApiClientTestsSupport.tokenInfo());
        when(feishuOpenApiClient.getUserInfo("user_access_token_001"))
                .thenReturn(FeishuAuthOpenApiClientTestsSupport.userInfo());

        service.buildLoginUrl("S001", "https://example.com/callback");
        service.callback("auth_code_001", "S001:state-001");
        service.accessCheck("S001");

        verify(reportExportJobLogMapper, times(3)).insert(any(ReportExportJobLogEntity.class));
    }

    private ExamSessionEntity buildSession() {
        ExamSessionEntity session = new ExamSessionEntity();
        session.setId(1001L);
        session.setPaperId(2001L);
        session.setSessionCode("S001");
        session.setStatus("published");
        return session;
    }

    private FeishuUserEntity buildUser() {
        FeishuUserEntity user = new FeishuUserEntity();
        user.setId(10L);
        user.setOpenId("ou_001");
        return user;
    }

    private ExamPaperEntity buildPaper() {
        ExamPaperEntity paper = new ExamPaperEntity();
        paper.setId(2001L);
        paper.setPaperName("企业竞赛试卷A");
        paper.setPaperMode("exam");
        return paper;
    }

    private ExamSessionReceiverEntity buildReceiver() {
        ExamSessionReceiverEntity receiver = new ExamSessionReceiverEntity();
        receiver.setSessionId(1001L);
        receiver.setUserId(10L);
        receiver.setReceiveStatus("sent");
        receiver.setAnswerStatus("not_started");
        return receiver;
    }
}
