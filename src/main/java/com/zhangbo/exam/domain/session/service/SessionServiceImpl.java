package com.zhangbo.exam.domain.session.service;

import com.zhangbo.exam.admin.dto.SessionCloseDto;
import com.zhangbo.exam.admin.dto.SessionAccessLogQueryDto;
import com.zhangbo.exam.admin.dto.SessionPublishCheckDto;
import com.zhangbo.exam.admin.dto.SessionPublishDto;
import com.zhangbo.exam.admin.dto.SessionQueryDto;
import com.zhangbo.exam.admin.dto.SessionSaveDto;
import com.zhangbo.exam.admin.vo.SessionActionResultVo;
import com.zhangbo.exam.admin.vo.SessionAccessLogListItemVo;
import com.zhangbo.exam.admin.vo.SessionDetailVo;
import com.zhangbo.exam.admin.vo.SessionListItemVo;
import com.zhangbo.exam.admin.vo.SessionPublishCheckVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhangbo.exam.domain.answer.entity.AnswerAccessLogEntity;
import com.zhangbo.exam.domain.answer.mapper.AnswerAccessLogMapper;
import com.zhangbo.exam.domain.paper.entity.ExamPaperEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperQuestionEntity;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionMapper;
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.session.entity.ExamSessionEntity;
import com.zhangbo.exam.domain.session.entity.ExamSessionReceiverEntity;
import com.zhangbo.exam.domain.session.mapper.ExamSessionMapper;
import com.zhangbo.exam.domain.session.mapper.ExamSessionReceiverMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class SessionServiceImpl implements SessionService {

    private static final DateTimeFormatter SESSION_CODE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final ExamSessionMapper examSessionMapper;
    private final ExamPaperMapper examPaperMapper;
    private final ExamPaperQuestionMapper examPaperQuestionMapper;
    private final ExamSessionReceiverMapper examSessionReceiverMapper;
    private final AnswerAccessLogMapper answerAccessLogMapper;
    private final FeishuUserMapper feishuUserMapper;
    private final ReportExportJobLogMapper reportExportJobLogMapper;

    public SessionServiceImpl(ExamSessionMapper examSessionMapper,
                              ExamPaperMapper examPaperMapper,
                              ExamPaperQuestionMapper examPaperQuestionMapper,
                              ExamSessionReceiverMapper examSessionReceiverMapper,
                              AnswerAccessLogMapper answerAccessLogMapper,
                              FeishuUserMapper feishuUserMapper,
                              ReportExportJobLogMapper reportExportJobLogMapper) {
        this.examSessionMapper = examSessionMapper;
        this.examPaperMapper = examPaperMapper;
        this.examPaperQuestionMapper = examPaperQuestionMapper;
        this.examSessionReceiverMapper = examSessionReceiverMapper;
        this.answerAccessLogMapper = answerAccessLogMapper;
        this.feishuUserMapper = feishuUserMapper;
        this.reportExportJobLogMapper = reportExportJobLogMapper;
    }

    @Override
    public PageResponse<SessionListItemVo> list(SessionQueryDto queryDto) {
        Page<ExamSessionEntity> page = new Page<>(
                queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto.pageSize() == null ? 20 : queryDto.pageSize()
        );
        LambdaQueryWrapper<ExamSessionEntity> wrapper = new LambdaQueryWrapper<ExamSessionEntity>()
                .like(StringUtils.hasText(queryDto.keyword()), ExamSessionEntity::getSessionName, queryDto.keyword())
                .eq(StringUtils.hasText(queryDto.status()), ExamSessionEntity::getStatus, queryDto.status())
                .orderByDesc(ExamSessionEntity::getId);
        Page<ExamSessionEntity> resultPage = examSessionMapper.selectPage(page, wrapper);
        List<Long> paperIds = resultPage.getRecords().stream()
                .map(ExamSessionEntity::getPaperId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, String> paperNameMap = paperIds.isEmpty()
                ? Map.of()
                : examPaperMapper.selectBatchIds(paperIds).stream()
                .collect(Collectors.toMap(ExamPaperEntity::getId, ExamPaperEntity::getPaperName));
        return new PageResponse<>(
                resolvePageTotal(resultPage.getTotal(), wrapper, resultPage.getRecords().size()),
                resultPage.getRecords().stream().map(session -> new SessionListItemVo(
                        session.getId(),
                        session.getSessionName(),
                        session.getSessionCode(),
                        session.getStatus(),
                        paperNameMap.get(session.getPaperId()),
                        session.getManualClosedFlag(),
                        session.getEnableH5Entry(),
                        session.getEnableSseTrialMode()
                )).toList()
        );
    }

    private long resolvePageTotal(Long pageTotal,
                                  LambdaQueryWrapper<ExamSessionEntity> wrapper,
                                  int recordSize) {
        if (pageTotal != null && pageTotal > 0) {
            return pageTotal;
        }
        Long counted = examSessionMapper.selectCount(wrapper);
        if (counted != null && counted > 0) {
            return counted;
        }
        return recordSize;
    }

    @Override
    public SessionDetailVo detail(Long sessionId) {
        ExamSessionEntity session = requireSession(sessionId);
        return new SessionDetailVo(
                session.getId(),
                session.getPaperId(),
                session.getSessionName(),
                session.getSessionCode(),
                session.getStatus(),
                session.getBgType(),
                session.getBgValue(),
                session.getManualClosedFlag(),
                session.getEnableH5Entry(),
                session.getEnableSseTrialMode()
        );
    }

    @Override
    public PageResponse<SessionAccessLogListItemVo> listAccessLogs(SessionAccessLogQueryDto queryDto) {
        SessionAccessLogQueryDto actualQuery = queryDto == null
                ? new SessionAccessLogQueryDto(null, null, null, null, null, 1, 10)
                : queryDto;
        if (actualQuery.sessionId() == null) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        requireSession(actualQuery.sessionId());
        List<AnswerAccessLogEntity> logs = answerAccessLogMapper.selectList(
                new LambdaQueryWrapper<AnswerAccessLogEntity>()
                        .eq(AnswerAccessLogEntity::getSessionId, actualQuery.sessionId())
                        .orderByDesc(AnswerAccessLogEntity::getId)
        );
        List<AnswerAccessLogEntity> filteredLogs = logs.stream()
                .filter(log -> actualQuery.userId() == null || Objects.equals(actualQuery.userId(), log.getUserId()))
                .filter(log -> !StringUtils.hasText(actualQuery.eventType()) || actualQuery.eventType().equalsIgnoreCase(log.getEventType()))
                .filter(log -> actualQuery.createdAtFrom() == null || (log.getCreatedAt() != null && !log.getCreatedAt().isBefore(actualQuery.createdAtFrom())))
                .filter(log -> actualQuery.createdAtTo() == null || (log.getCreatedAt() != null && !log.getCreatedAt().isAfter(actualQuery.createdAtTo())))
                .toList();
        List<Long> userIds = filteredLogs.stream()
                .map(AnswerAccessLogEntity::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, String> userNameMap = userIds.isEmpty()
                ? Map.of()
                : feishuUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(FeishuUserEntity::getId, FeishuUserEntity::getName));
        int pageNo = actualQuery.pageNo() == null || actualQuery.pageNo() < 1 ? 1 : actualQuery.pageNo();
        int pageSize = actualQuery.pageSize() == null || actualQuery.pageSize() < 1 ? 10 : actualQuery.pageSize();
        int fromIndex = Math.min((pageNo - 1) * pageSize, filteredLogs.size());
        int toIndex = Math.min(fromIndex + pageSize, filteredLogs.size());
        List<SessionAccessLogListItemVo> records = filteredLogs.subList(fromIndex, toIndex).stream()
                .map(log -> new SessionAccessLogListItemVo(
                        log.getId(),
                        log.getSheetId(),
                        log.getSessionId(),
                        log.getUserId(),
                        userNameMap.get(log.getUserId()),
                        log.getEventType(),
                        log.getIp(),
                        log.getDeviceInfo(),
                        log.getUserAgent(),
                        log.getRejectReason(),
                        log.getCreatedAt()
                )).toList();
        return new PageResponse<>(filteredLogs.size(), records);
    }

    @Override
    public SessionPublishCheckVo publishCheck(SessionPublishCheckDto publishCheckDto) {
        ExamSessionEntity session = requireSession(publishCheckDto.sessionId());
        List<String> errors = new java.util.ArrayList<>();
        ExamPaperEntity paper = examPaperMapper.selectById(session.getPaperId());
        if (paper == null) {
            errors.add("试卷不存在");
        }
        if (!"draft".equalsIgnoreCase(session.getStatus())) {
            errors.add("场次状态必须为草稿");
        }
        List<ExamSessionReceiverEntity> receivers = examSessionReceiverMapper.selectList(
                new LambdaQueryWrapper<ExamSessionReceiverEntity>()
                        .eq(ExamSessionReceiverEntity::getSessionId, session.getId())
        );
        boolean enableH5Entry = Integer.valueOf(1).equals(session.getEnableH5Entry());
        if (!enableH5Entry && (receivers == null || receivers.isEmpty())) {
            errors.add("接收人不能为空");
        }
        List<ExamPaperQuestionEntity> questions = examPaperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                        .eq(ExamPaperQuestionEntity::getPaperId, session.getPaperId())
        );
        if (questions == null || questions.isEmpty()) {
            errors.add("试卷题目不能为空");
        }
        validatePaperScoreConfig(paper, questions, errors);
        return new SessionPublishCheckVo(errors.isEmpty(), errors);
    }

    @Override
    public Long save(SessionSaveDto saveDto) {
        validatePaperExists(saveDto.paperId());
        if (saveDto.id() == null) {
            ExamSessionEntity entity = new ExamSessionEntity();
            entity.setPaperId(saveDto.paperId());
            entity.setSessionName(saveDto.sessionName());
            entity.setSessionCode(buildSessionCode());
            entity.setBgType(saveDto.bgType());
            entity.setBgValue(saveDto.bgValue());
            entity.setEnableH5Entry(normalizeFlag(saveDto.enableH5Entry()));
            entity.setEnableSseTrialMode(normalizeFlag(saveDto.enableSseTrialMode()));
            entity.setStatus("draft");
            entity.setManualClosedFlag(0);
            examSessionMapper.insert(entity);
            insertSessionOperationLog(entity.getId(), "save",
                    "{\"paperId\":" + entity.getPaperId() + ",\"status\":\"draft\"}");
            return entity.getId();
        }

        ExamSessionEntity existing = requireSession(saveDto.id());
        if (!"draft".equalsIgnoreCase(existing.getStatus())) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_STATUS_INVALID);
        }
        existing.setPaperId(saveDto.paperId());
        existing.setSessionName(saveDto.sessionName());
        existing.setBgType(saveDto.bgType());
        existing.setBgValue(saveDto.bgValue());
        existing.setEnableH5Entry(normalizeFlag(saveDto.enableH5Entry()));
        existing.setEnableSseTrialMode(normalizeFlag(saveDto.enableSseTrialMode()));
        examSessionMapper.updateById(existing);
        insertSessionOperationLog(existing.getId(), "save",
                "{\"paperId\":" + existing.getPaperId() + ",\"status\":\"" + existing.getStatus() + "\"}");
        return existing.getId();
    }

    @Override
    public SessionActionResultVo publish(SessionPublishDto publishDto) {
        ExamSessionEntity existing = requireSession(publishDto.sessionId());
        validatePaperExists(existing.getPaperId());
        if (!"draft".equalsIgnoreCase(existing.getStatus())) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_STATUS_INVALID);
        }
        existing.setStatus("published");
        existing.setPublishTime(LocalDateTime.now());
        existing.setManualClosedFlag(0);
        examSessionMapper.updateById(existing);
        insertSessionOperationLog(existing.getId(), "publish",
                "{\"status\":\"published\"}");
        return new SessionActionResultVo(existing.getId(), existing.getStatus(), existing.getManualClosedFlag(), true);
    }

    @Override
    public SessionActionResultVo close(SessionCloseDto closeDto) {
        ExamSessionEntity existing = requireSession(closeDto.sessionId());
        String status = existing.getStatus();
        if (!"published".equalsIgnoreCase(status) && !"running".equalsIgnoreCase(status)) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_STATUS_INVALID);
        }
        existing.setStatus("closed");
        existing.setManualClosedFlag(1);
        existing.setCloseTime(LocalDateTime.now());
        examSessionMapper.updateById(existing);
        insertSessionOperationLog(existing.getId(), "close",
                "{\"status\":\"closed\",\"reason\":\"" + sanitizeLogValue(closeDto.reason()) + "\"}");
        return new SessionActionResultVo(existing.getId(), existing.getStatus(), existing.getManualClosedFlag(), true);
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

    private String sanitizeLogValue(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private ExamSessionEntity requireSession(Long sessionId) {
        ExamSessionEntity existing = examSessionMapper.selectById(sessionId);
        if (existing == null) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_NOT_FOUND);
        }
        return existing;
    }

    private void validatePaperExists(Long paperId) {
        if (paperId == null) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        ExamPaperEntity paper = examPaperMapper.selectById(paperId);
        if (paper == null) {
            throw new BizException(ErrorCodeEnum.EXAM_PAPER_NOT_FOUND);
        }
    }

    private String buildSessionCode() {
        return "S-" + LocalDateTime.now().format(SESSION_CODE_FORMATTER);
    }

    private Integer normalizeFlag(Integer flag) {
        return Integer.valueOf(1).equals(flag) ? 1 : 0;
    }

    private void validatePaperScoreConfig(ExamPaperEntity paper,
                                          List<ExamPaperQuestionEntity> questions,
                                          List<String> errors) {
        if (paper == null || questions == null || questions.isEmpty()) {
            return;
        }
        if (!"exam".equalsIgnoreCase(paper.getPaperMode())) {
            return;
        }
        Integer totalScore = paper.getTotalScore();
        Integer passScore = paper.getPassScore();
        if (totalScore == null || totalScore <= 0) {
            errors.add("考试试卷总分必须大于0");
            return;
        }
        if (passScore == null || passScore < 0 || passScore > totalScore) {
            errors.add("及格分必须在0到总分之间");
        }
        boolean hasInvalidQuestionScore = questions.stream()
                .map(ExamPaperQuestionEntity::getScoreSnapshot)
                .anyMatch(score -> score == null || score <= 0);
        if (hasInvalidQuestionScore) {
            errors.add("考试试卷题目分值必须大于0");
            return;
        }
        int sumScore = questions.stream()
                .map(ExamPaperQuestionEntity::getScoreSnapshot)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
        if (sumScore != totalScore) {
            errors.add("试卷总分与题目分值合计不一致");
        }
    }
}
