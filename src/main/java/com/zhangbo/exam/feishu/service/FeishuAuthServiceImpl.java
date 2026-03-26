package com.zhangbo.exam.feishu.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhangbo.exam.app.vo.AccessCheckVo;
import com.zhangbo.exam.common.constant.AuthConstants;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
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
import com.zhangbo.exam.feishu.config.FeishuAuthProperties;
import com.zhangbo.exam.feishu.vo.FeishuCallbackVo;
import com.zhangbo.exam.feishu.vo.FeishuLoginUrlVo;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class FeishuAuthServiceImpl implements FeishuAuthService {

    private final FeishuUserMapper feishuUserMapper;
    private final ExamSessionMapper examSessionMapper;
    private final ExamSessionReceiverMapper examSessionReceiverMapper;
    private final ExamPaperMapper examPaperMapper;
    private final FeishuAuthProperties feishuAuthProperties;
    private final FeishuOpenApiClient feishuOpenApiClient;
    private final ReportExportJobLogMapper reportExportJobLogMapper;

    public FeishuAuthServiceImpl(FeishuUserMapper feishuUserMapper,
                                 ExamSessionMapper examSessionMapper,
                                 ExamSessionReceiverMapper examSessionReceiverMapper,
                                 ExamPaperMapper examPaperMapper,
                                 FeishuAuthProperties feishuAuthProperties,
                                 FeishuOpenApiClient feishuOpenApiClient,
                                 ReportExportJobLogMapper reportExportJobLogMapper) {
        this.feishuUserMapper = feishuUserMapper;
        this.examSessionMapper = examSessionMapper;
        this.examSessionReceiverMapper = examSessionReceiverMapper;
        this.examPaperMapper = examPaperMapper;
        this.feishuAuthProperties = feishuAuthProperties;
        this.feishuOpenApiClient = feishuOpenApiClient;
        this.reportExportJobLogMapper = reportExportJobLogMapper;
    }

    @Override
    public FeishuLoginUrlVo buildLoginUrl(String sessionCode, String redirectUri) {
        if (!StringUtils.hasText(sessionCode) || !StringUtils.hasText(redirectUri)) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        String state = sessionCode + ":" + UUID.randomUUID();
        ExamSessionEntity examSession = findSessionByCode(sessionCode);
        String loginUrl = feishuAuthProperties.getBaseUrl()
                + "?app_id=" + feishuAuthProperties.getAppId()
                + "&redirect_uri=" + URLEncoder.encode(redirectUri, StandardCharsets.UTF_8)
                + "&state=" + state;
        insertFeishuAuthOperationLog(
                examSession,
                "build_login_url",
                "{\"sessionCode\":\"" + sessionCode + "\",\"success\":true}"
        );
        return new FeishuLoginUrlVo(loginUrl, state);
    }

    @Override
    public FeishuCallbackVo callback(String code, String state) {
        if (!StringUtils.hasText(code) || !StringUtils.hasText(state)) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        String sessionCode = parseSessionCode(state);
        ExamSessionEntity examSession = findSessionByCode(sessionCode);
        try {
            FeishuAccessTokenInfo tokenInfo = feishuOpenApiClient.exchangeUserAccessToken(code);
            FeishuUserInfo userInfo = feishuOpenApiClient.getUserInfo(tokenInfo.userAccessToken());
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                throw new BizException(ErrorCodeEnum.FEISHU_NOT_LOGIN);
            }
            HttpSession session = attributes.getRequest().getSession(true);
            session.setAttribute(AuthConstants.CURRENT_FEISHU_OPEN_ID, userInfo.openId());
            upsertCurrentUser(userInfo);
            insertFeishuAuthOperationLog(
                    examSession,
                    "callback",
                    "{\"sessionCode\":\"" + sessionCode + "\",\"openId\":\"" + userInfo.openId() + "\",\"success\":true}"
            );
            return new FeishuCallbackVo(sessionCode, userInfo.openId(), true);
        } catch (RuntimeException exception) {
            insertFeishuAuthOperationLog(
                    examSession,
                    "callback",
                    "{\"sessionCode\":\"" + sessionCode + "\",\"success\":false,\"errorMessage\":\""
                            + sanitizeForJson(exception.getMessage()) + "\"}"
            );
            throw exception;
        }
    }

    @Override
    public AccessCheckVo accessCheck(String sessionCode) {
        if (!StringUtils.hasText(sessionCode)) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        ExamSessionEntity examSession = findSessionByCode(sessionCode);
        try {
            String currentOpenId = resolveCurrentOpenId();
            FeishuUserEntity currentUser = feishuUserMapper.selectOne(new LambdaQueryWrapper<FeishuUserEntity>()
                    .eq(FeishuUserEntity::getOpenId, currentOpenId)
                    .last("LIMIT 1"));
            if (currentUser == null) {
                throw new BizException(ErrorCodeEnum.FEISHU_NOT_LOGIN);
            }

            if (examSession == null) {
                throw new BizException(ErrorCodeEnum.EXAM_SESSION_NOT_FOUND);
            }
            if ("draft".equalsIgnoreCase(examSession.getStatus())) {
                throw new BizException(ErrorCodeEnum.EXAM_SESSION_NOT_PUBLISHED);
            }
            if ("closed".equalsIgnoreCase(examSession.getStatus())
                    || "finished".equalsIgnoreCase(examSession.getStatus())) {
                throw new BizException(ErrorCodeEnum.EXAM_SESSION_CLOSED);
            }

            ExamSessionReceiverEntity receiver = examSessionReceiverMapper.selectOne(
                    new LambdaQueryWrapper<ExamSessionReceiverEntity>()
                            .eq(ExamSessionReceiverEntity::getSessionId, examSession.getId())
                            .eq(ExamSessionReceiverEntity::getUserId, currentUser.getId())
                            .last("LIMIT 1")
            );
            if (receiver == null) {
                throw new BizException(ErrorCodeEnum.EXAM_RECEIVER_NOT_MATCH);
            }

            ExamPaperEntity examPaper = examPaperMapper.selectById(examSession.getPaperId());
            String answerStatus = receiver.getAnswerStatus();
            insertFeishuAuthOperationLog(
                    examSession,
                    "access_check",
                    "{\"sessionCode\":\"" + sessionCode + "\",\"userId\":" + currentUser.getId() + ",\"success\":true}"
            );
            return new AccessCheckVo(
                    true,
                    examSession.getId(),
                    examPaper == null ? null : examPaper.getPaperName(),
                    examPaper == null ? null : examPaper.getPaperMode(),
                    receiver.getReceiveStatus(),
                    answerStatus,
                    "not_started".equalsIgnoreCase(answerStatus)
            );
        } catch (RuntimeException exception) {
            insertFeishuAuthOperationLog(
                    examSession,
                    "access_check",
                    "{\"sessionCode\":\"" + sessionCode + "\",\"success\":false,\"errorMessage\":\""
                            + sanitizeForJson(exception.getMessage()) + "\"}"
            );
            throw exception;
        }
    }

    private String resolveCurrentOpenId() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BizException(ErrorCodeEnum.FEISHU_NOT_LOGIN);
        }
        Object openIdInSession = attributes.getRequest().getSession(false) == null
                ? null
                : attributes.getRequest().getSession(false).getAttribute(AuthConstants.CURRENT_FEISHU_OPEN_ID);
        String openId = openIdInSession instanceof String ? (String) openIdInSession : null;
        if (!StringUtils.hasText(openId)) {
            openId = attributes.getRequest().getHeader("X-Feishu-Open-Id");
        }
        if (!StringUtils.hasText(openId)) {
            throw new BizException(ErrorCodeEnum.FEISHU_NOT_LOGIN);
        }
        return openId;
    }

    private String parseSessionCode(String state) {
        int separatorIndex = state.indexOf(':');
        return separatorIndex > 0 ? state.substring(0, separatorIndex) : state;
    }

    private ExamSessionEntity findSessionByCode(String sessionCode) {
        if (!StringUtils.hasText(sessionCode)) {
            return null;
        }
        return examSessionMapper.selectOne(new LambdaQueryWrapper<ExamSessionEntity>()
                .eq(ExamSessionEntity::getSessionCode, sessionCode)
                .last("LIMIT 1"));
    }

    private void insertFeishuAuthOperationLog(ExamSessionEntity examSession, String operationType, String contentJson) {
        ReportExportJobLogEntity log = new ReportExportJobLogEntity();
        log.setSessionId(examSession == null ? null : examSession.getId());
        log.setPaperId(examSession == null ? null : examSession.getPaperId());
        log.setOperatorId(null);
        log.setOperationType(operationType);
        log.setTargetType("feishu_auth");
        log.setTargetId(examSession == null ? null : examSession.getId());
        log.setContentJson(contentJson);
        reportExportJobLogMapper.insert(log);
    }

    private String sanitizeForJson(String message) {
        if (message == null) {
            return "";
        }
        return message.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private void upsertCurrentUser(FeishuUserInfo userInfo) {
        FeishuUserEntity existingUser = feishuUserMapper.selectOne(new LambdaQueryWrapper<FeishuUserEntity>()
                .eq(FeishuUserEntity::getOpenId, userInfo.openId())
                .last("LIMIT 1"));
        if (existingUser == null) {
            FeishuUserEntity entity = new FeishuUserEntity();
            entity.setOpenId(userInfo.openId());
            entity.setUserId(userInfo.userId());
            entity.setUnionId(userInfo.unionId());
            entity.setTenantKey(userInfo.tenantKey());
            entity.setName(StringUtils.hasText(userInfo.name()) ? userInfo.name() : userInfo.openId());
            entity.setEmployeeNo(userInfo.employeeNo());
            entity.setStatus(1);
            feishuUserMapper.insert(entity);
            return;
        }
        existingUser.setUserId(userInfo.userId());
        existingUser.setUnionId(userInfo.unionId());
        existingUser.setTenantKey(userInfo.tenantKey());
        if (StringUtils.hasText(userInfo.name())) {
            existingUser.setName(userInfo.name());
        }
        existingUser.setEmployeeNo(userInfo.employeeNo());
        if (existingUser.getStatus() == null) {
            existingUser.setStatus(1);
        }
        feishuUserMapper.updateById(existingUser);
    }
}
