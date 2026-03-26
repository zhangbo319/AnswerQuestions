package com.zhangbo.exam.domain.session.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhangbo.exam.admin.dto.SessionReceiverImportDto;
import com.zhangbo.exam.admin.dto.SessionReceiverQueryDto;
import com.zhangbo.exam.admin.dto.SessionSendCardBatchQueryDto;
import com.zhangbo.exam.admin.dto.SessionSendCardBatchRetryDto;
import com.zhangbo.exam.admin.dto.SessionSendCardDto;
import com.zhangbo.exam.admin.dto.SessionSendCardLogQueryDto;
import com.zhangbo.exam.admin.vo.SessionReceiverListItemVo;
import com.zhangbo.exam.admin.vo.SessionReceiverImportResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchRetryResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchRetryItemVo;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchSummaryVo;
import com.zhangbo.exam.admin.vo.SessionSendCardLogItemVo;
import com.zhangbo.exam.admin.vo.SessionSendCardRetryResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardResultVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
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
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SessionReceiverServiceImpl implements SessionReceiverService {

    private static final String IDENTIFIER_USER_ID = "userId";
    private static final String IDENTIFIER_OPEN_ID = "openId";
    private static final String IDENTIFIER_EMPLOYEE_NO = "employeeNo";

    private final ExamSessionMapper examSessionMapper;
    private final ExamSessionReceiverMapper examSessionReceiverMapper;
    private final FeishuUserMapper feishuUserMapper;
    private final ExamPaperMapper examPaperMapper;
    private final FeishuOpenApiClient feishuOpenApiClient;
    private final ReportExportJobLogMapper reportExportJobLogMapper;
    private final SessionReceiverSendLogMapper sessionReceiverSendLogMapper;

    public SessionReceiverServiceImpl(ExamSessionMapper examSessionMapper,
                                      ExamSessionReceiverMapper examSessionReceiverMapper,
                                      FeishuUserMapper feishuUserMapper,
                                      ExamPaperMapper examPaperMapper,
                                      FeishuOpenApiClient feishuOpenApiClient,
                                      ReportExportJobLogMapper reportExportJobLogMapper,
                                      SessionReceiverSendLogMapper sessionReceiverSendLogMapper) {
        this.examSessionMapper = examSessionMapper;
        this.examSessionReceiverMapper = examSessionReceiverMapper;
        this.feishuUserMapper = feishuUserMapper;
        this.examPaperMapper = examPaperMapper;
        this.feishuOpenApiClient = feishuOpenApiClient;
        this.reportExportJobLogMapper = reportExportJobLogMapper;
        this.sessionReceiverSendLogMapper = sessionReceiverSendLogMapper;
    }

    @Override
    public PageResponse<SessionReceiverListItemVo> list(SessionReceiverQueryDto queryDto) {
        requireSession(queryDto.sessionId());
        List<Long> keywordUserIds = resolveKeywordUserIds(queryDto.keyword());
        if (StringUtils.hasText(queryDto.keyword()) && keywordUserIds.isEmpty()) {
            return new PageResponse<>(0L, List.of());
        }
        Page<ExamSessionReceiverEntity> page = new Page<>(
                queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto.pageSize() == null ? 20 : queryDto.pageSize()
        );
        LambdaQueryWrapper<ExamSessionReceiverEntity> wrapper = new LambdaQueryWrapper<ExamSessionReceiverEntity>()
                .in(keywordUserIds != null && !keywordUserIds.isEmpty(), ExamSessionReceiverEntity::getUserId, keywordUserIds)
                .eq(ExamSessionReceiverEntity::getSessionId, queryDto.sessionId())
                .eq(StringUtils.hasText(queryDto.receiveStatus()), ExamSessionReceiverEntity::getReceiveStatus, queryDto.receiveStatus())
                .eq(queryDto.userId() != null, ExamSessionReceiverEntity::getUserId, queryDto.userId())
                .eq(StringUtils.hasText(queryDto.answerStatus()), ExamSessionReceiverEntity::getAnswerStatus, queryDto.answerStatus())
                .like(StringUtils.hasText(queryDto.sendErrorKeyword()), ExamSessionReceiverEntity::getSendErrorMessage, queryDto.sendErrorKeyword())
                .eq(queryDto.sendErrorCode() != null, ExamSessionReceiverEntity::getSendErrorCode, queryDto.sendErrorCode())
                .isNotNull(Boolean.TRUE.equals(queryDto.hasCardMessageId()), ExamSessionReceiverEntity::getCardMessageId)
                .isNull(Boolean.FALSE.equals(queryDto.hasCardMessageId()), ExamSessionReceiverEntity::getCardMessageId)
                .ge(queryDto.receiveTimeFrom() != null, ExamSessionReceiverEntity::getReceiveTime, queryDto.receiveTimeFrom())
                .le(queryDto.receiveTimeTo() != null, ExamSessionReceiverEntity::getReceiveTime, queryDto.receiveTimeTo())
                .orderByDesc(ExamSessionReceiverEntity::getId);
        Page<ExamSessionReceiverEntity> resultPage = examSessionReceiverMapper.selectPage(page, wrapper);
        List<Long> userIds = resultPage.getRecords().stream()
                .map(ExamSessionReceiverEntity::getUserId)
                .distinct()
                .toList();
        Map<Long, FeishuUserEntity> userMap = userIds.isEmpty()
                ? Map.of()
                : feishuUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(FeishuUserEntity::getId, user -> user));

        List<SessionReceiverListItemVo> records = resultPage.getRecords().stream()
                .map(receiver -> {
                    FeishuUserEntity user = userMap.get(receiver.getUserId());
                    return new SessionReceiverListItemVo(
                            receiver.getId(),
                            receiver.getUserId(),
                            user == null ? null : user.getName(),
                            user == null ? null : user.getEmployeeNo(),
                            user == null ? null : user.getPrimaryDepartmentName(),
                            receiver.getReceiveStatus(),
                            receiver.getAnswerStatus(),
                            receiver.getCardMessageId(),
                            receiver.getReceiveTime(),
                            receiver.getSendErrorMessage(),
                            receiver.getSendErrorCode()
                    );
                })
                .toList();
        return new PageResponse<>(resultPage.getTotal(), records);
    }

    @Override
    public SessionReceiverImportResultVo importReceivers(SessionReceiverImportDto importDto) {
        ExamSessionEntity session = requireSession(importDto.sessionId());
        List<Long> userIds = importDto.userIds() == null ? List.of() : importDto.userIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        List<FeishuUserEntity> users = userIds.isEmpty() ? List.of() : feishuUserMapper.selectBatchIds(userIds);
        insertReceivers(session, users);
        insertSessionOperationLog(session.getId(), "import_receivers",
                "{\"importedCount\":" + users.size() + ",\"totalCount\":" + userIds.size() + "}");
        return new SessionReceiverImportResultVo(session.getId(), users.size(), userIds.size(), true);
    }

    @Override
    public SessionReceiverImportResultVo importReceiversFromExcel(Long sessionId, MultipartFile file) {
        ExamSessionEntity session = requireSession(sessionId);
        if (file == null || file.isEmpty()) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        ExcelReceiverIdentifiers identifiers = extractReceiverIdentifiers(file);
        List<FeishuUserEntity> users = findUsersByIdentifiers(identifiers);
        insertReceivers(session, users);
        insertSessionOperationLog(session.getId(), "import_receivers",
                "{\"importedCount\":" + users.size() + ",\"totalCount\":" + identifiers.values().size() + "}");
        return new SessionReceiverImportResultVo(session.getId(), users.size(), identifiers.values().size(), true);
    }

    @Override
    public SessionSendCardResultVo sendCards(SessionSendCardDto sendCardDto) {
        ExamSessionEntity session = requireSession(sendCardDto.sessionId());
        ExamPaperEntity paper = examPaperMapper.selectById(session.getPaperId());
        if (paper == null) {
            throw new BizException(ErrorCodeEnum.EXAM_PAPER_NOT_FOUND);
        }
        List<Long> targetUserIds = sendCardDto.receiverUserIds() == null ? List.of() : sendCardDto.receiverUserIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        List<ExamSessionReceiverEntity> receivers = examSessionReceiverMapper.selectList(new LambdaQueryWrapper<ExamSessionReceiverEntity>()
                .eq(ExamSessionReceiverEntity::getSessionId, session.getId())
                .in(!targetUserIds.isEmpty(), ExamSessionReceiverEntity::getUserId, targetUserIds));
        List<Long> receiverUserIds = receivers.stream()
                .map(ExamSessionReceiverEntity::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, FeishuUserEntity> userMap = receiverUserIds.isEmpty()
                ? Map.of()
                : feishuUserMapper.selectBatchIds(receiverUserIds).stream()
                .collect(Collectors.toMap(FeishuUserEntity::getId, user -> user));
        String batchNo = generateBatchNo("SEND");

        int sentCount = 0;
        int failedCount = 0;
        for (ExamSessionReceiverEntity receiver : receivers) {
            FeishuUserEntity user = userMap.get(receiver.getUserId());
            if (user == null) {
                receiver.setReceiveStatus("failed");
                receiver.setReceiveTime(LocalDateTime.now());
                receiver.setSendErrorMessage(ErrorCodeEnum.FEISHU_NOT_LOGIN.getMsg());
                receiver.setSendErrorCode(ErrorCodeEnum.FEISHU_NOT_LOGIN.getCode());
                examSessionReceiverMapper.updateById(receiver);
                insertSessionReceiverOperationLog(
                        session.getId(),
                        receiver.getId(),
                        "send_card_item",
                        false,
                        ErrorCodeEnum.FEISHU_NOT_LOGIN.getCode(),
                        String.valueOf(ErrorCodeEnum.FEISHU_NOT_LOGIN.getCode()),
                        ErrorCodeEnum.FEISHU_NOT_LOGIN.getMsg(),
                        null,
                        batchNo,
                        "{\"userId\":" + receiver.getUserId() + ",\"success\":false,\"errorCode\":"
                                + ErrorCodeEnum.FEISHU_NOT_LOGIN.getCode() + ",\"errorMessage\":\""
                                + sanitizeForJson(ErrorCodeEnum.FEISHU_NOT_LOGIN.getMsg()) + "\"}"
                );
                failedCount++;
                continue;
            }
            try {
                FeishuCardSendResult result = feishuOpenApiClient.sendExamCard(
                        user.getOpenId(),
                        session.getSessionCode(),
                        paper.getPaperName()
                );
                receiver.setReceiveStatus("sent");
                receiver.setCardMessageId(result.messageId());
                receiver.setReceiveTime(LocalDateTime.now());
                receiver.setSendErrorMessage("发送成功");
                receiver.setSendErrorCode(0);
                examSessionReceiverMapper.updateById(receiver);
                insertSessionReceiverOperationLog(
                        session.getId(),
                        receiver.getId(),
                        "send_card_item",
                        true,
                        0,
                        null,
                        null,
                        result.messageId(),
                        batchNo,
                        "{\"userId\":" + receiver.getUserId() + ",\"success\":true,\"errorCode\":0,\"cardMessageId\":\""
                                + sanitizeForJson(result.messageId()) + "\"}"
                );
                sentCount++;
            } catch (RuntimeException exception) {
                receiver.setReceiveStatus("failed");
                receiver.setReceiveTime(LocalDateTime.now());
                receiver.setSendErrorMessage(resolveErrorMessage(exception));
                receiver.setSendErrorCode(resolveErrorCode(exception));
                examSessionReceiverMapper.updateById(receiver);
                insertSessionReceiverOperationLog(
                        session.getId(),
                        receiver.getId(),
                        "send_card_item",
                        false,
                        resolveErrorCode(exception),
                        resolveRawErrorCode(exception),
                        resolveErrorMessage(exception),
                        null,
                        batchNo,
                        "{\"userId\":" + receiver.getUserId() + ",\"success\":false,\"errorCode\":"
                                + resolveErrorCode(exception) + ",\"errorMessage\":\""
                                + sanitizeForJson(resolveErrorMessage(exception)) + "\"}"
                );
                failedCount++;
            }
        }
        insertSessionOperationLog(session.getId(), "send_card",
                "{\"sentCount\":" + sentCount + ",\"failedCount\":" + failedCount
                        + ",\"totalCount\":" + receivers.size() + ",\"success\":" + (failedCount == 0) + "}");
        return new SessionSendCardResultVo(session.getId(), sentCount, receivers.size(), batchNo, failedCount == 0);
    }

    @Override
    public SessionSendCardRetryResultVo retrySendCard(Long receiverId) {
        return retrySendCardInternal(receiverId, generateBatchNo("RETRY"));
    }

    private SessionSendCardRetryResultVo retrySendCardInternal(Long receiverId, String batchNo) {
        ExamSessionReceiverEntity receiver = examSessionReceiverMapper.selectById(receiverId);
        if (receiver == null) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_RECEIVER_NOT_FOUND);
        }
        if (!"failed".equalsIgnoreCase(receiver.getReceiveStatus())) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_RECEIVER_STATUS_INVALID);
        }
        ExamSessionEntity session = requireSession(receiver.getSessionId());
        ExamPaperEntity paper = examPaperMapper.selectById(session.getPaperId());
        if (paper == null) {
            throw new BizException(ErrorCodeEnum.EXAM_PAPER_NOT_FOUND);
        }
        FeishuUserEntity user = feishuUserMapper.selectById(receiver.getUserId());
        if (user == null) {
            throw new BizException(ErrorCodeEnum.FEISHU_NOT_LOGIN);
        }
        try {
            FeishuCardSendResult result = feishuOpenApiClient.sendExamCard(
                    user.getOpenId(),
                    session.getSessionCode(),
                    paper.getPaperName()
            );
            receiver.setReceiveStatus("sent");
            receiver.setCardMessageId(result.messageId());
            receiver.setReceiveTime(LocalDateTime.now());
            receiver.setSendErrorMessage("发送成功");
            receiver.setSendErrorCode(0);
            examSessionReceiverMapper.updateById(receiver);
            insertSessionReceiverOperationLog(
                    session.getId(),
                    receiverId,
                    "retry_send_card_item",
                    true,
                    0,
                    null,
                    null,
                    result.messageId(),
                    batchNo,
                    "{\"userId\":" + receiver.getUserId() + ",\"success\":true,\"errorCode\":0,\"cardMessageId\":\""
                            + sanitizeForJson(result.messageId()) + "\"}"
            );
            insertSessionOperationLog(session.getId(), "retry_send_card",
                    "{\"receiverId\":" + receiverId + ",\"success\":true}");
            return new SessionSendCardRetryResultVo(session.getId(), receiverId, "sent", result.messageId(), 0, batchNo, true);
        } catch (RuntimeException exception) {
            receiver.setReceiveStatus("failed");
            receiver.setReceiveTime(LocalDateTime.now());
            receiver.setSendErrorMessage(resolveErrorMessage(exception));
            receiver.setSendErrorCode(resolveErrorCode(exception));
            examSessionReceiverMapper.updateById(receiver);
            insertSessionReceiverOperationLog(
                    session.getId(),
                    receiverId,
                    "retry_send_card_item",
                    false,
                    resolveErrorCode(exception),
                    resolveRawErrorCode(exception),
                    resolveErrorMessage(exception),
                    null,
                    batchNo,
                    "{\"userId\":" + receiver.getUserId() + ",\"success\":false,\"errorCode\":"
                            + resolveErrorCode(exception) + ",\"errorMessage\":\""
                            + sanitizeForJson(resolveErrorMessage(exception)) + "\"}"
            );
            insertSessionOperationLog(session.getId(), "retry_send_card",
                    "{\"receiverId\":" + receiverId + ",\"success\":false,\"errorMessage\":\""
                            + sanitizeForJson(exception.getMessage()) + "\"}");
            return new SessionSendCardRetryResultVo(session.getId(), receiverId, "failed", receiver.getCardMessageId(),
                    resolveErrorCode(exception), batchNo, false);
        }
    }

    @Override
    public SessionSendCardBatchRetryResultVo batchRetrySendCards(SessionSendCardBatchRetryDto batchRetryDto) {
        List<Long> receiverIds = batchRetryDto.receiverIds() == null ? List.of() : batchRetryDto.receiverIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        String batchNo = generateBatchNo("RETRY-BATCH");
        int successCount = 0;
        int failedCount = 0;
        List<SessionSendCardBatchRetryItemVo> items = new ArrayList<>();
        for (Long receiverId : receiverIds) {
            try {
                SessionSendCardRetryResultVo result = retrySendCardInternal(receiverId, batchNo);
                if (result.success()) {
                    successCount++;
                } else {
                    failedCount++;
                }
                items.add(new SessionSendCardBatchRetryItemVo(
                        receiverId,
                        result.success(),
                        result.receiveStatus(),
                        result.cardMessageId(),
                        result.success() ? null : findLatestReceiverError(receiverId),
                        result.errorCode()
                ));
            } catch (RuntimeException exception) {
                failedCount++;
                items.add(new SessionSendCardBatchRetryItemVo(
                        receiverId,
                        false,
                        "failed",
                        null,
                        resolveErrorMessage(exception),
                        resolveErrorCode(exception)
                ));
            }
        }
        return new SessionSendCardBatchRetryResultVo(receiverIds.size(), successCount, failedCount, batchNo, true, items);
    }

    @Override
    public List<SessionSendCardLogItemVo> listSendCardLogs(Long receiverId) {
        return sessionReceiverSendLogMapper.selectList(new LambdaQueryWrapper<SessionReceiverSendLogEntity>()
                        .eq(SessionReceiverSendLogEntity::getReceiverId, receiverId)
                        .orderByAsc(SessionReceiverSendLogEntity::getId))
                .stream()
                .map(this::mapSendCardLogItem)
                .toList();
    }

    @Override
    public List<SessionSendCardLogItemVo> listSendCardLogsByBatchNo(String batchNo) {
        return sessionReceiverSendLogMapper.selectList(new LambdaQueryWrapper<SessionReceiverSendLogEntity>()
                        .eq(SessionReceiverSendLogEntity::getBatchNo, batchNo)
                        .orderByAsc(SessionReceiverSendLogEntity::getId))
                .stream()
                .map(this::mapSendCardLogItem)
                .toList();
    }

    @Override
    public PageResponse<SessionSendCardLogItemVo> listSendCardLogs(SessionSendCardLogQueryDto queryDto) {
        Page<SessionReceiverSendLogEntity> page = new Page<>(
                queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto.pageSize() == null ? 20 : queryDto.pageSize()
        );
        LambdaQueryWrapper<SessionReceiverSendLogEntity> wrapper = new LambdaQueryWrapper<SessionReceiverSendLogEntity>()
                .eq(queryDto.receiverId() != null, SessionReceiverSendLogEntity::getReceiverId, queryDto.receiverId())
                .eq(StringUtils.hasText(queryDto.operationType()), SessionReceiverSendLogEntity::getOperationType, queryDto.operationType())
                .eq(queryDto.success() != null, SessionReceiverSendLogEntity::getSuccessFlag, Boolean.TRUE.equals(queryDto.success()) ? 1 : 0)
                .eq(queryDto.errorCode() != null, SessionReceiverSendLogEntity::getErrorCode, queryDto.errorCode())
                .eq(StringUtils.hasText(queryDto.rawErrorCode()), SessionReceiverSendLogEntity::getRawErrorCode, queryDto.rawErrorCode())
                .eq(StringUtils.hasText(queryDto.batchNo()), SessionReceiverSendLogEntity::getBatchNo, queryDto.batchNo())
                .ge(queryDto.createdAtFrom() != null, SessionReceiverSendLogEntity::getCreatedAt, queryDto.createdAtFrom())
                .le(queryDto.createdAtTo() != null, SessionReceiverSendLogEntity::getCreatedAt, queryDto.createdAtTo())
                .orderByDesc(SessionReceiverSendLogEntity::getId);
        Page<SessionReceiverSendLogEntity> resultPage = sessionReceiverSendLogMapper.selectPage(page, wrapper);
        List<SessionSendCardLogItemVo> records = resultPage.getRecords().stream()
                .map(this::mapSendCardLogItem)
                .toList();
        return new PageResponse<>(resultPage.getTotal(), records);
    }

    @Override
    public PageResponse<SessionSendCardLogItemVo> listSendCardLogsByBatch(SessionSendCardLogQueryDto queryDto) {
        if (queryDto == null || !StringUtils.hasText(queryDto.batchNo())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        return listSendCardLogs(queryDto);
    }

    @Override
    public SessionSendCardBatchSummaryVo getSendCardBatchSummary(String batchNo) {
        if (!StringUtils.hasText(batchNo)) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        List<SessionReceiverSendLogEntity> logs = sessionReceiverSendLogMapper.selectList(
                new LambdaQueryWrapper<SessionReceiverSendLogEntity>()
                        .eq(SessionReceiverSendLogEntity::getBatchNo, batchNo)
                        .orderByAsc(SessionReceiverSendLogEntity::getCreatedAt)
                        .orderByAsc(SessionReceiverSendLogEntity::getId)
        );
        if (logs.isEmpty()) {
            return new SessionSendCardBatchSummaryVo(batchNo, null, 0, 0, 0, "success", null, null, null, null, null);
        }
        return buildBatchSummary(logs);
    }

    @Override
    public PageResponse<SessionSendCardBatchSummaryVo> listSendCardBatchSummaries(SessionSendCardBatchQueryDto queryDto) {
        int pageNo = queryDto.pageNo() == null ? 1 : queryDto.pageNo();
        int pageSize = queryDto.pageSize() == null ? 20 : queryDto.pageSize();
        long offset = Math.max(0, (long) (pageNo - 1) * pageSize);
        Long total = sessionReceiverSendLogMapper.countBatchSummaries(
                queryDto.sessionId(),
                queryDto.batchNo(),
                queryDto.createdAtFrom(),
                queryDto.createdAtTo(),
                queryDto.hasFailed(),
                queryDto.errorCode(),
                queryDto.rawErrorCode(),
                queryDto.batchStatus()
        );
        List<SessionSendCardBatchSummaryVo> records = total != null && total > 0
                ? sessionReceiverSendLogMapper.selectBatchSummaries(
                queryDto.sessionId(),
                queryDto.batchNo(),
                queryDto.createdAtFrom(),
                queryDto.createdAtTo(),
                queryDto.hasFailed(),
                queryDto.errorCode(),
                queryDto.rawErrorCode(),
                queryDto.batchStatus(),
                offset,
                (long) pageSize
        )
                : List.of();
        return new PageResponse<>(total == null ? 0L : total, records);
    }

    private List<Long> resolveKeywordUserIds(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }
        return feishuUserMapper.selectList(new LambdaQueryWrapper<FeishuUserEntity>()
                        .like(FeishuUserEntity::getName, keyword))
                .stream()
                .map(FeishuUserEntity::getId)
                .distinct()
                .toList();
    }

    private void insertSessionOperationLog(Long sessionId, String operationType, String contentJson) {
        ReportExportJobLogEntity log = new ReportExportJobLogEntity();
        log.setSessionId(sessionId);
        log.setPaperId(null);
        log.setOperatorId(null);
        log.setOperationType(operationType);
        log.setTargetType("session");
        log.setTargetId(sessionId);
        log.setContentJson(contentJson);
        reportExportJobLogMapper.insert(log);
    }

    private void insertSessionReceiverOperationLog(Long sessionId,
                                                   Long receiverId,
                                                   String operationType,
                                                   boolean success,
                                                   Integer errorCode,
                                                   String rawErrorCode,
                                                   String errorMessage,
                                                   String cardMessageId,
                                                   String batchNo,
                                                   String contentJson) {
        ReportExportJobLogEntity log = new ReportExportJobLogEntity();
        log.setSessionId(sessionId);
        log.setPaperId(null);
        log.setOperatorId(null);
        log.setOperationType(operationType);
        log.setTargetType("session_receiver");
        log.setTargetId(receiverId);
        log.setSuccessFlag(success ? 1 : 0);
        log.setErrorCode(errorCode);
        log.setErrorMessage(errorMessage);
        log.setCardMessageId(cardMessageId);
        log.setContentJson(contentJson);
        reportExportJobLogMapper.insert(log);

        SessionReceiverSendLogEntity sendLog = new SessionReceiverSendLogEntity();
        sendLog.setSessionId(sessionId);
        sendLog.setReceiverId(receiverId);
        ExamSessionReceiverEntity receiver = examSessionReceiverMapper.selectById(receiverId);
        sendLog.setUserId(receiver == null ? null : receiver.getUserId());
        sendLog.setOperationType(operationType);
        sendLog.setSuccessFlag(success ? 1 : 0);
        sendLog.setErrorCode(errorCode);
        sendLog.setRawErrorCode(rawErrorCode);
        sendLog.setErrorMessage(errorMessage);
        sendLog.setCardMessageId(cardMessageId);
        sendLog.setBatchNo(batchNo);
        sendLog.setContentJson(contentJson);
        sessionReceiverSendLogMapper.insert(sendLog);
    }

    private ExamSessionEntity requireSession(Long sessionId) {
        ExamSessionEntity session = examSessionMapper.selectById(sessionId);
        if (session == null) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_NOT_FOUND);
        }
        return session;
    }

    private void insertReceivers(ExamSessionEntity session, List<FeishuUserEntity> users) {
        for (FeishuUserEntity user : users) {
            ExamSessionReceiverEntity existing = examSessionReceiverMapper.selectOne(new LambdaQueryWrapper<ExamSessionReceiverEntity>()
                    .eq(ExamSessionReceiverEntity::getSessionId, session.getId())
                    .eq(ExamSessionReceiverEntity::getUserId, user.getId())
                    .last("LIMIT 1"));
            if (existing != null) {
                continue;
            }
            ExamSessionReceiverEntity receiver = new ExamSessionReceiverEntity();
            receiver.setSessionId(session.getId());
            receiver.setUserId(user.getId());
            receiver.setReceiveStatus("pending");
            receiver.setAnswerStatus("not_started");
            examSessionReceiverMapper.insert(receiver);
        }
    }

    private List<FeishuUserEntity> findUsersByIdentifiers(ExcelReceiverIdentifiers identifiers) {
        if (identifiers.values().isEmpty()) {
            return List.of();
        }
        return switch (identifiers.identifierType()) {
            case IDENTIFIER_OPEN_ID -> feishuUserMapper.selectList(
                    new LambdaQueryWrapper<FeishuUserEntity>()
                            .in(FeishuUserEntity::getOpenId, identifiers.values())
            );
            case IDENTIFIER_EMPLOYEE_NO -> feishuUserMapper.selectList(
                    new LambdaQueryWrapper<FeishuUserEntity>()
                            .in(FeishuUserEntity::getEmployeeNo, identifiers.values())
            );
            default -> {
                List<Long> userIds = identifiers.values().stream()
                        .filter(StringUtils::hasText)
                        .filter(this::isLongValue)
                        .map(Long::valueOf)
                        .distinct()
                        .toList();
                yield userIds.isEmpty() ? List.of() : feishuUserMapper.selectBatchIds(userIds);
            }
        };
    }

    private ExcelReceiverIdentifiers extractReceiverIdentifiers(MultipartFile file) {
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null || sheet.getPhysicalNumberOfRows() == 0) {
                return new ExcelReceiverIdentifiers(IDENTIFIER_USER_ID, List.of());
            }
            DataFormatter formatter = new DataFormatter();
            Row firstRow = sheet.getRow(sheet.getFirstRowNum());
            String firstCell = firstRow == null ? "" : normalizeHeader(formatter.formatCellValue(firstRow.getCell(0)));
            String identifierType = resolveIdentifierType(firstCell);
            int startRow = identifierType == null ? sheet.getFirstRowNum() : sheet.getFirstRowNum() + 1;
            String finalIdentifierType = identifierType == null ? IDENTIFIER_USER_ID : identifierType;
            LinkedHashSet<String> values = new LinkedHashSet<>();
            for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                String value = formatter.formatCellValue(row.getCell(0));
                if (StringUtils.hasText(value)) {
                    values.add(value.trim());
                }
            }
            return new ExcelReceiverIdentifiers(finalIdentifierType, new ArrayList<>(values));
        } catch (IOException exception) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
    }

    private String resolveIdentifierType(String headerValue) {
        return switch (headerValue) {
            case "userid", "user_id" -> IDENTIFIER_USER_ID;
            case "openid", "open_id" -> IDENTIFIER_OPEN_ID;
            case "employeeno", "employee_no", "工号" -> IDENTIFIER_EMPLOYEE_NO;
            default -> null;
        };
    }

    private String normalizeHeader(String headerValue) {
        return headerValue == null ? "" : headerValue.replace(" ", "").toLowerCase();
    }

    private String sanitizeForJson(String message) {
        if (message == null) {
            return "";
        }
        return message.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String resolveErrorMessage(RuntimeException exception) {
        return exception.getMessage() == null ? ErrorCodeEnum.SYSTEM_ERROR.getMsg() : exception.getMessage();
    }

    private Integer resolveErrorCode(RuntimeException exception) {
        if (exception instanceof BizException bizException) {
            return bizException.getCode();
        }
        return ErrorCodeEnum.SYSTEM_ERROR.getCode();
    }

    private String resolveRawErrorCode(RuntimeException exception) {
        if (exception instanceof BizException bizException) {
            return String.valueOf(bizException.getCode());
        }
        return String.valueOf(ErrorCodeEnum.SYSTEM_ERROR.getCode());
    }

    private String generateBatchNo(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    private String findLatestReceiverError(Long receiverId) {
        return sessionReceiverSendLogMapper.selectList(new LambdaQueryWrapper<SessionReceiverSendLogEntity>()
                        .eq(SessionReceiverSendLogEntity::getReceiverId, receiverId)
                        .orderByDesc(SessionReceiverSendLogEntity::getId))
                .stream()
                .map(log -> StringUtils.hasText(log.getErrorMessage())
                        ? log.getErrorMessage()
                        : parseStringValue(log.getContentJson(), "errorMessage"))
                .filter(StringUtils::hasText)
                .findFirst()
                .orElse(null);
    }

    private boolean parseBooleanValue(String contentJson, String key) {
        String value = parseStringValue(contentJson, key);
        return "true".equalsIgnoreCase(value);
    }

    private String parseStringValue(String contentJson, String key) {
        if (!StringUtils.hasText(contentJson) || !StringUtils.hasText(key)) {
            return null;
        }
        String quotedPattern = "\"" + key + "\":\"";
        int quotedIndex = contentJson.indexOf(quotedPattern);
        if (quotedIndex >= 0) {
            int start = quotedIndex + quotedPattern.length();
            int end = contentJson.indexOf("\"", start);
            return end >= start ? contentJson.substring(start, end) : null;
        }
        String plainPattern = "\"" + key + "\":";
        int plainIndex = contentJson.indexOf(plainPattern);
        if (plainIndex >= 0) {
            int start = plainIndex + plainPattern.length();
            int end = contentJson.indexOf(",", start);
            if (end < 0) {
                end = contentJson.indexOf("}", start);
            }
            return end >= start ? contentJson.substring(start, end).trim() : null;
        }
        return null;
    }

    private SessionSendCardLogItemVo mapSendCardLogItem(SessionReceiverSendLogEntity log) {
        Boolean success = log.getSuccessFlag() == null ? null : log.getSuccessFlag() == 1;
        return new SessionSendCardLogItemVo(
                log.getReceiverId(),
                log.getOperationType(),
                success != null ? success : parseBooleanValue(log.getContentJson(), "success"),
                StringUtils.hasText(log.getCardMessageId()) ? log.getCardMessageId() : parseStringValue(log.getContentJson(), "cardMessageId"),
                StringUtils.hasText(log.getErrorMessage()) ? log.getErrorMessage() : parseStringValue(log.getContentJson(), "errorMessage"),
                log.getErrorCode() != null ? log.getErrorCode() : parseIntegerValue(log.getContentJson(), "errorCode"),
                StringUtils.hasText(log.getRawErrorCode()) ? log.getRawErrorCode() : String.valueOf(log.getErrorCode() != null ? log.getErrorCode() : parseIntegerValue(log.getContentJson(), "errorCode")),
                log.getBatchNo(),
                log.getCreatedAt()
        );
    }

    private SessionSendCardBatchSummaryVo buildBatchSummary(List<SessionReceiverSendLogEntity> logs) {
        List<SessionReceiverSendLogEntity> sortedLogs = logs.stream()
                .sorted(Comparator.comparing(SessionReceiverSendLogEntity::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        int successCount = (int) sortedLogs.stream()
                .filter(log -> Integer.valueOf(1).equals(log.getSuccessFlag()))
                .count();
        int failedCount = sortedLogs.size() - successCount;
        String batchStatus = failedCount == 0 ? "success" : "partial_failed";
        SessionReceiverSendLogEntity latestFailedLog = sortedLogs.stream()
                .filter(log -> Integer.valueOf(0).equals(log.getSuccessFlag()))
                .reduce((first, second) -> second)
                .orElse(null);
        return new SessionSendCardBatchSummaryVo(
                sortedLogs.get(0).getBatchNo(),
                sortedLogs.get(0).getSessionId(),
                sortedLogs.size(),
                successCount,
                failedCount,
                batchStatus,
                latestFailedLog == null ? null : latestFailedLog.getErrorCode(),
                latestFailedLog == null ? null : latestFailedLog.getRawErrorCode(),
                latestFailedLog == null ? null : latestFailedLog.getErrorMessage(),
                sortedLogs.get(0).getCreatedAt(),
                sortedLogs.get(sortedLogs.size() - 1).getCreatedAt()
        );
    }

    private Integer parseIntegerValue(String contentJson, String key) {
        String value = parseStringValue(contentJson, key);
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private boolean isLongValue(String value) {
        try {
            Long.parseLong(value);
            return true;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private record ExcelReceiverIdentifiers(String identifierType, List<String> values) {
    }
}
