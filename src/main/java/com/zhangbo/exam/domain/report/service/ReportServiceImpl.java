package com.zhangbo.exam.domain.report.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.admin.dto.ReportExportJobBatchRetryDto;
import com.zhangbo.exam.admin.dto.ReportExportJobBatchCancelDto;
import com.zhangbo.exam.admin.dto.ReportExportJobQueryDto;
import com.zhangbo.exam.admin.dto.ReportExportJobLogQueryDto;
import com.zhangbo.exam.admin.dto.ReportQueryDto;
import com.zhangbo.exam.admin.vo.ReportExportJobBatchCancelResultVo;
import com.zhangbo.exam.admin.vo.ReportExportJobBatchRetryResultVo;
import com.zhangbo.exam.admin.vo.ReportExportJobDetailVo;
import com.zhangbo.exam.admin.vo.ReportExportJobListItemVo;
import com.zhangbo.exam.admin.vo.ReportExportJobLogItemVo;
import com.zhangbo.exam.admin.vo.ReportExportJobSubmitVo;
import com.zhangbo.exam.admin.vo.ReportExportResultVo;
import com.zhangbo.exam.admin.vo.ReportQuestionStatVo;
import com.zhangbo.exam.admin.vo.ReportSubjectiveStatVo;
import com.zhangbo.exam.admin.vo.ReportSummaryVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
import com.zhangbo.exam.domain.answer.entity.AnswerItemEntity;
import com.zhangbo.exam.domain.answer.entity.AnswerSheetEntity;
import com.zhangbo.exam.domain.answer.mapper.AnswerItemMapper;
import com.zhangbo.exam.domain.answer.mapper.AnswerSheetMapper;
import com.zhangbo.exam.domain.paper.entity.ExamPaperEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperQuestionEntity;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionMapper;
import com.zhangbo.exam.domain.report.entity.ReportExportJobEntity;
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobMapper;
import com.zhangbo.exam.domain.session.entity.ExamSessionEntity;
import com.zhangbo.exam.domain.session.entity.ExamSessionReceiverEntity;
import com.zhangbo.exam.domain.session.mapper.ExamSessionMapper;
import com.zhangbo.exam.domain.session.mapper.ExamSessionReceiverMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@Service
public class ReportServiceImpl implements ReportService {

    private final ExamSessionMapper examSessionMapper;
    private final ExamSessionReceiverMapper examSessionReceiverMapper;
    private final ExamPaperMapper examPaperMapper;
    private final AnswerSheetMapper answerSheetMapper;
    private final ExamPaperQuestionMapper examPaperQuestionMapper;
    private final AnswerItemMapper answerItemMapper;
    private final FeishuUserMapper feishuUserMapper;
    private final ReportExportJobMapper reportExportJobMapper;
    private final ReportExportJobLogMapper reportExportJobLogMapper;
    private final Executor reportExportExecutor;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final DateTimeFormatter REPORT_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter REPORT_TIME_FORMATTER_MINUTE = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
    private static final DateTimeFormatter REPORT_TIME_FORMATTER_SECOND = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public ReportServiceImpl(ExamSessionMapper examSessionMapper,
                             ExamSessionReceiverMapper examSessionReceiverMapper,
                             ExamPaperMapper examPaperMapper,
                             AnswerSheetMapper answerSheetMapper,
                             ExamPaperQuestionMapper examPaperQuestionMapper,
                             AnswerItemMapper answerItemMapper,
                             FeishuUserMapper feishuUserMapper,
                             ReportExportJobMapper reportExportJobMapper,
                             ReportExportJobLogMapper reportExportJobLogMapper,
                             @Qualifier("reportExportExecutor") Executor reportExportExecutor) {
        this.examSessionMapper = examSessionMapper;
        this.examSessionReceiverMapper = examSessionReceiverMapper;
        this.examPaperMapper = examPaperMapper;
        this.answerSheetMapper = answerSheetMapper;
        this.examPaperQuestionMapper = examPaperQuestionMapper;
        this.answerItemMapper = answerItemMapper;
        this.feishuUserMapper = feishuUserMapper;
        this.reportExportJobMapper = reportExportJobMapper;
        this.reportExportJobLogMapper = reportExportJobLogMapper;
        this.reportExportExecutor = reportExportExecutor;
    }

    @Override
    public ReportSummaryVo summary(Long sessionId, ReportQueryDto queryDto) {
        ExamSessionEntity session = requireSession(sessionId);
        ExamPaperEntity paper = examPaperMapper.selectById(session.getPaperId());
        List<ExamSessionReceiverEntity> receivers = examSessionReceiverMapper.selectList(
                new LambdaQueryWrapper<ExamSessionReceiverEntity>()
                        .eq(ExamSessionReceiverEntity::getSessionId, sessionId)
        );
        Set<Long> departmentUserIds = filterUserIdsByDepartment(receivers.stream()
                .map(ExamSessionReceiverEntity::getUserId)
                .filter(Objects::nonNull)
                .toList(), queryDto);
        List<AnswerSheetEntity> sheets = filterSheets(answerSheetMapper.selectList(
                new LambdaQueryWrapper<AnswerSheetEntity>()
                        .eq(AnswerSheetEntity::getSessionId, sessionId)
        ), queryDto, departmentUserIds);
        String entryType = queryDto == null ? null : queryDto.getEntryType();
        int receiverCount = entryType == null || entryType.isBlank()
                ? (departmentUserIds == null
                ? receivers.size()
                : (int) receivers.stream()
                .filter(receiver -> departmentUserIds.contains(receiver.getUserId()))
                .count())
                : sheets.size();
        int submittedCount = sheets.size();
        int passCount = (int) sheets.stream().filter(sheet -> sheet.getPassFlag() != null && sheet.getPassFlag() == 1).count();
        int failCount = (int) sheets.stream().filter(sheet -> sheet.getPassFlag() != null && sheet.getPassFlag() == 0).count();
        int highestScore = sheets.stream().map(AnswerSheetEntity::getFinalScore).filter(java.util.Objects::nonNull).max(Integer::compareTo).orElse(0);
        int lowestScore = sheets.stream().map(AnswerSheetEntity::getFinalScore).filter(java.util.Objects::nonNull).min(Integer::compareTo).orElse(0);
        int avgScore = sheets.isEmpty() ? 0 : (int) sheets.stream()
                .map(AnswerSheetEntity::getFinalScore)
                .filter(java.util.Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);
        return new ReportSummaryVo(
                sessionId,
                paper == null ? null : paper.getPaperName(),
                receiverCount,
                submittedCount,
                passCount,
                failCount,
                highestScore,
                lowestScore,
                avgScore
        );
    }

    @Override
    public PageResponse<ReportQuestionStatVo> questionStats(Long sessionId, ReportQueryDto queryDto) {
        ExamSessionEntity session = requireSession(sessionId);
        List<ExamPaperQuestionEntity> questions = examPaperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                        .eq(ExamPaperQuestionEntity::getPaperId, session.getPaperId())
                        .orderByAsc(ExamPaperQuestionEntity::getDefaultSortNo)
                        .orderByAsc(ExamPaperQuestionEntity::getId)
        );
        List<AnswerSheetEntity> sessionSheets = answerSheetMapper.selectList(
                new LambdaQueryWrapper<AnswerSheetEntity>()
                        .eq(AnswerSheetEntity::getSessionId, sessionId)
        );
        Set<Long> departmentUserIds = filterUserIdsByDepartment(sessionSheets.stream()
                .map(AnswerSheetEntity::getUserId)
                .filter(Objects::nonNull)
                .toList(), queryDto);
        List<AnswerSheetEntity> sheets = filterSheets(sessionSheets, queryDto, departmentUserIds);
        if (questions.isEmpty() || sheets.isEmpty()) {
            return new PageResponse<>(0, List.of());
        }
        List<Long> sheetIds = sheets.stream().map(AnswerSheetEntity::getId).toList();
        List<AnswerItemEntity> answerItems = answerItemMapper.selectList(
                new LambdaQueryWrapper<AnswerItemEntity>()
                        .in(AnswerItemEntity::getSheetId, sheetIds)
        ).stream()
                .filter(item -> sheetIds.contains(item.getSheetId()))
                .toList();
        Map<Long, List<AnswerItemEntity>> itemsByQuestionId = answerItems.stream()
                .collect(Collectors.groupingBy(AnswerItemEntity::getPaperQuestionId));

        List<ReportQuestionStatVo> stats = questions.stream()
                .filter(question -> isObjectiveQuestion(question.getQuestionType()))
                .map(question -> buildQuestionStat(question, itemsByQuestionId.getOrDefault(question.getId(), List.of())))
                .toList();
        return paginate(actualPageNo(queryDto), actualPageSize(queryDto), stats);
    }

    @Override
    public PageResponse<ReportSubjectiveStatVo> subjectiveQuestionStats(Long sessionId, ReportQueryDto queryDto) {
        ExamSessionEntity session = requireSession(sessionId);
        List<ExamPaperQuestionEntity> questions = examPaperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                        .eq(ExamPaperQuestionEntity::getPaperId, session.getPaperId())
                        .orderByAsc(ExamPaperQuestionEntity::getDefaultSortNo)
                        .orderByAsc(ExamPaperQuestionEntity::getId)
        );
        List<AnswerSheetEntity> sessionSheets = answerSheetMapper.selectList(
                new LambdaQueryWrapper<AnswerSheetEntity>()
                        .eq(AnswerSheetEntity::getSessionId, sessionId)
        );
        Set<Long> departmentUserIds = filterUserIdsByDepartment(sessionSheets.stream()
                .map(AnswerSheetEntity::getUserId)
                .filter(Objects::nonNull)
                .toList(), queryDto);
        List<AnswerSheetEntity> sheets = filterSheets(sessionSheets, queryDto, departmentUserIds);
        if (questions.isEmpty() || sheets.isEmpty()) {
            return new PageResponse<>(0, List.of());
        }
        List<Long> sheetIds = sheets.stream().map(AnswerSheetEntity::getId).toList();
        List<AnswerItemEntity> answerItems = answerItemMapper.selectList(
                new LambdaQueryWrapper<AnswerItemEntity>()
                        .in(AnswerItemEntity::getSheetId, sheetIds)
        ).stream()
                .filter(item -> sheetIds.contains(item.getSheetId()))
                .toList();
        Map<Long, List<AnswerItemEntity>> itemsByQuestionId = answerItems.stream()
                .collect(Collectors.groupingBy(AnswerItemEntity::getPaperQuestionId));

        List<ReportSubjectiveStatVo> stats = questions.stream()
                .filter(question -> isSubjectiveQuestion(question.getQuestionType()))
                .map(question -> buildSubjectiveQuestionStat(question, itemsByQuestionId.getOrDefault(question.getId(), List.of())))
                .toList();
        return paginate(actualPageNo(queryDto), actualPageSize(queryDto), stats);
    }

    @Override
    public ReportExportResultVo export(Long sessionId, ReportQueryDto queryDto) {
        ReportSummaryVo summary = summary(sessionId, queryDto);
        List<ReportQuestionStatVo> questionStats = questionStats(sessionId, withoutPagination(queryDto)).getRecords();
        List<ReportSubjectiveStatVo> subjectiveQuestionStats = subjectiveQuestionStats(sessionId, withoutPagination(queryDto)).getRecords();
        String fileName = "报表导出-" + sessionId + ".xlsx";
        try {
            Path filePath = Files.createTempFile("report-export-" + sessionId + "-", ".xlsx");
            try (XSSFWorkbook workbook = new XSSFWorkbook(); OutputStream outputStream = Files.newOutputStream(filePath)) {
                writeSummarySheet(workbook, summary);
                writeQuestionStatSheet(workbook, questionStats);
                writeSubjectiveQuestionStatSheet(workbook, subjectiveQuestionStats);
                workbook.write(outputStream);
            }
            return new ReportExportResultVo(fileName, filePath.toString(), true);
        } catch (Exception exception) {
            throw new BizException(ErrorCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public ReportExportJobSubmitVo submitExportJob(Long sessionId, ReportQueryDto queryDto) {
        requireSession(sessionId);
        ReportExportJobEntity job = new ReportExportJobEntity();
        job.setSessionId(sessionId);
        job.setExportType("report");
        job.setFilterJson(writeFilterJson(queryDto));
        job.setJobStatus("processing");
        job.setCreatedBy(null);
        reportExportJobMapper.insert(job);
        insertExportJobLog(job, "submit", "{\"jobStatus\":\"processing\"}");
        reportExportExecutor.execute(() -> executeExportJob(job.getId(), sessionId, queryDto));
        return new ReportExportJobSubmitVo(job.getId(), "processing");
    }

    @Override
    public ReportExportJobDetailVo getExportJobDetail(Long jobId) {
        ReportExportJobEntity job = reportExportJobMapper.selectById(jobId);
        if (job == null) {
            throw new BizException(ErrorCodeEnum.REPORT_EXPORT_JOB_NOT_FOUND);
        }
        return new ReportExportJobDetailVo(
                job.getId(),
                job.getSessionId(),
                job.getExportType(),
                job.getFileUrl(),
                job.getJobStatus(),
                job.getCreatedBy(),
                job.getCreatedAt(),
                job.getFinishedAt()
        );
    }

    @Override
    public List<ReportExportJobLogItemVo> listExportJobLogs(Long jobId) {
        requireExportJob(jobId);
        return reportExportJobLogMapper.selectList(
                new LambdaQueryWrapper<ReportExportJobLogEntity>()
                        .eq(ReportExportJobLogEntity::getTargetType, "report_export_job")
                        .eq(ReportExportJobLogEntity::getTargetId, jobId)
                        .orderByAsc(ReportExportJobLogEntity::getId)
        ).stream().map(log -> new ReportExportJobLogItemVo(
                log.getId(),
                log.getTargetId(),
                log.getOperationType(),
                log.getOperatorId(),
                log.getContentJson(),
                log.getCreatedAt()
        )).toList();
    }

    @Override
    public PageResponse<ReportExportJobLogItemVo> listExportJobLogs(ReportExportJobLogQueryDto queryDto) {
        ReportExportJobLogQueryDto actualQuery = queryDto == null
                ? new ReportExportJobLogQueryDto(null, null, null, null, 1, 10)
                : queryDto;
        if (actualQuery.jobId() == null) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        List<ReportExportJobLogItemVo> logs = listExportJobLogs(actualQuery.jobId()).stream()
                .filter(log -> isBlank(actualQuery.operationType()) || actualQuery.operationType().equalsIgnoreCase(log.operationType()))
                .filter(log -> actualQuery.createdAtFrom() == null || (log.createdAt() != null && !log.createdAt().isBefore(actualQuery.createdAtFrom())))
                .filter(log -> actualQuery.createdAtTo() == null || (log.createdAt() != null && !log.createdAt().isAfter(actualQuery.createdAtTo())))
                .toList();
        int pageNo = actualQuery.pageNo() == null || actualQuery.pageNo() < 1 ? 1 : actualQuery.pageNo();
        int pageSize = actualQuery.pageSize() == null || actualQuery.pageSize() < 1 ? 10 : actualQuery.pageSize();
        int fromIndex = Math.min((pageNo - 1) * pageSize, logs.size());
        int toIndex = Math.min(fromIndex + pageSize, logs.size());
        return new PageResponse<>(logs.size(), logs.subList(fromIndex, toIndex));
    }

    @Override
    public PageResponse<ReportExportJobListItemVo> listExportJobs(ReportExportJobQueryDto queryDto) {
        ReportExportJobQueryDto actualQuery = queryDto == null
                ? new ReportExportJobQueryDto(null, null, null, null, null, null, null, null, 1, 10)
                : queryDto;
        List<ReportExportJobEntity> jobs = reportExportJobMapper.selectList(
                new LambdaQueryWrapper<ReportExportJobEntity>()
                        .orderByDesc(ReportExportJobEntity::getId)
        );
        List<ReportExportJobListItemVo> filteredRecords = jobs.stream()
                .filter(job -> actualQuery.sessionId() == null || Objects.equals(actualQuery.sessionId(), job.getSessionId()))
                .filter(job -> isBlank(actualQuery.exportType()) || actualQuery.exportType().equalsIgnoreCase(job.getExportType()))
                .filter(job -> isBlank(actualQuery.jobStatus()) || actualQuery.jobStatus().equalsIgnoreCase(job.getJobStatus()))
                .filter(job -> actualQuery.createdBy() == null || Objects.equals(actualQuery.createdBy(), job.getCreatedBy()))
                .filter(job -> actualQuery.createdAtFrom() == null || (job.getCreatedAt() != null && !job.getCreatedAt().isBefore(actualQuery.createdAtFrom())))
                .filter(job -> actualQuery.createdAtTo() == null || (job.getCreatedAt() != null && !job.getCreatedAt().isAfter(actualQuery.createdAtTo())))
                .filter(job -> actualQuery.finishedAtFrom() == null || (job.getFinishedAt() != null && !job.getFinishedAt().isBefore(actualQuery.finishedAtFrom())))
                .filter(job -> actualQuery.finishedAtTo() == null || (job.getFinishedAt() != null && !job.getFinishedAt().isAfter(actualQuery.finishedAtTo())))
                .map(job -> new ReportExportJobListItemVo(
                        job.getId(),
                        job.getSessionId(),
                        job.getExportType(),
                        job.getJobStatus(),
                        job.getFileUrl(),
                        job.getCreatedBy(),
                        job.getCreatedAt(),
                        job.getFinishedAt()
                ))
                .toList();
        int pageNo = actualQuery.pageNo() == null || actualQuery.pageNo() < 1 ? 1 : actualQuery.pageNo();
        int pageSize = actualQuery.pageSize() == null || actualQuery.pageSize() < 1 ? 10 : actualQuery.pageSize();
        int fromIndex = Math.min((pageNo - 1) * pageSize, filteredRecords.size());
        int toIndex = Math.min(fromIndex + pageSize, filteredRecords.size());
        return new PageResponse<>(filteredRecords.size(), filteredRecords.subList(fromIndex, toIndex));
    }

    @Override
    public ReportExportJobSubmitVo retryExportJob(Long jobId) {
        ReportExportJobEntity sourceJob = requireExportJob(jobId);
        if (!"failed".equalsIgnoreCase(sourceJob.getJobStatus())) {
            throw new BizException(ErrorCodeEnum.REPORT_EXPORT_JOB_STATUS_INVALID);
        }
        ReportQueryDto queryDto = readFilterJson(sourceJob.getFilterJson());
        ReportExportJobEntity retryJob = new ReportExportJobEntity();
        retryJob.setSessionId(sourceJob.getSessionId());
        retryJob.setExportType(sourceJob.getExportType());
        retryJob.setFilterJson(sourceJob.getFilterJson());
        retryJob.setJobStatus("processing");
        retryJob.setCreatedBy(sourceJob.getCreatedBy() == null ? 0L : sourceJob.getCreatedBy());
        reportExportJobMapper.insert(retryJob);
        insertExportJobLog(sourceJob, "retry", "{\"newJobId\":" + retryJob.getId() + ",\"jobStatus\":\"processing\"}");
        reportExportExecutor.execute(() -> executeExportJob(retryJob.getId(), retryJob.getSessionId(), queryDto));
        return new ReportExportJobSubmitVo(retryJob.getId(), "processing");
    }

    @Override
    public ReportExportJobSubmitVo cancelExportJob(Long jobId) {
        ReportExportJobEntity job = requireExportJob(jobId);
        if (!"processing".equalsIgnoreCase(job.getJobStatus())) {
            throw new BizException(ErrorCodeEnum.REPORT_EXPORT_JOB_STATUS_INVALID);
        }
        job.setJobStatus("cancelled");
        job.setFinishedAt(LocalDateTime.now());
        reportExportJobMapper.updateById(job);
        insertExportJobLog(job, "cancel", "{\"jobStatus\":\"cancelled\"}");
        return new ReportExportJobSubmitVo(job.getId(), job.getJobStatus());
    }

    @Override
    public ReportExportJobBatchCancelResultVo batchCancelExportJobs(ReportExportJobBatchCancelDto cancelDto) {
        if (cancelDto == null || cancelDto.jobIds() == null || cancelDto.jobIds().isEmpty()) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        List<ReportExportJobBatchCancelResultVo.BatchCancelItemVo> items = new ArrayList<>();
        int cancelledCount = 0;
        for (Long jobId : cancelDto.jobIds().stream().filter(Objects::nonNull).distinct().toList()) {
            try {
                ReportExportJobSubmitVo result = cancelExportJob(jobId);
                items.add(new ReportExportJobBatchCancelResultVo.BatchCancelItemVo(
                        jobId,
                        true,
                        result.jobStatus(),
                        null
                ));
                cancelledCount++;
            } catch (BizException exception) {
                items.add(new ReportExportJobBatchCancelResultVo.BatchCancelItemVo(
                        jobId,
                        false,
                        null,
                        exception.getMessage()
                ));
            }
        }
        return new ReportExportJobBatchCancelResultVo(
                items.size(),
                cancelledCount,
                items.size() - cancelledCount,
                items
        );
    }

    @Override
    public ReportExportJobBatchRetryResultVo batchRetryExportJobs(ReportExportJobBatchRetryDto retryDto) {
        if (retryDto == null || retryDto.jobIds() == null || retryDto.jobIds().isEmpty()) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        List<ReportExportJobBatchRetryResultVo.BatchRetryItemVo> items = new ArrayList<>();
        int submittedCount = 0;
        for (Long jobId : retryDto.jobIds().stream().filter(Objects::nonNull).distinct().toList()) {
            try {
                ReportExportJobSubmitVo result = retryExportJob(jobId);
                items.add(new ReportExportJobBatchRetryResultVo.BatchRetryItemVo(
                        jobId,
                        result.jobId(),
                        true,
                        result.jobStatus(),
                        null
                ));
                submittedCount++;
            } catch (BizException exception) {
                items.add(new ReportExportJobBatchRetryResultVo.BatchRetryItemVo(
                        jobId,
                        null,
                        false,
                        null,
                        exception.getMessage()
                ));
            }
        }
        return new ReportExportJobBatchRetryResultVo(
                items.size(),
                submittedCount,
                items.size() - submittedCount,
                items
        );
    }

    private ReportQuestionStatVo buildQuestionStat(ExamPaperQuestionEntity question, List<AnswerItemEntity> items) {
        int total = items.size();
        int correctCount = (int) items.stream().filter(item -> item.getCorrectFlag() != null && item.getCorrectFlag() == 1).count();
        int wrongCount = (int) items.stream().filter(item -> item.getCorrectFlag() != null && item.getCorrectFlag() == 0).count();
        Map<String, Integer> optionDistribution = new LinkedHashMap<>();
        for (AnswerItemEntity item : items) {
            for (String option : readAnswerArray(item.getUserAnswer())) {
                optionDistribution.merge(option, 1, Integer::sum);
            }
        }
        double correctRate = total == 0 ? 0D : round((double) correctCount / total);
        double wrongRate = total == 0 ? 0D : round((double) wrongCount / total);
        return new ReportQuestionStatVo(question.getId(), question.getQuestionType(), correctRate, wrongRate, optionDistribution);
    }

    private ReportSubjectiveStatVo buildSubjectiveQuestionStat(ExamPaperQuestionEntity question, List<AnswerItemEntity> items) {
        List<Integer> reviewedScores = items.stream()
                .map(AnswerItemEntity::getManualScore)
                .filter(Objects::nonNull)
                .toList();
        int reviewedCount = reviewedScores.size();
        int pendingCount = Math.max(items.size() - reviewedCount, 0);
        int avgScore = reviewedScores.isEmpty() ? 0 : (int) reviewedScores.stream().mapToInt(Integer::intValue).average().orElse(0);
        int highestScore = reviewedScores.stream().max(Integer::compareTo).orElse(0);
        int lowestScore = reviewedScores.stream().min(Integer::compareTo).orElse(0);
        return new ReportSubjectiveStatVo(
                question.getId(),
                question.getQuestionType(),
                reviewedCount,
                pendingCount,
                avgScore,
                highestScore,
                lowestScore
        );
    }

    private List<AnswerSheetEntity> filterSheets(List<AnswerSheetEntity> sheets, ReportQueryDto queryDto, Set<Long> departmentUserIds) {
        if (sheets == null || sheets.isEmpty()) {
            return List.of();
        }
        LocalDateTime startTime = parseTime(queryDto == null ? null : queryDto.getStartTime());
        LocalDateTime endTime = parseTime(queryDto == null ? null : queryDto.getEndTime());
        String entryType = queryDto == null ? null : queryDto.getEntryType();
        return sheets.stream()
                .filter(sheet -> departmentUserIds == null || departmentUserIds.contains(sheet.getUserId()))
                .filter(sheet -> entryType == null || entryType.isBlank() || entryType.equalsIgnoreCase(sheet.getEntryType()))
                .filter(sheet -> startTime == null || (sheet.getSubmitTime() != null && !sheet.getSubmitTime().isBefore(startTime)))
                .filter(sheet -> endTime == null || (sheet.getSubmitTime() != null && !sheet.getSubmitTime().isAfter(endTime)))
                .toList();
    }

    private Set<Long> filterUserIdsByDepartment(Collection<Long> userIds, ReportQueryDto queryDto) {
        String departmentId = queryDto == null ? null : queryDto.getDepartmentId();
        if (departmentId == null || departmentId.isBlank()) {
            return null;
        }
        if (userIds == null || userIds.isEmpty()) {
            return Set.of();
        }
        List<FeishuUserEntity> users = userIds.isEmpty()
                ? List.of()
                : feishuUserMapper.selectBatchIds(new HashSet<>(userIds));
        return users.stream()
                .filter(user -> departmentId.equals(user.getPrimaryDepartmentId()))
                .map(FeishuUserEntity::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private ExamSessionEntity requireSession(Long sessionId) {
        ExamSessionEntity session = examSessionMapper.selectById(sessionId);
        if (session == null) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_NOT_FOUND);
        }
        return session;
    }

    private boolean isObjectiveQuestion(String questionType) {
        return "single".equalsIgnoreCase(questionType)
                || "multiple".equalsIgnoreCase(questionType)
                || "judge".equalsIgnoreCase(questionType);
    }

    private boolean isSubjectiveQuestion(String questionType) {
        return "subjective".equalsIgnoreCase(questionType)
                || "blank".equalsIgnoreCase(questionType);
    }

    private List<String> readAnswerArray(String userAnswer) {
        if (userAnswer == null || userAnswer.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(userAnswer, new TypeReference<List<String>>() {
            });
        } catch (Exception exception) {
            return List.of();
        }
    }

    private double round(double value) {
        return Math.round(value * 1000D) / 1000D;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private LocalDateTime parseTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value, REPORT_TIME_FORMATTER);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDateTime.parse(value, REPORT_TIME_FORMATTER_SECOND);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDateTime.parse(value, REPORT_TIME_FORMATTER_MINUTE);
        } catch (DateTimeParseException ignored) {
        }
        throw new BizException(ErrorCodeEnum.PARAM_INVALID);
    }

    private String writeFilterJson(ReportQueryDto queryDto) {
        try {
            return objectMapper.writeValueAsString(queryDto == null ? new ReportQueryDto() : queryDto);
        } catch (Exception exception) {
            return "{}";
        }
    }

    private ReportQueryDto readFilterJson(String filterJson) {
        try {
            return objectMapper.readValue(
                    isBlank(filterJson) ? "{}" : filterJson,
                    ReportQueryDto.class
            );
        } catch (Exception exception) {
            return new ReportQueryDto();
        }
    }

    private int actualPageNo(ReportQueryDto queryDto) {
        return queryDto == null || queryDto.getPageNo() == null || queryDto.getPageNo() < 1 ? 1 : queryDto.getPageNo();
    }

    private int actualPageSize(ReportQueryDto queryDto) {
        return queryDto == null || queryDto.getPageSize() == null || queryDto.getPageSize() < 1 ? 10 : queryDto.getPageSize();
    }

    private ReportQueryDto withoutPagination(ReportQueryDto queryDto) {
        ReportQueryDto actual = queryDto == null ? new ReportQueryDto() : queryDto;
        ReportQueryDto copy = new ReportQueryDto();
        copy.setDepartmentId(actual.getDepartmentId());
        copy.setEntryType(actual.getEntryType());
        copy.setStartTime(actual.getStartTime());
        copy.setEndTime(actual.getEndTime());
        return copy;
    }

    private <T> PageResponse<T> paginate(int pageNo, int pageSize, List<T> records) {
        int safePageNo = pageNo < 1 ? 1 : pageNo;
        int safePageSize = pageSize < 1 ? 10 : pageSize;
        int fromIndex = Math.min((safePageNo - 1) * safePageSize, records.size());
        int toIndex = Math.min(fromIndex + safePageSize, records.size());
        return new PageResponse<>(records.size(), records.subList(fromIndex, toIndex));
    }

    private void executeExportJob(Long jobId, Long sessionId, ReportQueryDto queryDto) {
        ReportExportJobEntity job = reportExportJobMapper.selectById(jobId);
        if (job == null) {
            return;
        }
        try {
            ReportExportResultVo exportResult = export(sessionId, queryDto == null ? new ReportQueryDto() : queryDto);
            ReportExportJobEntity latestJob = reportExportJobMapper.selectById(jobId);
            if (latestJob == null || !"processing".equalsIgnoreCase(latestJob.getJobStatus())) {
                return;
            }
            job.setFileUrl(exportResult.filePath());
            job.setJobStatus(exportResult.success() ? "finished" : "failed");
            job.setFinishedAt(LocalDateTime.now());
            reportExportJobMapper.updateById(job);
        } catch (Exception exception) {
            ReportExportJobEntity latestJob = reportExportJobMapper.selectById(jobId);
            if (latestJob == null || !"processing".equalsIgnoreCase(latestJob.getJobStatus())) {
                return;
            }
            job.setJobStatus("failed");
            job.setFinishedAt(LocalDateTime.now());
            reportExportJobMapper.updateById(job);
        }
    }

    private ReportExportJobEntity requireExportJob(Long jobId) {
        ReportExportJobEntity job = reportExportJobMapper.selectById(jobId);
        if (job == null) {
            throw new BizException(ErrorCodeEnum.REPORT_EXPORT_JOB_NOT_FOUND);
        }
        return job;
    }

    private void insertExportJobLog(ReportExportJobEntity job, String operationType, String contentJson) {
        ReportExportJobLogEntity log = new ReportExportJobLogEntity();
        log.setSessionId(job.getSessionId());
        log.setPaperId(null);
        log.setOperatorId(job.getCreatedBy());
        log.setOperationType(operationType);
        log.setTargetType("report_export_job");
        log.setTargetId(job.getId());
        log.setContentJson(contentJson);
        reportExportJobLogMapper.insert(log);
    }

    private void writeSummarySheet(XSSFWorkbook workbook, ReportSummaryVo summary) {
        var sheet = workbook.createSheet("汇总报表");
        var header = sheet.createRow(0);
        header.createCell(0).setCellValue("场次ID");
        header.createCell(1).setCellValue("试卷名称");
        header.createCell(2).setCellValue("接收人数");
        header.createCell(3).setCellValue("提交人数");
        header.createCell(4).setCellValue("及格人数");
        header.createCell(5).setCellValue("不及格人数");
        header.createCell(6).setCellValue("最高分");
        header.createCell(7).setCellValue("最低分");
        header.createCell(8).setCellValue("平均分");

        var row = sheet.createRow(1);
        row.createCell(0).setCellValue(summary.sessionId() == null ? 0 : summary.sessionId());
        row.createCell(1).setCellValue(summary.paperName() == null ? "" : summary.paperName());
        row.createCell(2).setCellValue(summary.receiverCount() == null ? 0 : summary.receiverCount());
        row.createCell(3).setCellValue(summary.submittedCount() == null ? 0 : summary.submittedCount());
        row.createCell(4).setCellValue(summary.passCount() == null ? 0 : summary.passCount());
        row.createCell(5).setCellValue(summary.failCount() == null ? 0 : summary.failCount());
        row.createCell(6).setCellValue(summary.highestScore() == null ? 0 : summary.highestScore());
        row.createCell(7).setCellValue(summary.lowestScore() == null ? 0 : summary.lowestScore());
        row.createCell(8).setCellValue(summary.avgScore() == null ? 0 : summary.avgScore());
    }

    private void writeQuestionStatSheet(XSSFWorkbook workbook, List<ReportQuestionStatVo> questionStats) {
        var sheet = workbook.createSheet("客观题统计");
        var header = sheet.createRow(0);
        header.createCell(0).setCellValue("题目ID");
        header.createCell(1).setCellValue("题型");
        header.createCell(2).setCellValue("正确率");
        header.createCell(3).setCellValue("错误率");
        header.createCell(4).setCellValue("选项分布");

        for (int i = 0; i < questionStats.size(); i++) {
            ReportQuestionStatVo item = questionStats.get(i);
            var row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(item.paperQuestionId() == null ? 0 : item.paperQuestionId());
            row.createCell(1).setCellValue(item.questionType() == null ? "" : item.questionType());
            row.createCell(2).setCellValue(item.correctRate() == null ? 0D : item.correctRate());
            row.createCell(3).setCellValue(item.wrongRate() == null ? 0D : item.wrongRate());
            row.createCell(4).setCellValue(item.optionDistribution() == null ? "" : item.optionDistribution().toString());
        }
    }

    private void writeSubjectiveQuestionStatSheet(XSSFWorkbook workbook, List<ReportSubjectiveStatVo> questionStats) {
        var sheet = workbook.createSheet("主观题统计");
        var header = sheet.createRow(0);
        header.createCell(0).setCellValue("题目ID");
        header.createCell(1).setCellValue("题型");
        header.createCell(2).setCellValue("已评分数");
        header.createCell(3).setCellValue("待评分数");
        header.createCell(4).setCellValue("平均分");
        header.createCell(5).setCellValue("最高分");
        header.createCell(6).setCellValue("最低分");

        for (int i = 0; i < questionStats.size(); i++) {
            ReportSubjectiveStatVo item = questionStats.get(i);
            var row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(item.paperQuestionId() == null ? 0 : item.paperQuestionId());
            row.createCell(1).setCellValue(item.questionType() == null ? "" : item.questionType());
            row.createCell(2).setCellValue(item.reviewedCount() == null ? 0 : item.reviewedCount());
            row.createCell(3).setCellValue(item.pendingCount() == null ? 0 : item.pendingCount());
            row.createCell(4).setCellValue(item.avgScore() == null ? 0 : item.avgScore());
            row.createCell(5).setCellValue(item.highestScore() == null ? 0 : item.highestScore());
            row.createCell(6).setCellValue(item.lowestScore() == null ? 0 : item.lowestScore());
        }
    }
}
