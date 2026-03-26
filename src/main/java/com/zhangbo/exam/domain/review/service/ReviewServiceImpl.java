package com.zhangbo.exam.domain.review.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhangbo.exam.admin.dto.ReviewEffectiveDto;
import com.zhangbo.exam.admin.dto.ReviewHistoryQueryDto;
import com.zhangbo.exam.admin.dto.ReviewQuestionQueryDto;
import com.zhangbo.exam.admin.dto.ReviewQueryDto;
import com.zhangbo.exam.admin.dto.ReviewReopenDto;
import com.zhangbo.exam.admin.vo.ReviewDetailVo;
import com.zhangbo.exam.admin.vo.ReviewEffectiveResultVo;
import com.zhangbo.exam.admin.vo.ReviewHistoryItemVo;
import com.zhangbo.exam.admin.vo.ReviewListItemVo;
import com.zhangbo.exam.admin.vo.ReviewQuestionDetailVo;
import com.zhangbo.exam.admin.vo.ReviewReopenResultVo;
import com.zhangbo.exam.admin.dto.ReviewScoreDto;
import com.zhangbo.exam.admin.vo.ReviewScoreResultVo;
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
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.review.entity.SubjectiveScoreRecordEntity;
import com.zhangbo.exam.domain.review.mapper.SubjectiveScoreRecordMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final AnswerItemMapper answerItemMapper;
    private final AnswerSheetMapper answerSheetMapper;
    private final SubjectiveScoreRecordMapper subjectiveScoreRecordMapper;
    private final ExamPaperQuestionMapper examPaperQuestionMapper;
    private final ExamPaperMapper examPaperMapper;
    private final FeishuUserMapper feishuUserMapper;
    private final ReportExportJobLogMapper reportExportJobLogMapper;

    public ReviewServiceImpl(AnswerItemMapper answerItemMapper,
                             AnswerSheetMapper answerSheetMapper,
                             SubjectiveScoreRecordMapper subjectiveScoreRecordMapper,
                             ExamPaperQuestionMapper examPaperQuestionMapper,
                             ExamPaperMapper examPaperMapper,
                             FeishuUserMapper feishuUserMapper,
                             ReportExportJobLogMapper reportExportJobLogMapper) {
        this.answerItemMapper = answerItemMapper;
        this.answerSheetMapper = answerSheetMapper;
        this.subjectiveScoreRecordMapper = subjectiveScoreRecordMapper;
        this.examPaperQuestionMapper = examPaperQuestionMapper;
        this.examPaperMapper = examPaperMapper;
        this.feishuUserMapper = feishuUserMapper;
        this.reportExportJobLogMapper = reportExportJobLogMapper;
    }

    @Override
    public ReviewDetailVo detail(Long sheetId) {
        AnswerSheetEntity sheet = requireAnswerSheet(sheetId);
        FeishuUserEntity user = feishuUserMapper.selectById(sheet.getUserId());
        List<ReviewQuestionDetailVo> questions = loadManualQuestionDetails(sheetId);

        return new ReviewDetailVo(
                sheet.getId(),
                sheet.getUserId(),
                user == null ? null : user.getName(),
                user == null ? null : user.getEmployeeNo(),
                user == null ? null : user.getPrimaryDepartmentName(),
                sheet.getFinalScore(),
                sheet.getSheetStatus(),
                questions
        );
    }

    @Override
    public PageResponse<ReviewQuestionDetailVo> questionPage(ReviewQuestionQueryDto reviewQuestionQueryDto) {
        requireAnswerSheet(reviewQuestionQueryDto.sheetId());
        List<ReviewQuestionDetailVo> questions = loadManualQuestionDetails(reviewQuestionQueryDto.sheetId());
        int pageNo = reviewQuestionQueryDto.pageNo() == null || reviewQuestionQueryDto.pageNo() < 1 ? 1 : reviewQuestionQueryDto.pageNo();
        int pageSize = reviewQuestionQueryDto.pageSize() == null || reviewQuestionQueryDto.pageSize() < 1 ? 20 : reviewQuestionQueryDto.pageSize();
        int fromIndex = Math.min((pageNo - 1) * pageSize, questions.size());
        int toIndex = Math.min(fromIndex + pageSize, questions.size());
        return new PageResponse<>(questions.size(), questions.subList(fromIndex, toIndex));
    }

    @Override
    public ReviewReopenResultVo reopen(ReviewReopenDto reviewReopenDto) {
        AnswerItemEntity answerItem = requireAnswerItem(reviewReopenDto.answerItemId());
        if (!isManualQuestion(answerItem.getQuestionType())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        List<SubjectiveScoreRecordEntity> records = subjectiveScoreRecordMapper.selectList(
                new LambdaQueryWrapper<SubjectiveScoreRecordEntity>()
                        .eq(SubjectiveScoreRecordEntity::getAnswerItemId, answerItem.getId())
                        .orderByDesc(SubjectiveScoreRecordEntity::getReviewRound)
                        .orderByDesc(SubjectiveScoreRecordEntity::getId)
        );
        int nextReviewRound = records.stream()
                .map(SubjectiveScoreRecordEntity::getReviewRound)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0) + 1;

        clearEffectiveScores(answerItem.getId());
        answerItem.setManualScore(0);
        answerItem.setFinalScore(safe(answerItem.getAutoScore()));
        answerItemMapper.updateById(answerItem);

        AnswerSheetEntity sheet = requireAnswerSheet(answerItem.getSheetId());
        SheetReviewSummary summary = recalculateSheet(sheet);
        insertReviewOperationLog(answerItem.getId(), "reopen_review",
                "{\"reason\":\"" + safeJson(reviewReopenDto.reason()) + "\",\"nextReviewRound\":" + nextReviewRound + "}");
        return new ReviewReopenResultVo(
                answerItem.getId(),
                nextReviewRound,
                summary.sheetStatus(),
                summary.reviewPending()
        );
    }

    private List<ReviewQuestionDetailVo> loadManualQuestionDetails(Long sheetId) {
        List<AnswerItemEntity> manualItems = answerItemMapper.selectList(new LambdaQueryWrapper<AnswerItemEntity>()
                        .eq(AnswerItemEntity::getSheetId, sheetId)
                        .orderByAsc(AnswerItemEntity::getQuestionSortNo)
                        .orderByAsc(AnswerItemEntity::getId))
                .stream()
                .filter(item -> isManualQuestion(item.getQuestionType()))
                .toList();

        List<Long> paperQuestionIds = manualItems.stream()
                .map(AnswerItemEntity::getPaperQuestionId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, ExamPaperQuestionEntity> questionMap = paperQuestionIds.isEmpty()
                ? Map.of()
                : examPaperQuestionMapper.selectBatchIds(paperQuestionIds)
                        .stream()
                        .collect(Collectors.toMap(ExamPaperQuestionEntity::getId, Function.identity()));
        List<SubjectiveScoreRecordEntity> scoreRecords = manualItems.isEmpty()
                ? List.of()
                : subjectiveScoreRecordMapper.selectList(new LambdaQueryWrapper<SubjectiveScoreRecordEntity>()
                                .in(SubjectiveScoreRecordEntity::getAnswerItemId, manualItems.stream().map(AnswerItemEntity::getId).toList())
                                .orderByDesc(SubjectiveScoreRecordEntity::getScoredAt)
                                .orderByDesc(SubjectiveScoreRecordEntity::getId));
        Map<Long, SubjectiveScoreRecordEntity> effectiveRecordMap = scoreRecords.stream()
                .filter(record -> Objects.equals(record.getEffectiveFlag(), 1))
                .collect(Collectors.toMap(
                        SubjectiveScoreRecordEntity::getAnswerItemId,
                        Function.identity(),
                        (left, right) -> right
                ));
        Map<Long, List<SubjectiveScoreRecordEntity>> historyMap = scoreRecords.stream()
                .collect(Collectors.groupingBy(SubjectiveScoreRecordEntity::getAnswerItemId));

        return manualItems.stream()
                .map(item -> {
                    ExamPaperQuestionEntity question = questionMap.get(item.getPaperQuestionId());
                    List<SubjectiveScoreRecordEntity> histories = historyMap.getOrDefault(item.getId(), List.of());
                    SubjectiveScoreRecordEntity latestRecord = histories.stream()
                            .max(Comparator
                                    .comparing(SubjectiveScoreRecordEntity::getScoredAt,
                                            Comparator.nullsLast(Comparator.naturalOrder()))
                                    .thenComparing(SubjectiveScoreRecordEntity::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                            .orElse(null);
                    int currentReviewRound = histories.stream()
                            .map(SubjectiveScoreRecordEntity::getReviewRound)
                            .filter(Objects::nonNull)
                            .max(Integer::compareTo)
                            .orElse(0);
                    return new ReviewQuestionDetailVo(
                            item.getId(),
                            item.getPaperQuestionId(),
                            item.getQuestionType(),
                            item.getQuestionSortNo(),
                            question == null ? null : question.getStemSnapshot(),
                            item.getUserAnswer(),
                            item.getManualScore(),
                            item.getFinalScore(),
                            !effectiveRecordMap.containsKey(item.getId()),
                            latestRecord == null ? null : latestRecord.getCommentText(),
                            currentReviewRound,
                            histories.size()
                    );
                })
                .toList();
    }

    @Override
    public PageResponse<ReviewListItemVo> list(ReviewQueryDto reviewQueryDto) {
        List<AnswerSheetEntity> sheets = answerSheetMapper.selectList(new LambdaQueryWrapper<AnswerSheetEntity>()
                .eq(AnswerSheetEntity::getSessionId, reviewQueryDto.sessionId())
                .orderByDesc(AnswerSheetEntity::getId));
        if (sheets == null || sheets.isEmpty()) {
            return new PageResponse<>(0, List.of());
        }

        List<Long> sheetIds = sheets.stream().map(AnswerSheetEntity::getId).toList();
        List<AnswerItemEntity> answerItems = answerItemMapper.selectList(new LambdaQueryWrapper<AnswerItemEntity>()
                .in(AnswerItemEntity::getSheetId, sheetIds));
        List<AnswerItemEntity> manualItems = answerItems.stream()
                .filter(item -> isManualQuestion(item.getQuestionType()))
                .toList();
        if (manualItems.isEmpty()) {
            return new PageResponse<>(0, List.of());
        }

        Map<Long, List<AnswerItemEntity>> manualItemsBySheetId = manualItems.stream()
                .collect(Collectors.groupingBy(AnswerItemEntity::getSheetId));
        List<Long> manualItemIds = manualItems.stream().map(AnswerItemEntity::getId).toList();
        Map<Long, Long> effectiveRecordItemIds = subjectiveScoreRecordMapper.selectList(new LambdaQueryWrapper<SubjectiveScoreRecordEntity>()
                        .in(SubjectiveScoreRecordEntity::getAnswerItemId, manualItemIds)
                        .eq(SubjectiveScoreRecordEntity::getEffectiveFlag, 1))
                .stream()
                .collect(Collectors.toMap(
                        SubjectiveScoreRecordEntity::getAnswerItemId,
                        SubjectiveScoreRecordEntity::getAnswerItemId,
                        (left, right) -> right
                ));
        List<Long> userIds = sheets.stream()
                .map(AnswerSheetEntity::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, FeishuUserEntity> userMap = userIds.isEmpty()
                ? Map.of()
                : feishuUserMapper.selectBatchIds(userIds)
                .stream()
                .collect(Collectors.toMap(FeishuUserEntity::getId, Function.identity()));

        List<ReviewListItemVo> allRecords = sheets.stream()
                .filter(sheet -> manualItemsBySheetId.containsKey(sheet.getId()))
                .map(sheet -> {
                    List<AnswerItemEntity> sheetManualItems = manualItemsBySheetId.get(sheet.getId());
                    int pendingCount = (int) sheetManualItems.stream()
                            .filter(item -> !effectiveRecordItemIds.containsKey(item.getId()))
                            .count();
                    FeishuUserEntity user = userMap.get(sheet.getUserId());
                    return new ReviewListItemVo(
                            sheet.getId(),
                            sheet.getUserId(),
                            user == null ? null : user.getName(),
                            user == null ? null : user.getEmployeeNo(),
                            user == null ? null : user.getPrimaryDepartmentName(),
                            pendingCount,
                            sheet.getFinalScore(),
                            sheet.getSheetStatus(),
                            sheet.getEntryType()
                    );
                })
                .filter(item -> filterByEntryType(item, reviewQueryDto.entryType()))
                .filter(item -> filterByReviewStatus(item, reviewQueryDto.reviewStatus()))
                .filter(item -> filterByKeyword(item, reviewQueryDto.keyword()))
                .sorted(Comparator.comparing(ReviewListItemVo::sheetId).reversed())
                .toList();

        int pageNo = reviewQueryDto.pageNo() == null || reviewQueryDto.pageNo() < 1 ? 1 : reviewQueryDto.pageNo();
        int pageSize = reviewQueryDto.pageSize() == null || reviewQueryDto.pageSize() < 1 ? 20 : reviewQueryDto.pageSize();
        int fromIndex = Math.min((pageNo - 1) * pageSize, allRecords.size());
        int toIndex = Math.min(fromIndex + pageSize, allRecords.size());
        return new PageResponse<>(allRecords.size(), allRecords.subList(fromIndex, toIndex));
    }

    @Override
    public PageResponse<ReviewHistoryItemVo> history(ReviewHistoryQueryDto reviewHistoryQueryDto) {
        List<SubjectiveScoreRecordEntity> records = subjectiveScoreRecordMapper.selectList(
                new LambdaQueryWrapper<SubjectiveScoreRecordEntity>()
                        .eq(SubjectiveScoreRecordEntity::getAnswerItemId, reviewHistoryQueryDto.answerItemId())
                        .orderByDesc(SubjectiveScoreRecordEntity::getScoredAt)
                        .orderByDesc(SubjectiveScoreRecordEntity::getId)
        );
        if (records == null || records.isEmpty()) {
            return new PageResponse<>(0, List.of());
        }
        List<Long> reviewerIds = records.stream()
                .map(SubjectiveScoreRecordEntity::getReviewerId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, FeishuUserEntity> reviewerMap = reviewerIds.isEmpty()
                ? Map.of()
                : feishuUserMapper.selectBatchIds(reviewerIds)
                .stream()
                .collect(Collectors.toMap(FeishuUserEntity::getId, Function.identity()));
        List<ReviewHistoryItemVo> allRecords = records.stream()
                .sorted(Comparator
                        .comparing(SubjectiveScoreRecordEntity::getScoredAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(SubjectiveScoreRecordEntity::getId, Comparator.nullsLast(Comparator.naturalOrder()))
                        .reversed())
                .map(record -> {
                    FeishuUserEntity reviewer = reviewerMap.get(record.getReviewerId());
                    return new ReviewHistoryItemVo(
                            record.getId(),
                            record.getReviewerId(),
                            reviewer == null ? null : reviewer.getName(),
                            record.getScore(),
                            record.getCommentText(),
                            record.getReviewRound(),
                            record.getEffectiveFlag() != null && record.getEffectiveFlag() == 1,
                            record.getScoredAt() == null ? null : record.getScoredAt().toString()
                    );
                })
                .toList();
        int pageNo = reviewHistoryQueryDto.pageNo() == null || reviewHistoryQueryDto.pageNo() < 1 ? 1 : reviewHistoryQueryDto.pageNo();
        int pageSize = reviewHistoryQueryDto.pageSize() == null || reviewHistoryQueryDto.pageSize() < 1 ? 10 : reviewHistoryQueryDto.pageSize();
        int fromIndex = Math.min((pageNo - 1) * pageSize, allRecords.size());
        int toIndex = Math.min(fromIndex + pageSize, allRecords.size());
        return new PageResponse<>(allRecords.size(), allRecords.subList(fromIndex, toIndex));
    }

    @Override
    public ReviewEffectiveResultVo switchEffective(ReviewEffectiveDto reviewEffectiveDto) {
        SubjectiveScoreRecordEntity targetRecord = subjectiveScoreRecordMapper.selectById(reviewEffectiveDto.scoreRecordId());
        if (targetRecord == null) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        clearEffectiveScores(targetRecord.getAnswerItemId());
        targetRecord.setEffectiveFlag(1);
        subjectiveScoreRecordMapper.updateById(targetRecord);

        AnswerItemEntity answerItem = requireAnswerItem(targetRecord.getAnswerItemId());
        answerItem.setManualScore(targetRecord.getScore());
        answerItem.setFinalScore(safe(answerItem.getAutoScore()) + safe(targetRecord.getScore()));
        answerItemMapper.updateById(answerItem);

        AnswerSheetEntity sheet = requireAnswerSheet(answerItem.getSheetId());
        SheetReviewSummary summary = recalculateSheet(sheet);
        insertReviewOperationLog(answerItem.getId(), "switch_effective",
                "{\"scoreRecordId\":" + targetRecord.getId() + ",\"effectiveScore\":" + summary.currentEffectiveScore(answerItem.getId()) + "}");
        return new ReviewEffectiveResultVo(
                targetRecord.getId(),
                answerItem.getId(),
                summary.currentEffectiveScore(answerItem.getId()),
                summary.sheetStatus(),
                summary.reviewPending()
        );
    }

    @Override
    public ReviewScoreResultVo score(ReviewScoreDto reviewScoreDto) {
        AnswerItemEntity answerItem = requireAnswerItem(reviewScoreDto.answerItemId());
        if (!isManualQuestion(answerItem.getQuestionType())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        ExamPaperQuestionEntity question = examPaperQuestionMapper.selectById(answerItem.getPaperQuestionId());
        validateScore(reviewScoreDto.score(), question);

        if (Boolean.TRUE.equals(reviewScoreDto.effectiveFlag())) {
            clearEffectiveScores(answerItem.getId());
        }

        SubjectiveScoreRecordEntity scoreRecord = new SubjectiveScoreRecordEntity();
        scoreRecord.setAnswerItemId(answerItem.getId());
        scoreRecord.setReviewerId(reviewScoreDto.reviewerId());
        scoreRecord.setScore(reviewScoreDto.score());
        scoreRecord.setCommentText(reviewScoreDto.commentText());
        scoreRecord.setReviewRound(reviewScoreDto.reviewRound() == null ? 1 : reviewScoreDto.reviewRound());
        scoreRecord.setEffectiveFlag(Boolean.TRUE.equals(reviewScoreDto.effectiveFlag()) ? 1 : 0);
        scoreRecord.setScoredAt(LocalDateTime.now());
        subjectiveScoreRecordMapper.insert(scoreRecord);

        if (Boolean.TRUE.equals(reviewScoreDto.effectiveFlag())) {
            answerItem.setManualScore(reviewScoreDto.score());
            answerItem.setFinalScore(safe(answerItem.getAutoScore()) + safe(reviewScoreDto.score()));
            answerItemMapper.updateById(answerItem);
        }

        AnswerSheetEntity sheet = requireAnswerSheet(answerItem.getSheetId());
        SheetReviewSummary summary = recalculateSheet(sheet);
        insertReviewOperationLog(answerItem.getId(), "score",
                "{\"scoreRecordId\":" + scoreRecord.getId() + ",\"effectiveFlag\":" + (Boolean.TRUE.equals(reviewScoreDto.effectiveFlag()) ? 1 : 0) + "}");
        return new ReviewScoreResultVo(
                answerItem.getId(),
                scoreRecord.getId(),
                summary.currentEffectiveScore(answerItem.getId()),
                summary.sheetStatus(),
                summary.reviewPending()
        );
    }

    private SheetReviewSummary recalculateSheet(AnswerSheetEntity sheet) {
        List<AnswerItemEntity> answerItems = answerItemMapper.selectList(new LambdaQueryWrapper<AnswerItemEntity>()
                .eq(AnswerItemEntity::getSheetId, sheet.getId()));
        List<AnswerItemEntity> manualItems = answerItems.stream()
                .filter(item -> isManualQuestion(item.getQuestionType()))
                .toList();
        List<Long> manualItemIds = manualItems.stream().map(AnswerItemEntity::getId).toList();
        Map<Long, SubjectiveScoreRecordEntity> effectiveRecordMap = manualItemIds.isEmpty()
                ? Map.of()
                : subjectiveScoreRecordMapper.selectList(new LambdaQueryWrapper<SubjectiveScoreRecordEntity>()
                .in(SubjectiveScoreRecordEntity::getAnswerItemId, manualItemIds)
                .eq(SubjectiveScoreRecordEntity::getEffectiveFlag, 1))
                .stream()
                .collect(Collectors.toMap(
                        SubjectiveScoreRecordEntity::getAnswerItemId,
                        Function.identity(),
                        (left, right) -> right
                ));

        for (AnswerItemEntity manualItem : manualItems) {
            SubjectiveScoreRecordEntity effectiveRecord = effectiveRecordMap.get(manualItem.getId());
            if (effectiveRecord != null) {
                manualItem.setManualScore(effectiveRecord.getScore());
                manualItem.setFinalScore(safe(manualItem.getAutoScore()) + safe(effectiveRecord.getScore()));
                answerItemMapper.updateById(manualItem);
            }
        }

        boolean reviewPending = manualItems.stream()
                .anyMatch(item -> !effectiveRecordMap.containsKey(item.getId()));
        int subjectiveScore = manualItems.stream()
                .map(AnswerItemEntity::getId)
                .map(effectiveRecordMap::get)
                .filter(Objects::nonNull)
                .map(SubjectiveScoreRecordEntity::getScore)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();

        sheet.setSubjectiveScore(subjectiveScore);
        sheet.setFinalScore(safe(sheet.getObjectiveScore()) + subjectiveScore);
        sheet.setSheetStatus(reviewPending ? "reviewing" : "finished");
        ExamPaperEntity paper = examPaperMapper.selectById(sheet.getPaperId());
        if (paper != null && paper.getPassScore() != null) {
            sheet.setPassFlag(sheet.getFinalScore() >= paper.getPassScore() ? 1 : 0);
        }
        answerSheetMapper.updateById(sheet);
        return new SheetReviewSummary(
                reviewPending,
                sheet.getSheetStatus(),
                effectiveRecordMap.entrySet().stream()
                        .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().getScore()))
        );
    }

    private void clearEffectiveScores(Long answerItemId) {
        List<SubjectiveScoreRecordEntity> effectiveRecords = subjectiveScoreRecordMapper.selectList(
                new LambdaQueryWrapper<SubjectiveScoreRecordEntity>()
                        .eq(SubjectiveScoreRecordEntity::getAnswerItemId, answerItemId)
                        .eq(SubjectiveScoreRecordEntity::getEffectiveFlag, 1)
        );
        for (SubjectiveScoreRecordEntity effectiveRecord : effectiveRecords) {
            effectiveRecord.setEffectiveFlag(0);
            subjectiveScoreRecordMapper.updateById(effectiveRecord);
        }
    }

    private void validateScore(Integer score, ExamPaperQuestionEntity question) {
        if (score == null || score < 0) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        if (question != null && question.getScoreSnapshot() != null && score > question.getScoreSnapshot()) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
    }

    private AnswerItemEntity requireAnswerItem(Long answerItemId) {
        AnswerItemEntity answerItem = answerItemMapper.selectById(answerItemId);
        if (answerItem == null) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        return answerItem;
    }

    private AnswerSheetEntity requireAnswerSheet(Long sheetId) {
        AnswerSheetEntity sheet = answerSheetMapper.selectById(sheetId);
        if (sheet == null) {
            throw new BizException(ErrorCodeEnum.ANSWER_SHEET_NOT_FOUND);
        }
        return sheet;
    }

    private void insertReviewOperationLog(Long answerItemId, String operationType, String contentJson) {
        ReportExportJobLogEntity log = new ReportExportJobLogEntity();
        log.setSessionId(null);
        log.setPaperId(null);
        log.setOperatorId(null);
        log.setOperationType(operationType);
        log.setTargetType("review");
        log.setTargetId(answerItemId);
        log.setContentJson(contentJson);
        reportExportJobLogMapper.insert(log);
    }

    private boolean isManualQuestion(String questionType) {
        return "subjective".equalsIgnoreCase(questionType) || "blank".equalsIgnoreCase(questionType);
    }

    private int safe(Integer value) {
        return value == null ? 0 : value;
    }

    private String safeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private boolean filterByReviewStatus(ReviewListItemVo item, String reviewStatus) {
        if (!StringUtils.hasText(reviewStatus)) {
            return true;
        }
        if ("pending".equalsIgnoreCase(reviewStatus)) {
            return item.pendingCount() != null && item.pendingCount() > 0;
        }
        if ("finished".equalsIgnoreCase(reviewStatus)) {
            return item.pendingCount() != null && item.pendingCount() == 0;
        }
        return true;
    }

    private boolean filterByKeyword(ReviewListItemVo item, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return true;
        }
        return StringUtils.hasText(item.userName()) && item.userName().contains(keyword)
                || StringUtils.hasText(item.employeeNo()) && item.employeeNo().contains(keyword);
    }

    private boolean filterByEntryType(ReviewListItemVo item, String entryType) {
        if (!StringUtils.hasText(entryType)) {
            return true;
        }
        return StringUtils.hasText(item.entryType()) && item.entryType().equalsIgnoreCase(entryType);
    }

    private record SheetReviewSummary(boolean reviewPending, String sheetStatus, Map<Long, Integer> effectiveScoreMap) {
        private Integer currentEffectiveScore(Long answerItemId) {
            return effectiveScoreMap.get(answerItemId);
        }
    }
}
