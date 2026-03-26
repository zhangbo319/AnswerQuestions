package com.zhangbo.exam.domain.paper.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhangbo.exam.admin.dto.PaperCopyVersionDto;
import com.zhangbo.exam.admin.dto.PaperPublishHistoryQueryDto;
import com.zhangbo.exam.admin.dto.PaperQueryDto;
import com.zhangbo.exam.admin.dto.PaperPublishCheckDto;
import com.zhangbo.exam.admin.dto.PaperPublishDto;
import com.zhangbo.exam.admin.dto.PaperRandomRuleSaveDto;
import com.zhangbo.exam.admin.dto.PaperQuestionOptionSaveDto;
import com.zhangbo.exam.admin.dto.PaperQuestionQueryDto;
import com.zhangbo.exam.admin.dto.PaperQuestionSaveDto;
import com.zhangbo.exam.admin.dto.PaperRuleQueryDto;
import com.zhangbo.exam.admin.dto.PaperSaveDto;
import com.zhangbo.exam.admin.vo.PaperCopyVersionResultVo;
import com.zhangbo.exam.admin.vo.PaperDetailVo;
import com.zhangbo.exam.admin.vo.PaperListItemVo;
import com.zhangbo.exam.admin.vo.PaperPublishCheckVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryCompareVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryDetailVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryQuestionDiffVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryQuestionOptionDiffVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryListItemVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryRuleCompareVo;
import com.zhangbo.exam.admin.vo.PaperPublishResultVo;
import com.zhangbo.exam.admin.vo.PaperQuestionItemVo;
import com.zhangbo.exam.admin.vo.PaperQuestionOptionVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleItemVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleQuestionHitVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleResultVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleSummaryVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
import com.zhangbo.exam.domain.paper.entity.ExamPaperEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperPublishHistoryEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperRuleEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperQuestionEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperQuestionOptionEntity;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperPublishHistoryMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperRuleMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionOptionMapper;
import com.zhangbo.exam.domain.question.entity.QuestionItemEntity;
import com.zhangbo.exam.domain.question.entity.QuestionOptionEntity;
import com.zhangbo.exam.domain.question.mapper.QuestionItemMapper;
import com.zhangbo.exam.domain.question.mapper.QuestionOptionMapper;
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PaperServiceImpl implements PaperService {

    private final ExamPaperMapper examPaperMapper;
    private final ExamPaperRuleMapper examPaperRuleMapper;
    private final ExamPaperPublishHistoryMapper examPaperPublishHistoryMapper;
    private final ExamPaperQuestionMapper examPaperQuestionMapper;
    private final ExamPaperQuestionOptionMapper examPaperQuestionOptionMapper;
    private final QuestionItemMapper questionItemMapper;
    private final QuestionOptionMapper questionOptionMapper;
    private final ReportExportJobLogMapper reportExportJobLogMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PaperServiceImpl(ExamPaperMapper examPaperMapper,
                            ExamPaperRuleMapper examPaperRuleMapper,
                            ExamPaperPublishHistoryMapper examPaperPublishHistoryMapper,
                            ExamPaperQuestionMapper examPaperQuestionMapper,
                            ExamPaperQuestionOptionMapper examPaperQuestionOptionMapper,
                            QuestionItemMapper questionItemMapper,
                            QuestionOptionMapper questionOptionMapper,
                            ReportExportJobLogMapper reportExportJobLogMapper) {
        this.examPaperMapper = examPaperMapper;
        this.examPaperRuleMapper = examPaperRuleMapper;
        this.examPaperPublishHistoryMapper = examPaperPublishHistoryMapper;
        this.examPaperQuestionMapper = examPaperQuestionMapper;
        this.examPaperQuestionOptionMapper = examPaperQuestionOptionMapper;
        this.questionItemMapper = questionItemMapper;
        this.questionOptionMapper = questionOptionMapper;
        this.reportExportJobLogMapper = reportExportJobLogMapper;
    }

    @Override
    public PageResponse<PaperListItemVo> list(PaperQueryDto queryDto) {
        Page<ExamPaperEntity> page = new Page<>(
                queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto.pageSize() == null ? 20 : queryDto.pageSize()
        );
        LambdaQueryWrapper<ExamPaperEntity> wrapper = new LambdaQueryWrapper<ExamPaperEntity>()
                .like(StringUtils.hasText(queryDto.keyword()), ExamPaperEntity::getPaperName, queryDto.keyword())
                .eq(StringUtils.hasText(queryDto.paperMode()), ExamPaperEntity::getPaperMode, queryDto.paperMode())
                .eq(StringUtils.hasText(queryDto.publishStatus()), ExamPaperEntity::getPublishStatus, queryDto.publishStatus())
                .orderByDesc(ExamPaperEntity::getId);
        Page<ExamPaperEntity> resultPage = examPaperMapper.selectPage(page, wrapper);
        List<PaperListItemVo> records = resultPage.getRecords().stream()
                .map(entity -> new PaperListItemVo(
                        entity.getId(),
                        entity.getPaperName(),
                        entity.getPaperMode(),
                        entity.getTotalScore(),
                        entity.getPassScore(),
                        entity.getPublishStatus(),
                        entity.getVersionNo(),
                        entity.getRandomSeed()
                ))
                .toList();
        return new PageResponse<>(resolvePaperPageTotal(resultPage.getTotal(), wrapper, records.size()), records);
    }

    @Override
    public PaperDetailVo detail(Long paperId) {
        ExamPaperEntity paper = requirePaper(paperId);
        List<ExamPaperRuleEntity> rules = examPaperRuleMapper.selectList(
                new LambdaQueryWrapper<ExamPaperRuleEntity>()
                        .eq(ExamPaperRuleEntity::getPaperId, paperId)
                        .orderByAsc(ExamPaperRuleEntity::getSortNo)
                        .orderByAsc(ExamPaperRuleEntity::getId)
        );
        List<ExamPaperQuestionEntity> questions = examPaperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                        .eq(ExamPaperQuestionEntity::getPaperId, paperId)
                        .orderByAsc(ExamPaperQuestionEntity::getDefaultSortNo)
                        .orderByAsc(ExamPaperQuestionEntity::getId)
        );
        java.util.Map<Long, List<PaperQuestionOptionVo>> optionMap = loadQuestionOptionMap(
                questions.stream().map(ExamPaperQuestionEntity::getId).toList()
        );
        List<PaperQuestionItemVo> questionItems = questions.stream()
                .map(question -> new PaperQuestionItemVo(
                        question.getId(),
                        question.getQuestionType(),
                        question.getStemSnapshot(),
                        question.getScoreSnapshot(),
                        question.getCategoryNameSnapshot(),
                        question.getRequiredFlag(),
                        question.getDefaultSortNo(),
                        optionMap.getOrDefault(question.getId(), List.of())
                ))
                .toList();
        return new PaperDetailVo(
                paper.getId(),
                paper.getPaperName(),
                paper.getPaperMode(),
                paper.getDurationMinutes(),
                paper.getTotalScore(),
                paper.getPassScore(),
                paper.getVersionNo(),
                paper.getPublishStatus(),
                paper.getRandomSeed(),
                rules.stream()
                        .map(rule -> new PaperRandomRuleItemVo(
                                rule.getId(),
                                rule.getSourceBankId(),
                                rule.getQuestionType(),
                                rule.getQuestionCount(),
                                rule.getExpectedScore(),
                                rule.getSortNo()
                        ))
                        .toList(),
                questionItems
        );
    }

    @Override
    public PageResponse<PaperQuestionItemVo> listQuestions(PaperQuestionQueryDto queryDto) {
        requirePaper(queryDto.paperId());
        Page<ExamPaperQuestionEntity> page = new Page<>(
                queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto.pageSize() == null ? 10 : queryDto.pageSize()
        );
        LambdaQueryWrapper<ExamPaperQuestionEntity> wrapper = new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                .eq(ExamPaperQuestionEntity::getPaperId, queryDto.paperId())
                .orderByAsc(ExamPaperQuestionEntity::getDefaultSortNo)
                .orderByAsc(ExamPaperQuestionEntity::getId);
        Page<ExamPaperQuestionEntity> resultPage = examPaperQuestionMapper.selectPage(page, wrapper);
        java.util.Map<Long, List<PaperQuestionOptionVo>> optionMap = loadQuestionOptionMap(
                resultPage.getRecords().stream().map(ExamPaperQuestionEntity::getId).toList()
        );
        List<PaperQuestionItemVo> records = resultPage.getRecords().stream()
                .map(question -> new PaperQuestionItemVo(
                        question.getId(),
                        question.getQuestionType(),
                        question.getStemSnapshot(),
                        question.getScoreSnapshot(),
                        question.getCategoryNameSnapshot(),
                        question.getRequiredFlag(),
                        question.getDefaultSortNo(),
                        optionMap.getOrDefault(question.getId(), List.of())
                ))
                .toList();
        return new PageResponse<>(resolvePaperQuestionPageTotal(resultPage.getTotal(), wrapper, records.size()), records);
    }

    @Override
    public PageResponse<PaperRandomRuleItemVo> listRules(PaperRuleQueryDto queryDto) {
        requirePaper(queryDto.paperId());
        Page<ExamPaperRuleEntity> page = new Page<>(
                queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto.pageSize() == null ? 10 : queryDto.pageSize()
        );
        LambdaQueryWrapper<ExamPaperRuleEntity> wrapper = new LambdaQueryWrapper<ExamPaperRuleEntity>()
                .eq(ExamPaperRuleEntity::getPaperId, queryDto.paperId())
                .orderByAsc(ExamPaperRuleEntity::getSortNo)
                .orderByAsc(ExamPaperRuleEntity::getId);
        Page<ExamPaperRuleEntity> resultPage = examPaperRuleMapper.selectPage(page, wrapper);
        List<PaperRandomRuleItemVo> records = resultPage.getRecords().stream()
                .map(rule -> new PaperRandomRuleItemVo(
                        rule.getId(),
                        rule.getSourceBankId(),
                        rule.getQuestionType(),
                        rule.getQuestionCount(),
                        rule.getExpectedScore(),
                        rule.getSortNo()
                ))
                .toList();
        return new PageResponse<>(resolvePaperRulePageTotal(resultPage.getTotal(), wrapper, records.size()), records);
    }

    @Override
    public Long save(PaperSaveDto saveDto) {
        if (saveDto.id() == null) {
            ExamPaperEntity entity = new ExamPaperEntity();
            entity.setPaperName(saveDto.paperName());
            entity.setPaperMode(saveDto.paperMode());
            entity.setDurationMinutes(saveDto.durationMinutes());
            entity.setTotalScore(saveDto.totalScore());
            entity.setPassScore(saveDto.passScore());
            entity.setVersionNo(1);
            entity.setPublishStatus("draft");
            examPaperMapper.insert(entity);
            insertPaperOperationLog(entity.getId(), "save",
                    "{\"paperMode\":\"" + sanitizeLogValue(entity.getPaperMode()) + "\",\"publishStatus\":\"draft\"}");
            return entity.getId();
        }

        ExamPaperEntity existing = requirePaper(saveDto.id());
        if ("published".equalsIgnoreCase(existing.getPublishStatus())) {
            throw new BizException(ErrorCodeEnum.EXAM_PAPER_STATUS_INVALID);
        }
        existing.setPaperName(saveDto.paperName());
        existing.setPaperMode(saveDto.paperMode());
        existing.setDurationMinutes(saveDto.durationMinutes());
        existing.setTotalScore(saveDto.totalScore());
        existing.setPassScore(saveDto.passScore());
        examPaperMapper.updateById(existing);
        insertPaperOperationLog(existing.getId(), "save",
                "{\"paperMode\":\"" + sanitizeLogValue(existing.getPaperMode()) + "\",\"publishStatus\":\"" + sanitizeLogValue(existing.getPublishStatus()) + "\"}");
        return existing.getId();
    }

    @Override
    public PaperPublishCheckVo publishCheck(PaperPublishCheckDto publishCheckDto) {
        ExamPaperEntity paper = requirePaper(publishCheckDto.paperId());
        List<String> errors = new java.util.ArrayList<>();
        if (!"draft".equalsIgnoreCase(paper.getPublishStatus())) {
            errors.add("试卷状态必须为草稿");
        }
        List<ExamPaperRuleEntity> rules = examPaperRuleMapper.selectList(
                new LambdaQueryWrapper<ExamPaperRuleEntity>()
                        .eq(ExamPaperRuleEntity::getPaperId, paper.getId())
                        .orderByAsc(ExamPaperRuleEntity::getSortNo)
                        .orderByAsc(ExamPaperRuleEntity::getId)
        );
        if (rules != null && !rules.isEmpty()) {
            validateRandomRules(paper, rules, errors);
        }
        List<ExamPaperQuestionEntity> questions = examPaperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                        .eq(ExamPaperQuestionEntity::getPaperId, paper.getId())
        );
        if ((rules == null || rules.isEmpty()) && (questions == null || questions.isEmpty())) {
            errors.add("试卷题目不能为空");
        }
        return new PaperPublishCheckVo(errors.isEmpty(), errors);
    }

    @Override
    public PaperPublishResultVo publish(PaperPublishDto publishDto) {
        ExamPaperEntity paper = requirePaper(publishDto.paperId());
        if (!"draft".equalsIgnoreCase(paper.getPublishStatus())) {
            throw new BizException(ErrorCodeEnum.EXAM_PAPER_STATUS_INVALID);
        }
        List<ExamPaperRuleEntity> rules = examPaperRuleMapper.selectList(
                new LambdaQueryWrapper<ExamPaperRuleEntity>()
                        .eq(ExamPaperRuleEntity::getPaperId, paper.getId())
                        .orderByAsc(ExamPaperRuleEntity::getSortNo)
                        .orderByAsc(ExamPaperRuleEntity::getId)
        );
        if (rules != null && !rules.isEmpty()) {
            List<String> errors = new java.util.ArrayList<>();
            validateRandomRules(paper, rules, errors);
            if (!errors.isEmpty()) {
                throw new BizException(ErrorCodeEnum.PARAM_INVALID);
            }
            String randomSeed = String.valueOf(ThreadLocalRandom.current().nextLong(Long.MAX_VALUE));
            generateSnapshotsFromRules(paper, rules, randomSeed);
            paper.setRandomSeed(randomSeed);
        } else {
            paper.setRandomSeed(null);
        }
        List<ExamPaperQuestionEntity> questions = examPaperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                        .eq(ExamPaperQuestionEntity::getPaperId, paper.getId())
        );
        if (questions == null || questions.isEmpty()) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        paper.setPublishStatus("published");
        paper.setPublishedAt(LocalDateTime.now());
        examPaperMapper.updateById(paper);
        persistPublishHistory(paper);
        insertPaperOperationLog(paper.getId(), "publish",
                "{\"publishStatus\":\"published\",\"randomSeed\":\"" + sanitizeLogValue(paper.getRandomSeed()) + "\"}");
        return new PaperPublishResultVo(paper.getId(), paper.getPublishStatus(), paper.getVersionNo(), paper.getRandomSeed(), true);
    }

    @Override
    public Integer saveQuestions(PaperQuestionSaveDto saveDto) {
        ExamPaperEntity paper = requirePaper(saveDto.paperId());
        if ("published".equalsIgnoreCase(paper.getPublishStatus())) {
            throw new BizException(ErrorCodeEnum.EXAM_PAPER_STATUS_INVALID);
        }
        List<Long> oldQuestionIds = examPaperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                        .eq(ExamPaperQuestionEntity::getPaperId, paper.getId())
        ).stream().map(ExamPaperQuestionEntity::getId).toList();
        if (!oldQuestionIds.isEmpty()) {
            examPaperQuestionOptionMapper.delete(new LambdaQueryWrapper<ExamPaperQuestionOptionEntity>()
                    .in(ExamPaperQuestionOptionEntity::getPaperQuestionId, oldQuestionIds));
        }
        examPaperQuestionMapper.delete(new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                .eq(ExamPaperQuestionEntity::getPaperId, paper.getId()));
        if (saveDto.questions() == null || saveDto.questions().isEmpty()) {
            return 0;
        }
        for (PaperQuestionSaveDto.QuestionItem question : saveDto.questions()) {
            ExamPaperQuestionEntity entity = new ExamPaperQuestionEntity();
            entity.setPaperId(paper.getId());
            entity.setQuestionType(question.questionType());
            entity.setStemSnapshot(question.stem());
            entity.setScoreSnapshot(question.score());
            entity.setCategoryNameSnapshot(question.categoryName());
            entity.setRequiredFlag(question.requiredFlag());
            entity.setDefaultSortNo(question.sortNo());
            examPaperQuestionMapper.insert(entity);
            if (question.options() != null) {
                for (PaperQuestionSaveDto.OptionItem option : question.options()) {
                    ExamPaperQuestionOptionEntity optionEntity = new ExamPaperQuestionOptionEntity();
                    optionEntity.setPaperQuestionId(entity.getId());
                    optionEntity.setOptionKey(option.optionKey());
                    optionEntity.setOptionText(option.optionText());
                    optionEntity.setSortNo(option.sortNo());
                    examPaperQuestionOptionMapper.insert(optionEntity);
                }
            }
        }
        insertPaperOperationLog(paper.getId(), "save_questions",
                "{\"questionCount\":" + saveDto.questions().size() + "}");
        return saveDto.questions().size();
    }

    @Override
    public Integer saveQuestionOptions(PaperQuestionOptionSaveDto saveDto) {
        ExamPaperEntity paper = requirePaper(saveDto.paperId());
        if ("published".equalsIgnoreCase(paper.getPublishStatus())) {
            throw new BizException(ErrorCodeEnum.EXAM_PAPER_STATUS_INVALID);
        }
        ExamPaperQuestionEntity question = examPaperQuestionMapper.selectById(saveDto.paperQuestionId());
        if (question == null || !paper.getId().equals(question.getPaperId())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        examPaperQuestionOptionMapper.delete(new LambdaQueryWrapper<ExamPaperQuestionOptionEntity>()
                .eq(ExamPaperQuestionOptionEntity::getPaperQuestionId, saveDto.paperQuestionId()));
        if (saveDto.options() == null || saveDto.options().isEmpty()) {
            return 0;
        }
        for (PaperQuestionOptionSaveDto.OptionItem option : saveDto.options()) {
            ExamPaperQuestionOptionEntity entity = new ExamPaperQuestionOptionEntity();
            entity.setPaperQuestionId(saveDto.paperQuestionId());
            entity.setOptionKey(option.optionKey());
            entity.setOptionText(option.optionText());
            entity.setSortNo(option.sortNo());
            examPaperQuestionOptionMapper.insert(entity);
        }
        insertPaperOperationLog(paper.getId(), "save_question_options",
                "{\"paperQuestionId\":" + saveDto.paperQuestionId() + ",\"optionCount\":" + saveDto.options().size() + "}");
        return saveDto.options().size();
    }

    @Override
    public Integer saveRandomRules(PaperRandomRuleSaveDto saveDto) {
        ExamPaperEntity paper = requirePaper(saveDto.paperId());
        if ("published".equalsIgnoreCase(paper.getPublishStatus())) {
            throw new BizException(ErrorCodeEnum.EXAM_PAPER_STATUS_INVALID);
        }
        examPaperRuleMapper.delete(new LambdaQueryWrapper<ExamPaperRuleEntity>()
                .eq(ExamPaperRuleEntity::getPaperId, paper.getId()));
        if (saveDto.rules() == null || saveDto.rules().isEmpty()) {
            return 0;
        }
        for (PaperRandomRuleSaveDto.RuleItem rule : saveDto.rules()) {
            ExamPaperRuleEntity entity = new ExamPaperRuleEntity();
            entity.setPaperId(paper.getId());
            entity.setSourceBankId(rule.sourceBankId());
            entity.setQuestionType(rule.questionType());
            entity.setQuestionCount(rule.questionCount());
            entity.setExpectedScore(rule.expectedScore());
            entity.setSortNo(rule.sortNo());
            examPaperRuleMapper.insert(entity);
        }
        insertPaperOperationLog(paper.getId(), "save_random_rules",
                "{\"ruleCount\":" + saveDto.rules().size() + "}");
        return saveDto.rules().size();
    }

    @Override
    public List<PaperRandomRuleResultVo> randomRuleResults(Long paperId) {
        requirePaper(paperId);
        List<ExamPaperRuleEntity> rules = examPaperRuleMapper.selectList(
                new LambdaQueryWrapper<ExamPaperRuleEntity>()
                        .eq(ExamPaperRuleEntity::getPaperId, paperId)
                        .orderByAsc(ExamPaperRuleEntity::getSortNo)
                        .orderByAsc(ExamPaperRuleEntity::getId)
        );
        if (rules == null || rules.isEmpty()) {
            return List.of();
        }
        List<ExamPaperQuestionEntity> snapshots = examPaperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                        .eq(ExamPaperQuestionEntity::getPaperId, paperId)
                        .orderByAsc(ExamPaperQuestionEntity::getDefaultSortNo)
                        .orderByAsc(ExamPaperQuestionEntity::getId)
        );
        if (snapshots == null || snapshots.isEmpty()) {
            return rules.stream()
                    .map(rule -> new PaperRandomRuleResultVo(
                            rule.getId(),
                            rule.getSourceBankId(),
                            rule.getQuestionType(),
                            rule.getQuestionCount(),
                            rule.getExpectedScore(),
                            rule.getSortNo(),
                            List.of()
                    ))
                    .toList();
        }
        java.util.Map<Long, List<PaperQuestionOptionVo>> optionMap = loadQuestionOptionMap(
                snapshots.stream().map(ExamPaperQuestionEntity::getId).toList()
        );
        List<Long> sourceQuestionIds = snapshots.stream()
                .map(ExamPaperQuestionEntity::getSourceQuestionId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        java.util.Map<Long, QuestionItemEntity> sourceQuestionMap = sourceQuestionIds.isEmpty()
                ? java.util.Map.of()
                : questionItemMapper.selectList(
                        new LambdaQueryWrapper<QuestionItemEntity>()
                                .in(QuestionItemEntity::getId, sourceQuestionIds)
                ).stream().collect(java.util.stream.Collectors.toMap(QuestionItemEntity::getId, item -> item));
        return rules.stream()
                .map(rule -> new PaperRandomRuleResultVo(
                        rule.getId(),
                        rule.getSourceBankId(),
                        rule.getQuestionType(),
                        rule.getQuestionCount(),
                        rule.getExpectedScore(),
                        rule.getSortNo(),
                        snapshots.stream()
                                .filter(snapshot -> matchesRule(
                                        snapshot,
                                        snapshot.getSourceQuestionId() == null ? null : sourceQuestionMap.get(snapshot.getSourceQuestionId()),
                                        rule
                                ))
                                .map(snapshot -> new PaperRandomRuleQuestionHitVo(
                                        snapshot.getId(),
                                        snapshot.getSourceQuestionId(),
                                        snapshot.getStemSnapshot(),
                                        snapshot.getCorrectAnswerSnapshot(),
                                        snapshot.getAnalysisSnapshot(),
                                        snapshot.getScoreSnapshot(),
                                        snapshot.getDefaultSortNo(),
                                        optionMap.getOrDefault(snapshot.getId(), List.of())
                                ))
                                .toList()
                ))
                .toList();
    }

    @Override
    public List<PaperRandomRuleResultVo> replayRandomRuleResults(Long paperId) {
        ExamPaperEntity paper = requirePaper(paperId);
        List<ExamPaperRuleEntity> rules = examPaperRuleMapper.selectList(
                new LambdaQueryWrapper<ExamPaperRuleEntity>()
                        .eq(ExamPaperRuleEntity::getPaperId, paperId)
                        .orderByAsc(ExamPaperRuleEntity::getSortNo)
                        .orderByAsc(ExamPaperRuleEntity::getId)
        );
        if (rules == null || rules.isEmpty() || !StringUtils.hasText(paper.getRandomSeed())) {
            return List.of();
        }
        List<SelectedRuleQuestion> selectedQuestions = selectQuestionsByRules(rules, paper.getRandomSeed(), true);
        return rules.stream()
                .map(rule -> new PaperRandomRuleResultVo(
                        rule.getId(),
                        rule.getSourceBankId(),
                        rule.getQuestionType(),
                        rule.getQuestionCount(),
                        rule.getExpectedScore(),
                        rule.getSortNo(),
                        selectedQuestions.stream()
                                .filter(selected -> java.util.Objects.equals(selected.rule().getId(), rule.getId()))
                                .map(selected -> new PaperRandomRuleQuestionHitVo(
                                        null,
                                        selected.sourceQuestion().getId(),
                                        selected.sourceQuestion().getStem(),
                                        selected.sourceQuestion().getCorrectAnswer(),
                                        selected.sourceQuestion().getAnalysis(),
                                        selected.sourceQuestion().getScore(),
                                        selected.indexInRule() + 1,
                                        loadReplayOptions(selected.sourceQuestion().getId())
                                ))
                                .toList()
                ))
                .toList();
    }

    @Override
    public List<PaperRandomRuleSummaryVo> randomRuleSummaries(Long paperId) {
        ExamPaperEntity paper = requirePaper(paperId);
        return randomRuleResults(paperId).stream()
                .map(result -> new PaperRandomRuleSummaryVo(
                        result.ruleId(),
                        result.sourceBankId(),
                        result.questionType(),
                        result.questionCount(),
                        result.expectedScore(),
                        result.questions() == null ? 0 : result.questions().size(),
                        result.questions() == null ? 0 : result.questions().stream()
                                .map(PaperRandomRuleQuestionHitVo::score)
                                .filter(java.util.Objects::nonNull)
                                .mapToInt(Integer::intValue)
                                .sum(),
                        result.sortNo(),
                        paper.getRandomSeed()
                ))
                .toList();
    }

    @Override
    public List<PaperPublishHistoryListItemVo> publishHistories(Long paperId) {
        requirePaper(paperId);
        return examPaperPublishHistoryMapper.selectList(
                        new LambdaQueryWrapper<ExamPaperPublishHistoryEntity>()
                                .eq(ExamPaperPublishHistoryEntity::getPaperId, paperId)
                                .orderByDesc(ExamPaperPublishHistoryEntity::getId)
                ).stream()
                .map(history -> new PaperPublishHistoryListItemVo(
                        history.getId(),
                        history.getPaperId(),
                        history.getVersionNo(),
                        history.getPublishStatus(),
                        history.getRandomSeed(),
                        history.getPublishTime()
                ))
                .toList();
    }

    @Override
    public PageResponse<PaperPublishHistoryListItemVo> listPublishHistories(PaperPublishHistoryQueryDto queryDto) {
        requirePaper(queryDto.paperId());
        Page<ExamPaperPublishHistoryEntity> page = new Page<>(
                queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto.pageSize() == null ? 10 : queryDto.pageSize()
        );
        LambdaQueryWrapper<ExamPaperPublishHistoryEntity> wrapper = new LambdaQueryWrapper<ExamPaperPublishHistoryEntity>()
                .eq(ExamPaperPublishHistoryEntity::getPaperId, queryDto.paperId())
                .orderByDesc(ExamPaperPublishHistoryEntity::getId);
        Page<ExamPaperPublishHistoryEntity> resultPage = examPaperPublishHistoryMapper.selectPage(page, wrapper);
        List<PaperPublishHistoryListItemVo> records = resultPage.getRecords().stream()
                .map(history -> new PaperPublishHistoryListItemVo(
                        history.getId(),
                        history.getPaperId(),
                        history.getVersionNo(),
                        history.getPublishStatus(),
                        history.getRandomSeed(),
                        history.getPublishTime()
                ))
                .toList();
        return new PageResponse<>(resolvePaperHistoryPageTotal(resultPage.getTotal(), wrapper, records.size()), records);
    }

    @Override
    public PaperPublishHistoryDetailVo publishHistoryDetail(Long historyId) {
        ExamPaperPublishHistoryEntity history = examPaperPublishHistoryMapper.selectById(historyId);
        if (history == null) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        return new PaperPublishHistoryDetailVo(
                history.getId(),
                history.getPaperId(),
                history.getVersionNo(),
                history.getPublishStatus(),
                history.getRandomSeed(),
                history.getPublishTime(),
                readSummarySnapshot(history.getSummarySnapshot()),
                readResultSnapshot(history.getResultSnapshot())
        );
    }

    @Override
    public PaperPublishHistoryCompareVo publishHistoryCompare(Long leftHistoryId, Long rightHistoryId) {
        PaperPublishHistoryDetailVo leftDetail = publishHistoryDetail(leftHistoryId);
        PaperPublishHistoryDetailVo rightDetail = publishHistoryDetail(rightHistoryId);
        return new PaperPublishHistoryCompareVo(
                toHistoryListItem(leftDetail),
                toHistoryListItem(rightDetail),
                buildHistoryRuleComparisons(leftDetail, rightDetail)
        );
    }

    @Override
    public PaperCopyVersionResultVo copyVersion(PaperCopyVersionDto copyDto) {
        ExamPaperEntity sourcePaper = requirePaper(copyDto.sourcePaperId());
        ExamPaperEntity newPaper = new ExamPaperEntity();
        newPaper.setPaperName(sourcePaper.getPaperName());
        newPaper.setPaperMode(sourcePaper.getPaperMode());
        newPaper.setDurationMinutes(sourcePaper.getDurationMinutes());
        newPaper.setTotalScore(sourcePaper.getTotalScore());
        newPaper.setPassScore(sourcePaper.getPassScore());
        newPaper.setVersionNo(sourcePaper.getVersionNo() == null ? 1 : sourcePaper.getVersionNo() + 1);
        newPaper.setPublishStatus("draft");
        newPaper.setRandomSeed(null);
        newPaper.setPublishedAt(null);
        examPaperMapper.insert(newPaper);

        List<ExamPaperQuestionEntity> sourceQuestions = examPaperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                        .eq(ExamPaperQuestionEntity::getPaperId, sourcePaper.getId())
                        .orderByAsc(ExamPaperQuestionEntity::getDefaultSortNo)
                        .orderByAsc(ExamPaperQuestionEntity::getId)
        );
        java.util.Map<Long, List<ExamPaperQuestionOptionEntity>> sourceOptionMap = loadSourceOptionMap(
                sourceQuestions.stream().map(ExamPaperQuestionEntity::getId).toList()
        );
        for (ExamPaperQuestionEntity sourceQuestion : sourceQuestions) {
            ExamPaperQuestionEntity newQuestion = new ExamPaperQuestionEntity();
            newQuestion.setPaperId(newPaper.getId());
            newQuestion.setRuleId(sourceQuestion.getRuleId());
            newQuestion.setSourceQuestionId(sourceQuestion.getSourceQuestionId());
            newQuestion.setQuestionType(sourceQuestion.getQuestionType());
            newQuestion.setStemSnapshot(sourceQuestion.getStemSnapshot());
            newQuestion.setCorrectAnswerSnapshot(sourceQuestion.getCorrectAnswerSnapshot());
            newQuestion.setAnalysisSnapshot(sourceQuestion.getAnalysisSnapshot());
            newQuestion.setScoreSnapshot(sourceQuestion.getScoreSnapshot());
            newQuestion.setCategoryNameSnapshot(sourceQuestion.getCategoryNameSnapshot());
            newQuestion.setRequiredFlag(sourceQuestion.getRequiredFlag());
            newQuestion.setDefaultSortNo(sourceQuestion.getDefaultSortNo());
            examPaperQuestionMapper.insert(newQuestion);
            List<ExamPaperQuestionOptionEntity> options = sourceOptionMap.getOrDefault(sourceQuestion.getId(), List.of());
            for (ExamPaperQuestionOptionEntity option : options) {
                ExamPaperQuestionOptionEntity newOption = new ExamPaperQuestionOptionEntity();
                newOption.setPaperQuestionId(newQuestion.getId());
                newOption.setOptionKey(option.getOptionKey());
                newOption.setOptionText(option.getOptionText());
                newOption.setSortNo(option.getSortNo());
                examPaperQuestionOptionMapper.insert(newOption);
            }
        }
        insertPaperOperationLog(newPaper.getId(), "copy_version",
                "{\"sourcePaperId\":" + sourcePaper.getId() + ",\"versionNo\":" + newPaper.getVersionNo() + "}");
        return new PaperCopyVersionResultVo(
                sourcePaper.getId(),
                newPaper.getId(),
                newPaper.getVersionNo(),
                newPaper.getPublishStatus(),
                true
        );
    }

    private ExamPaperEntity requirePaper(Long paperId) {
        ExamPaperEntity paper = examPaperMapper.selectById(paperId);
        if (paper == null) {
            throw new BizException(ErrorCodeEnum.EXAM_PAPER_NOT_FOUND);
        }
        return paper;
    }

    private long resolvePaperPageTotal(Long pageTotal,
                                       LambdaQueryWrapper<ExamPaperEntity> wrapper,
                                       int recordSize) {
        if (pageTotal != null && pageTotal > 0) {
            return pageTotal;
        }
        Long counted = examPaperMapper.selectCount(wrapper);
        if (counted != null && counted > 0) {
            return counted;
        }
        return recordSize;
    }

    private long resolvePaperQuestionPageTotal(Long pageTotal,
                                               LambdaQueryWrapper<ExamPaperQuestionEntity> wrapper,
                                               int recordSize) {
        if (pageTotal != null && pageTotal > 0) {
            return pageTotal;
        }
        Long counted = examPaperQuestionMapper.selectCount(wrapper);
        if (counted != null && counted > 0) {
            return counted;
        }
        return recordSize;
    }

    private long resolvePaperRulePageTotal(Long pageTotal,
                                           LambdaQueryWrapper<ExamPaperRuleEntity> wrapper,
                                           int recordSize) {
        if (pageTotal != null && pageTotal > 0) {
            return pageTotal;
        }
        Long counted = examPaperRuleMapper.selectCount(wrapper);
        if (counted != null && counted > 0) {
            return counted;
        }
        return recordSize;
    }

    private long resolvePaperHistoryPageTotal(Long pageTotal,
                                              LambdaQueryWrapper<ExamPaperPublishHistoryEntity> wrapper,
                                              int recordSize) {
        if (pageTotal != null && pageTotal > 0) {
            return pageTotal;
        }
        Long counted = examPaperPublishHistoryMapper.selectCount(wrapper);
        if (counted != null && counted > 0) {
            return counted;
        }
        return recordSize;
    }

    private void insertPaperOperationLog(Long paperId, String operationType, String contentJson) {
        ReportExportJobLogEntity log = new ReportExportJobLogEntity();
        log.setSessionId(null);
        log.setPaperId(paperId);
        log.setOperatorId(null);
        log.setOperationType(operationType);
        log.setTargetType("paper");
        log.setTargetId(paperId);
        log.setContentJson(contentJson);
        reportExportJobLogMapper.insert(log);
    }

    private String sanitizeLogValue(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private PaperPublishHistoryListItemVo toHistoryListItem(PaperPublishHistoryDetailVo detail) {
        return new PaperPublishHistoryListItemVo(
                detail.historyId(),
                detail.paperId(),
                detail.versionNo(),
                detail.publishStatus(),
                detail.randomSeed(),
                detail.publishTime()
        );
    }

    private List<PaperPublishHistoryRuleCompareVo> buildHistoryRuleComparisons(PaperPublishHistoryDetailVo leftDetail,
                                                                               PaperPublishHistoryDetailVo rightDetail) {
        java.util.Map<Long, PaperRandomRuleSummaryVo> leftSummaryMap = safeList(leftDetail.summaries()).stream()
                .filter(summary -> summary.ruleId() != null)
                .collect(java.util.stream.Collectors.toMap(PaperRandomRuleSummaryVo::ruleId, summary -> summary, (left, right) -> left));
        java.util.Map<Long, PaperRandomRuleSummaryVo> rightSummaryMap = safeList(rightDetail.summaries()).stream()
                .filter(summary -> summary.ruleId() != null)
                .collect(java.util.stream.Collectors.toMap(PaperRandomRuleSummaryVo::ruleId, summary -> summary, (left, right) -> left));
        java.util.Map<Long, PaperRandomRuleResultVo> leftResultMap = safeList(leftDetail.results()).stream()
                .filter(result -> result.ruleId() != null)
                .collect(java.util.stream.Collectors.toMap(PaperRandomRuleResultVo::ruleId, result -> result, (left, right) -> left));
        java.util.Map<Long, PaperRandomRuleResultVo> rightResultMap = safeList(rightDetail.results()).stream()
                .filter(result -> result.ruleId() != null)
                .collect(java.util.stream.Collectors.toMap(PaperRandomRuleResultVo::ruleId, result -> result, (left, right) -> left));

        LinkedHashSet<Long> ruleIds = new LinkedHashSet<>();
        safeList(leftDetail.summaries()).forEach(summary -> {
            if (summary.ruleId() != null) {
                ruleIds.add(summary.ruleId());
            }
        });
        safeList(rightDetail.summaries()).forEach(summary -> {
            if (summary.ruleId() != null) {
                ruleIds.add(summary.ruleId());
            }
        });
        safeList(leftDetail.results()).forEach(result -> {
            if (result.ruleId() != null) {
                ruleIds.add(result.ruleId());
            }
        });
        safeList(rightDetail.results()).forEach(result -> {
            if (result.ruleId() != null) {
                ruleIds.add(result.ruleId());
            }
        });

        return ruleIds.stream()
                .map(ruleId -> {
                    PaperRandomRuleSummaryVo leftSummary = leftSummaryMap.get(ruleId);
                    PaperRandomRuleSummaryVo rightSummary = rightSummaryMap.get(ruleId);
                    PaperRandomRuleResultVo leftResult = leftResultMap.get(ruleId);
                    PaperRandomRuleResultVo rightResult = rightResultMap.get(ruleId);
                    List<Long> leftSourceQuestionIds = extractSourceQuestionIds(leftResult);
                    List<Long> rightSourceQuestionIds = extractSourceQuestionIds(rightResult);
                    List<Long> addedSourceQuestionIds = rightSourceQuestionIds.stream()
                            .filter(sourceQuestionId -> !leftSourceQuestionIds.contains(sourceQuestionId))
                            .toList();
                    List<Long> removedSourceQuestionIds = leftSourceQuestionIds.stream()
                            .filter(sourceQuestionId -> !rightSourceQuestionIds.contains(sourceQuestionId))
                            .toList();
                    List<Long> unchangedSourceQuestionIds = leftSourceQuestionIds.stream()
                            .filter(rightSourceQuestionIds::contains)
                            .toList();
                    List<PaperPublishHistoryQuestionDiffVo> questionDiffs = buildQuestionDiffs(
                            unchangedSourceQuestionIds,
                            leftResult,
                            rightResult
                    );
                    Integer leftActualQuestionCount = leftSummary != null ? leftSummary.actualQuestionCount() : 0;
                    Integer rightActualQuestionCount = rightSummary != null ? rightSummary.actualQuestionCount() : 0;
                    Integer leftActualScore = leftSummary != null ? leftSummary.actualScore() : 0;
                    Integer rightActualScore = rightSummary != null ? rightSummary.actualScore() : 0;
                    Integer sortNo = leftSummary != null ? leftSummary.sortNo()
                            : (rightSummary != null ? rightSummary.sortNo()
                            : (leftResult != null ? leftResult.sortNo()
                            : rightResult != null ? rightResult.sortNo() : 0));
                    Long sourceBankId = leftSummary != null ? leftSummary.sourceBankId()
                            : (rightSummary != null ? rightSummary.sourceBankId()
                            : (leftResult != null ? leftResult.sourceBankId()
                            : rightResult != null ? rightResult.sourceBankId() : null));
                    String questionType = leftSummary != null ? leftSummary.questionType()
                            : (rightSummary != null ? rightSummary.questionType()
                            : (leftResult != null ? leftResult.questionType()
                            : rightResult != null ? rightResult.questionType() : null));
                    boolean changed = !Objects.equals(leftActualQuestionCount, rightActualQuestionCount)
                            || !Objects.equals(leftActualScore, rightActualScore)
                            || !Objects.equals(leftSourceQuestionIds, rightSourceQuestionIds);
                    return new PaperPublishHistoryRuleCompareVo(
                            ruleId,
                            sourceBankId,
                            questionType,
                            sortNo,
                            leftActualQuestionCount,
                            rightActualQuestionCount,
                            leftActualScore,
                            rightActualScore,
                            leftSourceQuestionIds,
                            rightSourceQuestionIds,
                            addedSourceQuestionIds,
                            removedSourceQuestionIds,
                            unchangedSourceQuestionIds,
                            questionDiffs,
                            changed
                    );
                })
                .sorted(Comparator.comparingInt(PaperPublishHistoryRuleCompareVo::sortNo))
                .toList();
    }

    private <T> List<T> safeList(List<T> values) {
        return values == null ? List.of() : values;
    }

    private List<Long> extractSourceQuestionIds(PaperRandomRuleResultVo result) {
        if (result == null || result.questions() == null) {
            return List.of();
        }
        return result.questions().stream()
                .sorted(Comparator.comparingInt(question -> question.sortNo() == null ? Integer.MAX_VALUE : question.sortNo()))
                .map(PaperRandomRuleQuestionHitVo::sourceQuestionId)
                .filter(Objects::nonNull)
                .toList();
    }

    private List<PaperPublishHistoryQuestionDiffVo> buildQuestionDiffs(List<Long> unchangedSourceQuestionIds,
                                                                       PaperRandomRuleResultVo leftResult,
                                                                       PaperRandomRuleResultVo rightResult) {
        if (unchangedSourceQuestionIds == null || unchangedSourceQuestionIds.isEmpty()) {
            return List.of();
        }
        java.util.Map<Long, PaperRandomRuleQuestionHitVo> leftQuestionMap = safeQuestionMap(leftResult);
        java.util.Map<Long, PaperRandomRuleQuestionHitVo> rightQuestionMap = safeQuestionMap(rightResult);
        return unchangedSourceQuestionIds.stream()
                .map(sourceQuestionId -> {
                    PaperRandomRuleQuestionHitVo leftQuestion = leftQuestionMap.get(sourceQuestionId);
                    PaperRandomRuleQuestionHitVo rightQuestion = rightQuestionMap.get(sourceQuestionId);
                    String leftStem = leftQuestion == null ? null : leftQuestion.stem();
                    String rightStem = rightQuestion == null ? null : rightQuestion.stem();
                    String leftCorrectAnswer = leftQuestion == null ? null : leftQuestion.correctAnswer();
                    String rightCorrectAnswer = rightQuestion == null ? null : rightQuestion.correctAnswer();
                    String leftAnalysis = leftQuestion == null ? null : leftQuestion.analysis();
                    String rightAnalysis = rightQuestion == null ? null : rightQuestion.analysis();
                    Integer leftScore = leftQuestion == null ? null : leftQuestion.score();
                    Integer rightScore = rightQuestion == null ? null : rightQuestion.score();
                    List<PaperPublishHistoryQuestionOptionDiffVo> optionDiffs = buildOptionDiffs(leftQuestion, rightQuestion);
                    boolean contentChanged = !Objects.equals(leftStem, rightStem)
                            || !Objects.equals(leftCorrectAnswer, rightCorrectAnswer)
                            || !Objects.equals(leftAnalysis, rightAnalysis)
                            || !Objects.equals(leftScore, rightScore)
                            || optionDiffs.stream().anyMatch(optionDiff -> Boolean.TRUE.equals(optionDiff.optionChanged()));
                    return new PaperPublishHistoryQuestionDiffVo(
                            sourceQuestionId,
                            leftStem,
                            rightStem,
                            leftCorrectAnswer,
                            rightCorrectAnswer,
                            leftAnalysis,
                            rightAnalysis,
                            leftScore,
                            rightScore,
                            optionDiffs,
                            contentChanged
                    );
                })
                .toList();
    }

    private List<PaperPublishHistoryQuestionOptionDiffVo> buildOptionDiffs(PaperRandomRuleQuestionHitVo leftQuestion,
                                                                           PaperRandomRuleQuestionHitVo rightQuestion) {
        java.util.Map<String, PaperQuestionOptionVo> leftOptionMap = safeOptionMap(leftQuestion);
        java.util.Map<String, PaperQuestionOptionVo> rightOptionMap = safeOptionMap(rightQuestion);
        LinkedHashSet<String> optionKeys = new LinkedHashSet<>();
        optionKeys.addAll(leftOptionMap.keySet());
        optionKeys.addAll(rightOptionMap.keySet());
        return optionKeys.stream()
                .map(optionKey -> {
                    PaperQuestionOptionVo leftOption = leftOptionMap.get(optionKey);
                    PaperQuestionOptionVo rightOption = rightOptionMap.get(optionKey);
                    String leftOptionText = leftOption == null ? null : leftOption.optionText();
                    String rightOptionText = rightOption == null ? null : rightOption.optionText();
                    return new PaperPublishHistoryQuestionOptionDiffVo(
                            optionKey,
                            leftOptionText,
                            rightOptionText,
                            !Objects.equals(leftOptionText, rightOptionText)
                    );
                })
                .toList();
    }

    private java.util.Map<Long, PaperRandomRuleQuestionHitVo> safeQuestionMap(PaperRandomRuleResultVo result) {
        if (result == null || result.questions() == null) {
            return java.util.Map.of();
        }
        return result.questions().stream()
                .filter(question -> question.sourceQuestionId() != null)
                .collect(java.util.stream.Collectors.toMap(
                        PaperRandomRuleQuestionHitVo::sourceQuestionId,
                        question -> question,
                        (left, right) -> left
                ));
    }

    private java.util.Map<String, PaperQuestionOptionVo> safeOptionMap(PaperRandomRuleQuestionHitVo question) {
        if (question == null || question.options() == null) {
            return java.util.Map.of();
        }
        return question.options().stream()
                .filter(option -> option.optionKey() != null)
                .collect(java.util.stream.Collectors.toMap(
                        PaperQuestionOptionVo::optionKey,
                        option -> option,
                        (left, right) -> left
                ));
    }

    private List<PaperQuestionOptionVo> loadReplayOptions(Long sourceQuestionId) {
        if (sourceQuestionId == null) {
            return List.of();
        }
        List<QuestionOptionEntity> sourceOptions = questionOptionMapper.selectList(
                new LambdaQueryWrapper<QuestionOptionEntity>()
                        .eq(QuestionOptionEntity::getQuestionId, sourceQuestionId)
                        .orderByAsc(QuestionOptionEntity::getSortNo)
                        .orderByAsc(QuestionOptionEntity::getId)
        );
        if (sourceOptions == null || sourceOptions.isEmpty()) {
            return List.of();
        }
        return sourceOptions.stream()
                .map(option -> new PaperQuestionOptionVo(
                        option.getOptionKey(),
                        option.getOptionText(),
                        option.getSortNo()
                ))
                .toList();
    }

    private java.util.Map<Long, List<PaperQuestionOptionVo>> loadQuestionOptionMap(List<Long> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            return java.util.Map.of();
        }
        return examPaperQuestionOptionMapper.selectList(
                        new LambdaQueryWrapper<ExamPaperQuestionOptionEntity>()
                                .in(ExamPaperQuestionOptionEntity::getPaperQuestionId, questionIds)
                                .orderByAsc(ExamPaperQuestionOptionEntity::getSortNo)
                                .orderByAsc(ExamPaperQuestionOptionEntity::getId)
                ).stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        ExamPaperQuestionOptionEntity::getPaperQuestionId,
                        java.util.stream.Collectors.mapping(
                                option -> new PaperQuestionOptionVo(
                                        option.getOptionKey(),
                                        option.getOptionText(),
                                        option.getSortNo()
                                ),
                                java.util.stream.Collectors.toList()
                        )
                ));
    }

    private java.util.Map<Long, List<ExamPaperQuestionOptionEntity>> loadSourceOptionMap(List<Long> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            return java.util.Map.of();
        }
        return examPaperQuestionOptionMapper.selectList(
                        new LambdaQueryWrapper<ExamPaperQuestionOptionEntity>()
                                .in(ExamPaperQuestionOptionEntity::getPaperQuestionId, questionIds)
                                .orderByAsc(ExamPaperQuestionOptionEntity::getSortNo)
                                .orderByAsc(ExamPaperQuestionOptionEntity::getId)
                ).stream()
                .collect(java.util.stream.Collectors.groupingBy(ExamPaperQuestionOptionEntity::getPaperQuestionId));
    }

    private void validateRandomRules(ExamPaperEntity paper, List<ExamPaperRuleEntity> rules, List<String> errors) {
        int expectedTotalScore = 0;
        for (ExamPaperRuleEntity rule : rules) {
            List<QuestionItemEntity> sourceQuestions = questionItemMapper.selectList(
                    new LambdaQueryWrapper<QuestionItemEntity>()
                            .eq(QuestionItemEntity::getBankId, rule.getSourceBankId())
                            .eq(QuestionItemEntity::getQuestionType, rule.getQuestionType())
                            .eq(QuestionItemEntity::getStatus, 1)
            );
            int availableCount = sourceQuestions == null ? 0 : sourceQuestions.size();
            if (availableCount < (rule.getQuestionCount() == null ? 0 : rule.getQuestionCount())) {
                errors.add("题库 " + rule.getSourceBankId() + " 的 " + rule.getQuestionType() + " 题量不足");
            }
            expectedTotalScore += rule.getExpectedScore() == null ? 0 : rule.getExpectedScore();
        }
        if (paper.getTotalScore() != null && expectedTotalScore != paper.getTotalScore()) {
            errors.add("混合组卷规则总分与试卷总分不一致");
        }
    }

    private void generateSnapshotsFromRules(ExamPaperEntity paper, List<ExamPaperRuleEntity> rules, String randomSeed) {
        List<SelectedRuleQuestion> selectedQuestions = selectQuestionsByRules(rules, randomSeed, false);

        List<ExamPaperQuestionEntity> existingQuestions = examPaperQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                        .eq(ExamPaperQuestionEntity::getPaperId, paper.getId())
        );
        if (existingQuestions != null && !existingQuestions.isEmpty()) {
            List<Long> existingQuestionIds = existingQuestions.stream().map(ExamPaperQuestionEntity::getId).toList();
            examPaperQuestionOptionMapper.delete(new LambdaQueryWrapper<ExamPaperQuestionOptionEntity>()
                    .in(ExamPaperQuestionOptionEntity::getPaperQuestionId, existingQuestionIds));
        }
        examPaperQuestionMapper.delete(new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                .eq(ExamPaperQuestionEntity::getPaperId, paper.getId()));
        for (SelectedRuleQuestion selectedQuestion : selectedQuestions) {
            QuestionItemEntity sourceQuestion = selectedQuestion.sourceQuestion();
            ExamPaperRuleEntity rule = selectedQuestion.rule();
            ExamPaperQuestionEntity snapshot = new ExamPaperQuestionEntity();
            snapshot.setPaperId(paper.getId());
            snapshot.setRuleId(rule.getId());
            snapshot.setSourceQuestionId(sourceQuestion.getId());
            snapshot.setQuestionType(sourceQuestion.getQuestionType());
            snapshot.setStemSnapshot(sourceQuestion.getStem());
            snapshot.setCorrectAnswerSnapshot(sourceQuestion.getCorrectAnswer());
            snapshot.setAnalysisSnapshot(sourceQuestion.getAnalysis());
            snapshot.setScoreSnapshot(sourceQuestion.getScore());
            snapshot.setCategoryNameSnapshot(sourceQuestion.getCategoryId() == null ? null : String.valueOf(sourceQuestion.getCategoryId()));
            snapshot.setRequiredFlag(sourceQuestion.getRequiredFlag());
            snapshot.setDefaultSortNo(rule.getSortNo() == null ? (selectedQuestion.indexInRule() + 1) : (rule.getSortNo() * 100 + selectedQuestion.indexInRule() + 1));
            examPaperQuestionMapper.insert(snapshot);
            copySourceOptions(snapshot.getId(), sourceQuestion.getId());
        }
    }

    private List<SelectedRuleQuestion> selectQuestionsByRules(List<ExamPaperRuleEntity> rules, String randomSeed, boolean skipScoreMismatch) {
        Random random = new Random(Long.parseLong(randomSeed));
        List<SelectedRuleQuestion> selectedQuestions = new ArrayList<>();
        for (ExamPaperRuleEntity rule : rules) {
            List<QuestionItemEntity> sourceQuestions = questionItemMapper.selectList(
                    new LambdaQueryWrapper<QuestionItemEntity>()
                            .eq(QuestionItemEntity::getBankId, rule.getSourceBankId())
                            .eq(QuestionItemEntity::getQuestionType, rule.getQuestionType())
                            .eq(QuestionItemEntity::getStatus, 1)
                            .orderByAsc(QuestionItemEntity::getSortNo)
                            .orderByAsc(QuestionItemEntity::getId)
            );
            if (sourceQuestions == null || sourceQuestions.isEmpty()) {
                continue;
            }
            List<QuestionItemEntity> shuffledQuestions = new ArrayList<>(sourceQuestions);
            Collections.shuffle(shuffledQuestions, random);
            int limit = Math.min(rule.getQuestionCount() == null ? 0 : rule.getQuestionCount(), shuffledQuestions.size());
            List<QuestionItemEntity> pickedQuestions = shuffledQuestions.subList(0, limit);
            int actualScore = pickedQuestions.stream()
                    .map(QuestionItemEntity::getScore)
                    .filter(java.util.Objects::nonNull)
                    .mapToInt(Integer::intValue)
                    .sum();
            if (!skipScoreMismatch && rule.getExpectedScore() != null && actualScore != rule.getExpectedScore()) {
                throw new BizException(ErrorCodeEnum.PARAM_INVALID);
            }
            for (int i = 0; i < pickedQuestions.size(); i++) {
                selectedQuestions.add(new SelectedRuleQuestion(rule, pickedQuestions.get(i), i));
            }
        }
        return selectedQuestions;
    }

    private void copySourceOptions(Long paperQuestionId, Long sourceQuestionId) {
        List<QuestionOptionEntity> sourceOptions = questionOptionMapper.selectList(
                new LambdaQueryWrapper<QuestionOptionEntity>()
                        .eq(QuestionOptionEntity::getQuestionId, sourceQuestionId)
                        .orderByAsc(QuestionOptionEntity::getSortNo)
                        .orderByAsc(QuestionOptionEntity::getId)
        );
        if (sourceOptions == null || sourceOptions.isEmpty()) {
            return;
        }
        for (QuestionOptionEntity sourceOption : sourceOptions) {
            ExamPaperQuestionOptionEntity option = new ExamPaperQuestionOptionEntity();
            option.setPaperQuestionId(paperQuestionId);
            option.setOptionKey(sourceOption.getOptionKey());
            option.setOptionText(sourceOption.getOptionText());
            option.setSortNo(sourceOption.getSortNo());
            examPaperQuestionOptionMapper.insert(option);
        }
    }

    private void persistPublishHistory(ExamPaperEntity paper) {
        List<PaperRandomRuleSummaryVo> summaries = randomRuleSummaries(paper.getId());
        List<PaperRandomRuleResultVo> results = randomRuleResults(paper.getId());
        ExamPaperPublishHistoryEntity history = new ExamPaperPublishHistoryEntity();
        history.setPaperId(paper.getId());
        history.setVersionNo(paper.getVersionNo());
        history.setPublishStatus(paper.getPublishStatus());
        history.setRandomSeed(paper.getRandomSeed());
        history.setPublishTime(paper.getPublishedAt());
        history.setSummarySnapshot(writeSummarySnapshot(summaries));
        history.setResultSnapshot(writeResultSnapshot(results));
        examPaperPublishHistoryMapper.insert(history);
    }

    private String writeSummarySnapshot(List<PaperRandomRuleSummaryVo> summaries) {
        try {
            return objectMapper.writeValueAsString(summaries == null ? List.of() : summaries);
        } catch (JsonProcessingException exception) {
            throw new BizException(ErrorCodeEnum.SYSTEM_ERROR);
        }
    }

    private List<PaperRandomRuleSummaryVo> readSummarySnapshot(String summarySnapshot) {
        if (!StringUtils.hasText(summarySnapshot)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(summarySnapshot, new TypeReference<List<PaperRandomRuleSummaryVo>>() {
            });
        } catch (JsonProcessingException exception) {
            throw new BizException(ErrorCodeEnum.SYSTEM_ERROR);
        }
    }

    private String writeResultSnapshot(List<PaperRandomRuleResultVo> results) {
        try {
            return objectMapper.writeValueAsString(results == null ? List.of() : results);
        } catch (JsonProcessingException exception) {
            throw new BizException(ErrorCodeEnum.SYSTEM_ERROR);
        }
    }

    private List<PaperRandomRuleResultVo> readResultSnapshot(String resultSnapshot) {
        if (!StringUtils.hasText(resultSnapshot)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(resultSnapshot, new TypeReference<List<PaperRandomRuleResultVo>>() {
            });
        } catch (JsonProcessingException exception) {
            throw new BizException(ErrorCodeEnum.SYSTEM_ERROR);
        }
    }

    private record SelectedRuleQuestion(
            ExamPaperRuleEntity rule,
            QuestionItemEntity sourceQuestion,
            int indexInRule
    ) {
    }

    private boolean matchesRule(ExamPaperQuestionEntity snapshot, QuestionItemEntity sourceQuestion, ExamPaperRuleEntity rule) {
        if (snapshot == null || sourceQuestion == null || rule == null) {
            return snapshot != null
                    && rule != null
                    && java.util.Objects.equals(snapshot.getRuleId(), rule.getId());
        }
        if (java.util.Objects.equals(snapshot.getRuleId(), rule.getId())) {
            return true;
        }
        return java.util.Objects.equals(sourceQuestion.getBankId(), rule.getSourceBankId())
                && java.util.Objects.equals(snapshot.getQuestionType(), rule.getQuestionType());
    }
}
