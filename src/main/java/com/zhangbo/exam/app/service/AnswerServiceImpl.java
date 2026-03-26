package com.zhangbo.exam.app.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.app.dto.AnswerSaveDto;
import com.zhangbo.exam.app.dto.AnswerSubmitDto;
import com.zhangbo.exam.app.dto.H5ConfirmNextDto;
import com.zhangbo.exam.app.dto.H5StartAnswerDto;
import com.zhangbo.exam.app.dto.H5SubmitCurrentAnswerDto;
import com.zhangbo.exam.app.vo.AnswerResultVo;
import com.zhangbo.exam.app.vo.AnswerSubmitResultVo;
import com.zhangbo.exam.app.vo.CurrentSheetVo;
import com.zhangbo.exam.app.vo.H5AnswerResultVo;
import com.zhangbo.exam.app.vo.H5ConfirmNextVo;
import com.zhangbo.exam.app.vo.H5InteractiveQuestionVo;
import com.zhangbo.exam.app.vo.H5StartAnswerVo;
import com.zhangbo.exam.app.vo.H5SubmitCurrentAnswerVo;
import com.zhangbo.exam.app.vo.QuestionItemVo;
import com.zhangbo.exam.app.vo.QuestionOptionVo;
import com.zhangbo.exam.app.vo.QuestionnaireResultVo;
import com.zhangbo.exam.app.vo.StartExamVo;
import com.zhangbo.exam.common.constant.AuthConstants;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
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
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AnswerServiceImpl implements AnswerService {

    private final FeishuUserMapper feishuUserMapper;
    private final ExamSessionMapper examSessionMapper;
    private final ExamSessionReceiverMapper examSessionReceiverMapper;
    private final ExamPaperMapper examPaperMapper;
    private final ExamPaperQuestionMapper examPaperQuestionMapper;
    private final ExamPaperQuestionOptionMapper examPaperQuestionOptionMapper;
    private final AnswerSheetMapper answerSheetMapper;
    private final AnswerItemMapper answerItemMapper;
    private final AnswerAccessLogMapper answerAccessLogMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AnswerServiceImpl(FeishuUserMapper feishuUserMapper,
                             ExamSessionMapper examSessionMapper,
                             ExamSessionReceiverMapper examSessionReceiverMapper,
                             ExamPaperMapper examPaperMapper,
                             ExamPaperQuestionMapper examPaperQuestionMapper,
                             ExamPaperQuestionOptionMapper examPaperQuestionOptionMapper,
                             AnswerSheetMapper answerSheetMapper,
                             AnswerItemMapper answerItemMapper,
                             AnswerAccessLogMapper answerAccessLogMapper) {
        this.feishuUserMapper = feishuUserMapper;
        this.examSessionMapper = examSessionMapper;
        this.examSessionReceiverMapper = examSessionReceiverMapper;
        this.examPaperMapper = examPaperMapper;
        this.examPaperQuestionMapper = examPaperQuestionMapper;
        this.examPaperQuestionOptionMapper = examPaperQuestionOptionMapper;
        this.answerSheetMapper = answerSheetMapper;
        this.answerItemMapper = answerItemMapper;
        this.answerAccessLogMapper = answerAccessLogMapper;
    }

    @Override
    public StartExamVo start(String sessionCode) {
        SessionContext context = loadSessionContext(sessionCode);
        AnswerSheetEntity sheet = answerSheetMapper.selectOne(new LambdaQueryWrapper<AnswerSheetEntity>()
                .eq(AnswerSheetEntity::getSessionId, context.session().getId())
                .eq(AnswerSheetEntity::getUserId, context.user().getId())
                .last("LIMIT 1"));

        LocalDateTime now = LocalDateTime.now();
        List<ExamPaperQuestionEntity> questions = loadPaperQuestions(context.paper().getId());
        Map<Long, List<ExamPaperQuestionOptionEntity>> optionEntitiesByQuestionId = loadOptionEntitiesByQuestionId(questions);
        if (sheet == null) {
            sheet = new AnswerSheetEntity();
            sheet.setSessionId(context.session().getId());
            sheet.setPaperId(context.paper().getId());
            sheet.setReceiverId(context.receiver().getId());
            sheet.setUserId(context.user().getId());
            sheet.setStartTime(now);
            sheet.setDeadlineTime(now.plusMinutes(context.paper().getDurationMinutes() == null ? 0 : context.paper().getDurationMinutes()));
            sheet.setSheetStatus("answering");
            sheet.setObjectiveScore(0);
            sheet.setSubjectiveScore(0);
            sheet.setFinalScore(0);
            sheet.setCurrentVersion(1);
            sheet.setQuestionOrderSnapshot(writeJson(buildRandomQuestionOrder(questions)));
            sheet.setOptionOrderSnapshot(writeJson(buildRandomOptionOrder(optionEntitiesByQuestionId)));
            answerSheetMapper.insert(sheet);
        }

        updateReceiverStatus(context.receiver(), "answering", now);
        logAccess(sheet.getId(), context.session().getId(), context.user().getId(), "enter");

        List<QuestionItemVo> questionVos = loadQuestionVos(questions, optionEntitiesByQuestionId, sheet);
        return new StartExamVo(
                sheet.getId(),
                toText(sheet.getStartTime()),
                toText(sheet.getDeadlineTime()),
                context.paper().getDurationMinutes(),
                context.paper().getPaperMode(),
                questionVos
        );
    }

    @Override
    public H5StartAnswerVo h5Start(String sessionCode, H5StartAnswerDto startAnswerDto) {
        if (startAnswerDto == null
                || !StringUtils.hasText(startAnswerDto.name())
                || !StringUtils.hasText(startAnswerDto.mobile())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        ExamSessionEntity session = loadH5Session(sessionCode);
        if (!Objects.equals(session.getEnableH5Entry(), 1)) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_H5_ENTRY_DISABLED);
        }
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);
        AnswerSheetEntity existing = answerSheetMapper.selectOne(new LambdaQueryWrapper<AnswerSheetEntity>()
                .eq(AnswerSheetEntity::getSessionId, session.getId())
                .eq(AnswerSheetEntity::getEntryType, "h5")
                .eq(AnswerSheetEntity::getH5Mobile, startAnswerDto.mobile())
                .ge(AnswerSheetEntity::getStartTime, dayStart)
                .lt(AnswerSheetEntity::getStartTime, dayEnd)
                .last("LIMIT 1"));
        if (existing != null) {
            throw new BizException(ErrorCodeEnum.H5_MOBILE_DAILY_LIMIT_REACHED);
        }
        ExamPaperEntity paper = examPaperMapper.selectById(session.getPaperId());
        if (paper == null) {
            throw new BizException(ErrorCodeEnum.EXAM_PAPER_NOT_FOUND);
        }
        LocalDateTime now = LocalDateTime.now();
        AnswerSheetEntity sheet = new AnswerSheetEntity();
        sheet.setSessionId(session.getId());
        sheet.setPaperId(paper.getId());
        sheet.setReceiverId(null);
        sheet.setUserId(null);
        sheet.setEntryType("h5");
        sheet.setH5Name(startAnswerDto.name());
        sheet.setH5Mobile(startAnswerDto.mobile());
        sheet.setInteractiveMode(Objects.equals(session.getEnableSseTrialMode(), 1) ? 1 : 0);
        sheet.setCurrentQuestionIndex(0);
        sheet.setStartTime(now);
        sheet.setDeadlineTime(now.plusMinutes(paper.getDurationMinutes() == null ? 0 : paper.getDurationMinutes()));
        sheet.setSheetStatus("answering");
        sheet.setObjectiveScore(0);
        sheet.setSubjectiveScore(0);
        sheet.setFinalScore(0);
        sheet.setCurrentVersion(1);
        answerSheetMapper.insert(sheet);
        return new H5StartAnswerVo(
                sheet.getId(),
                sheet.getH5Name(),
                sheet.getH5Mobile(),
                toText(sheet.getStartTime()),
                toText(sheet.getDeadlineTime()),
                Objects.equals(sheet.getInteractiveMode(), 1)
        );
    }

    @Override
    public H5InteractiveQuestionVo h5CurrentQuestion(String sessionCode, Long sheetId) {
        H5SessionContext context = loadH5SessionContext(sessionCode, sheetId);
        AnswerSheetEntity sheet = ensureH5InteractiveSheet(context.sheet());
        if (shouldAutoSubmitTimeout(sheet)) {
            submitInternal(sheet, "timeout");
            throw new BizException(ErrorCodeEnum.ANSWER_SHEET_STATUS_INVALID);
        }
        List<ExamPaperQuestionEntity> questions = loadPaperQuestions(context.paper().getId());
        List<ExamPaperQuestionEntity> orderedQuestions = applyQuestionOrder(questions, sheet.getQuestionOrderSnapshot());
        int currentIndex = resolveCurrentQuestionIndex(sheet, orderedQuestions.size());
        ExamPaperQuestionEntity currentQuestion = orderedQuestions.get(currentIndex);
        List<ExamPaperQuestionOptionEntity> orderedOptions = applyOptionOrder(
                loadOptionEntitiesByQuestionId(questions).getOrDefault(currentQuestion.getId(), List.of()),
                currentQuestion.getId(),
                sheet.getOptionOrderSnapshot()
        );
        return new H5InteractiveQuestionVo(
                sheet.getId(),
                currentQuestion.getId(),
                currentIndex + 1,
                orderedQuestions.size(),
                currentQuestion.getQuestionType(),
                currentQuestion.getStemSnapshot(),
                currentQuestion.getScoreSnapshot(),
                orderedOptions.stream()
                        .map(option -> new QuestionOptionVo(option.getOptionKey(), option.getOptionText()))
                        .toList(),
                remainingSeconds(sheet)
        );
    }

    @Override
    public H5SubmitCurrentAnswerVo h5SubmitCurrentAnswer(H5SubmitCurrentAnswerDto submitCurrentAnswerDto) {
        if (submitCurrentAnswerDto == null
                || submitCurrentAnswerDto.sheetId() == null
                || submitCurrentAnswerDto.paperQuestionId() == null
                || !StringUtils.hasText(submitCurrentAnswerDto.sessionCode())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        H5SessionContext context = loadH5SessionContext(submitCurrentAnswerDto.sessionCode(), submitCurrentAnswerDto.sheetId());
        AnswerSheetEntity sheet = ensureH5InteractiveSheet(context.sheet());
        if (shouldAutoSubmitTimeout(sheet)) {
            submitInternal(sheet, "timeout");
            throw new BizException(ErrorCodeEnum.ANSWER_SHEET_STATUS_INVALID);
        }
        List<ExamPaperQuestionEntity> questions = loadPaperQuestions(context.paper().getId());
        List<ExamPaperQuestionEntity> orderedQuestions = applyQuestionOrder(questions, sheet.getQuestionOrderSnapshot());
        int currentIndex = resolveCurrentQuestionIndex(sheet, orderedQuestions.size());
        ExamPaperQuestionEntity currentQuestion = orderedQuestions.get(currentIndex);
        if (!Objects.equals(currentQuestion.getId(), submitCurrentAnswerDto.paperQuestionId())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        AnswerItemEntity answerItem = answerItemMapper.selectOne(new LambdaQueryWrapper<AnswerItemEntity>()
                .eq(AnswerItemEntity::getSheetId, sheet.getId())
                .eq(AnswerItemEntity::getPaperQuestionId, currentQuestion.getId())
                .last("LIMIT 1"));
        List<String> userAnswers = submitCurrentAnswerDto.userAnswer() == null ? List.of() : submitCurrentAnswerDto.userAnswer();
        ScoreResult scoreResult = scoreQuestion(currentQuestion, userAnswers);
        if (answerItem == null) {
            answerItem = new AnswerItemEntity();
            answerItem.setSheetId(sheet.getId());
            answerItem.setPaperQuestionId(currentQuestion.getId());
            answerItem.setQuestionType(StringUtils.hasText(submitCurrentAnswerDto.questionType())
                    ? submitCurrentAnswerDto.questionType()
                    : currentQuestion.getQuestionType());
            answerItem.setQuestionSortNo(currentIndex + 1);
            answerItem.setUserAnswer(writeJson(userAnswers));
            answerItem.setAutoScore(scoreResult.score());
            answerItem.setManualScore(0);
            answerItem.setFinalScore(scoreResult.score());
            answerItem.setCorrectFlag(scoreResult.correctFlag());
            answerItem.setAnsweredAt(LocalDateTime.now());
            answerItemMapper.insert(answerItem);
        } else {
            answerItem.setQuestionType(StringUtils.hasText(submitCurrentAnswerDto.questionType())
                    ? submitCurrentAnswerDto.questionType()
                    : currentQuestion.getQuestionType());
            answerItem.setQuestionSortNo(currentIndex + 1);
            answerItem.setUserAnswer(writeJson(userAnswers));
            answerItem.setAutoScore(scoreResult.score());
            answerItem.setFinalScore(scoreResult.score());
            answerItem.setCorrectFlag(scoreResult.correctFlag());
            answerItem.setAnsweredAt(LocalDateTime.now());
            answerItemMapper.updateById(answerItem);
        }
        return new H5SubmitCurrentAnswerVo(
                sheet.getId(),
                currentQuestion.getId(),
                readJson(currentQuestion.getCorrectAnswerSnapshot()),
                currentQuestion.getAnalysisSnapshot(),
                scoreResult.score(),
                currentIndex + 1 < orderedQuestions.size(),
                isManualQuestion(currentQuestion.getQuestionType())
        );
    }

    @Override
    public H5ConfirmNextVo h5ConfirmNext(H5ConfirmNextDto confirmNextDto) {
        if (confirmNextDto == null || confirmNextDto.sheetId() == null || !StringUtils.hasText(confirmNextDto.sessionCode())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        H5SessionContext context = loadH5SessionContext(confirmNextDto.sessionCode(), confirmNextDto.sheetId());
        AnswerSheetEntity sheet = ensureH5InteractiveSheet(context.sheet());
        List<ExamPaperQuestionEntity> questions = loadPaperQuestions(context.paper().getId());
        List<ExamPaperQuestionEntity> orderedQuestions = applyQuestionOrder(questions, sheet.getQuestionOrderSnapshot());
        int currentIndex = resolveCurrentQuestionIndex(sheet, orderedQuestions.size());
        ExamPaperQuestionEntity currentQuestion = orderedQuestions.get(currentIndex);
        AnswerItemEntity answerItem = answerItemMapper.selectOne(new LambdaQueryWrapper<AnswerItemEntity>()
                .eq(AnswerItemEntity::getSheetId, sheet.getId())
                .eq(AnswerItemEntity::getPaperQuestionId, currentQuestion.getId())
                .last("LIMIT 1"));
        if (answerItem == null) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        if (currentIndex + 1 >= orderedQuestions.size()) {
            submitInternal(sheet, "normal");
            return new H5ConfirmNextVo(sheet.getId(), currentIndex, false, true);
        }
        sheet.setCurrentQuestionIndex(currentIndex + 1);
        answerSheetMapper.updateById(sheet);
        return new H5ConfirmNextVo(sheet.getId(), sheet.getCurrentQuestionIndex(), true, false);
    }

    @Override
    public CurrentSheetVo current(String sessionCode) {
        SessionContext context = loadSessionContext(sessionCode);
        AnswerSheetEntity sheet = answerSheetMapper.selectOne(new LambdaQueryWrapper<AnswerSheetEntity>()
                .eq(AnswerSheetEntity::getSessionId, context.session().getId())
                .eq(AnswerSheetEntity::getUserId, context.user().getId())
                .last("LIMIT 1"));
        if (sheet == null) {
            return new CurrentSheetVo(null, "not_started", null, null, toText(LocalDateTime.now()), List.of());
        }
        if (shouldAutoSubmitTimeout(sheet)) {
            submitInternal(sheet, "timeout");
        }

        List<ExamPaperQuestionEntity> questions = loadPaperQuestions(context.paper().getId());
        Map<Long, List<ExamPaperQuestionOptionEntity>> optionEntitiesByQuestionId = loadOptionEntitiesByQuestionId(questions);
        if (!"timeout".equalsIgnoreCase(sheet.getSubmitType())) {
            logAccess(sheet.getId(), context.session().getId(), context.user().getId(), "resume");
        }
        return new CurrentSheetVo(
                sheet.getId(),
                sheet.getSheetStatus(),
                toText(sheet.getStartTime()),
                toText(sheet.getDeadlineTime()),
                toText(LocalDateTime.now()),
                loadQuestionVos(questions, optionEntitiesByQuestionId, sheet)
        );
    }

    @Override
    public H5AnswerResultVo h5Result(String sessionCode, Long sheetId) {
        H5SessionContext context = loadH5SessionContext(sessionCode, sheetId);
        AnswerSheetEntity sheet = context.sheet();
        if (!"h5".equalsIgnoreCase(sheet.getEntryType())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        return new H5AnswerResultVo(
                sheet.getId(),
                sheet.getH5Name(),
                sheet.getH5Mobile(),
                sheet.getSheetStatus(),
                sheet.getObjectiveScore(),
                sheet.getSubjectiveScore(),
                sheet.getFinalScore(),
                "reviewing".equalsIgnoreCase(sheet.getSheetStatus()),
                toText(sheet.getSubmitTime())
        );
    }

    @Override
    public Integer save(AnswerSaveDto saveDto) {
        AnswerSheetEntity sheet = answerSheetMapper.selectById(saveDto.sheetId());
        if (sheet == null) {
            throw new BizException(ErrorCodeEnum.ANSWER_SHEET_NOT_FOUND);
        }
        if (shouldAutoSubmitTimeout(sheet)) {
            submitInternal(sheet, "timeout");
            throw new BizException(ErrorCodeEnum.ANSWER_SHEET_STATUS_INVALID);
        }
        if (!"answering".equalsIgnoreCase(sheet.getSheetStatus()) && !"not_started".equalsIgnoreCase(sheet.getSheetStatus())) {
            throw new BizException(ErrorCodeEnum.ANSWER_SHEET_STATUS_INVALID);
        }

        int savedCount = 0;
        LocalDateTime now = LocalDateTime.now();
        for (AnswerSaveDto.AnswerItem answer : saveDto.answers()) {
            AnswerItemEntity existing = answerItemMapper.selectOne(new LambdaQueryWrapper<AnswerItemEntity>()
                    .eq(AnswerItemEntity::getSheetId, sheet.getId())
                    .eq(AnswerItemEntity::getPaperQuestionId, answer.paperQuestionId())
                    .last("LIMIT 1"));
            ExamPaperQuestionEntity question = examPaperQuestionMapper.selectById(answer.paperQuestionId());

            if (existing == null) {
                AnswerItemEntity entity = new AnswerItemEntity();
                entity.setSheetId(sheet.getId());
                entity.setPaperQuestionId(answer.paperQuestionId());
                entity.setQuestionType(answer.questionType());
                entity.setQuestionSortNo(resolveQuestionSortNo(sheet, question));
                entity.setUserAnswer(writeJson(answer.userAnswer()));
                entity.setAutoScore(0);
                entity.setManualScore(0);
                entity.setFinalScore(0);
                entity.setAnsweredAt(now);
                answerItemMapper.insert(entity);
            } else {
                existing.setQuestionType(answer.questionType());
                existing.setUserAnswer(writeJson(answer.userAnswer()));
                existing.setAnsweredAt(now);
                answerItemMapper.updateById(existing);
            }
            savedCount++;
        }
        return savedCount;
    }

    @Override
    public AnswerSubmitResultVo submit(AnswerSubmitDto submitDto) {
        AnswerSheetEntity sheet = answerSheetMapper.selectById(submitDto.sheetId());
        if (sheet == null) {
            throw new BizException(ErrorCodeEnum.ANSWER_SHEET_NOT_FOUND);
        }
        if (shouldAutoSubmitTimeout(sheet)) {
            return buildSubmitResult(submitInternal(sheet, "timeout"), hasManualReview(sheet.getPaperId()));
        }
        if ("finished".equalsIgnoreCase(sheet.getSheetStatus()) || "reviewing".equalsIgnoreCase(sheet.getSheetStatus())) {
            return buildSubmitResult(sheet, hasManualReview(sheet.getPaperId()));
        }

        return buildSubmitResult(submitInternal(sheet,
                StringUtils.hasText(submitDto.submitType()) ? submitDto.submitType() : "normal"),
                hasManualReview(sheet.getPaperId()));
    }

    @Override
    public AnswerResultVo result(String sessionCode) {
        SessionContext context = loadSessionContext(sessionCode);
        AnswerSheetEntity sheet = loadAnswerSheet(context);
        return new AnswerResultVo(
                sheet.getId(),
                sheet.getSheetStatus(),
                sheet.getObjectiveScore(),
                sheet.getSubjectiveScore(),
                sheet.getFinalScore(),
                sheet.getPassFlag() != null && sheet.getPassFlag() == 1,
                "reviewing".equalsIgnoreCase(sheet.getSheetStatus()),
                toText(sheet.getSubmitTime())
        );
    }

    @Override
    public QuestionnaireResultVo questionnaireResult(String sessionCode) {
        SessionContext context = loadSessionContext(sessionCode);
        if (context.paper() == null || !"questionnaire".equalsIgnoreCase(context.paper().getPaperMode())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        AnswerSheetEntity sheet = loadAnswerSheet(context);
        return new QuestionnaireResultVo(
                sheet.getId(),
                sheet.getSheetStatus(),
                sheet.getSubmitTime() != null,
                toText(sheet.getSubmitTime())
        );
    }

    private AnswerSheetEntity submitInternal(AnswerSheetEntity sheet, String submitType) {
        ExamPaperEntity paper = examPaperMapper.selectById(sheet.getPaperId());
        List<AnswerItemEntity> answerItems = answerItemMapper.selectList(new LambdaQueryWrapper<AnswerItemEntity>()
                .eq(AnswerItemEntity::getSheetId, sheet.getId()));
        List<ExamPaperQuestionEntity> questions = examPaperQuestionMapper.selectList(new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                .eq(ExamPaperQuestionEntity::getPaperId, sheet.getPaperId())
                .orderByAsc(ExamPaperQuestionEntity::getDefaultSortNo)
                .orderByAsc(ExamPaperQuestionEntity::getId));
        Map<Long, ExamPaperQuestionEntity> questionMap = questions.stream()
                .collect(Collectors.toMap(ExamPaperQuestionEntity::getId, question -> question));

        int objectiveScore = 0;
        for (AnswerItemEntity answerItem : answerItems) {
            ExamPaperQuestionEntity question = questionMap.get(answerItem.getPaperQuestionId());
            if (question == null) {
                continue;
            }
            ScoreResult scoreResult = scoreQuestion(question, readJson(answerItem.getUserAnswer()));
            answerItem.setAutoScore(scoreResult.score());
            answerItem.setFinalScore(scoreResult.score());
            answerItem.setCorrectFlag(scoreResult.correctFlag());
            answerItemMapper.updateById(answerItem);
            if (!isManualQuestion(question.getQuestionType())) {
                objectiveScore += scoreResult.score();
            }
        }

        boolean reviewPending = questions.stream().anyMatch(question -> isManualQuestion(question.getQuestionType()));
        int finalScore = objectiveScore;
        sheet.setObjectiveScore(objectiveScore);
        sheet.setSubjectiveScore(0);
        sheet.setFinalScore(finalScore);
        sheet.setSubmitType(submitType);
        sheet.setSubmitTime(LocalDateTime.now());
        sheet.setSheetStatus(reviewPending ? "reviewing" : "finished");
        sheet.setPassFlag(paper != null && paper.getPassScore() != null && finalScore >= paper.getPassScore() ? 1 : 0);
        answerSheetMapper.updateById(sheet);

        ExamSessionReceiverEntity receiver = examSessionReceiverMapper.selectById(sheet.getReceiverId());
        if (receiver != null) {
            updateReceiverStatus(receiver, "timeout".equalsIgnoreCase(sheet.getSubmitType()) ? "timeout" : "submitted", LocalDateTime.now());
        }
        logAccess(sheet.getId(), sheet.getSessionId(), sheet.getUserId(), "submit");
        return sheet;
    }

    private SessionContext loadSessionContext(String sessionCode) {
        if (!StringUtils.hasText(sessionCode)) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        String currentOpenId = resolveCurrentOpenId();
        FeishuUserEntity user = feishuUserMapper.selectOne(new LambdaQueryWrapper<FeishuUserEntity>()
                .eq(FeishuUserEntity::getOpenId, currentOpenId)
                .last("LIMIT 1"));
        if (user == null) {
            throw new BizException(ErrorCodeEnum.FEISHU_NOT_LOGIN);
        }
        ExamSessionEntity session = examSessionMapper.selectOne(new LambdaQueryWrapper<ExamSessionEntity>()
                .eq(ExamSessionEntity::getSessionCode, sessionCode)
                .last("LIMIT 1"));
        if (session == null) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_NOT_FOUND);
        }
        if ("draft".equalsIgnoreCase(session.getStatus())) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_NOT_PUBLISHED);
        }
        if ("closed".equalsIgnoreCase(session.getStatus()) || "finished".equalsIgnoreCase(session.getStatus())) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_CLOSED);
        }
        ExamSessionReceiverEntity receiver = examSessionReceiverMapper.selectOne(new LambdaQueryWrapper<ExamSessionReceiverEntity>()
                .eq(ExamSessionReceiverEntity::getSessionId, session.getId())
                .eq(ExamSessionReceiverEntity::getUserId, user.getId())
                .last("LIMIT 1"));
        if (receiver == null) {
            throw new BizException(ErrorCodeEnum.EXAM_RECEIVER_NOT_MATCH);
        }
        ExamPaperEntity paper = examPaperMapper.selectById(session.getPaperId());
        return new SessionContext(user, session, receiver, paper);
    }

    private ExamSessionEntity loadH5Session(String sessionCode) {
        if (!StringUtils.hasText(sessionCode)) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        ExamSessionEntity session = examSessionMapper.selectOne(new LambdaQueryWrapper<ExamSessionEntity>()
                .eq(ExamSessionEntity::getSessionCode, sessionCode)
                .last("LIMIT 1"));
        if (session == null) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_NOT_FOUND);
        }
        if ("draft".equalsIgnoreCase(session.getStatus())) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_NOT_PUBLISHED);
        }
        if ("closed".equalsIgnoreCase(session.getStatus()) || "finished".equalsIgnoreCase(session.getStatus())) {
            throw new BizException(ErrorCodeEnum.EXAM_SESSION_CLOSED);
        }
        return session;
    }

    private H5SessionContext loadH5SessionContext(String sessionCode, Long sheetId) {
        ExamSessionEntity session = loadH5Session(sessionCode);
        AnswerSheetEntity sheet = answerSheetMapper.selectById(sheetId);
        if (sheet == null || !Objects.equals(sheet.getSessionId(), session.getId())) {
            throw new BizException(ErrorCodeEnum.ANSWER_SHEET_NOT_FOUND);
        }
        ExamPaperEntity paper = examPaperMapper.selectById(session.getPaperId());
        if (paper == null) {
            throw new BizException(ErrorCodeEnum.EXAM_PAPER_NOT_FOUND);
        }
        return new H5SessionContext(session, sheet, paper);
    }

    private AnswerSheetEntity ensureH5InteractiveSheet(AnswerSheetEntity sheet) {
        if (!"h5".equalsIgnoreCase(sheet.getEntryType()) || !Objects.equals(sheet.getInteractiveMode(), 1)) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        if ("finished".equalsIgnoreCase(sheet.getSheetStatus()) || "reviewing".equalsIgnoreCase(sheet.getSheetStatus())) {
            throw new BizException(ErrorCodeEnum.ANSWER_SHEET_STATUS_INVALID);
        }
        return sheet;
    }

    private AnswerSheetEntity loadAnswerSheet(SessionContext context) {
        AnswerSheetEntity sheet = answerSheetMapper.selectOne(new LambdaQueryWrapper<AnswerSheetEntity>()
                .eq(AnswerSheetEntity::getSessionId, context.session().getId())
                .eq(AnswerSheetEntity::getUserId, context.user().getId())
                .last("LIMIT 1"));
        if (sheet == null) {
            throw new BizException(ErrorCodeEnum.ANSWER_SHEET_NOT_FOUND);
        }
        return sheet;
    }

    private String resolveCurrentOpenId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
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

    private List<ExamPaperQuestionEntity> loadPaperQuestions(Long paperId) {
        return examPaperQuestionMapper.selectList(new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                .eq(ExamPaperQuestionEntity::getPaperId, paperId)
                .orderByAsc(ExamPaperQuestionEntity::getDefaultSortNo)
                .orderByAsc(ExamPaperQuestionEntity::getId));
    }

    private Map<Long, List<ExamPaperQuestionOptionEntity>> loadOptionEntitiesByQuestionId(List<ExamPaperQuestionEntity> questions) {
        if (questions.isEmpty()) {
            return Map.of();
        }
        return examPaperQuestionOptionMapper.selectList(
                        new LambdaQueryWrapper<ExamPaperQuestionOptionEntity>()
                                .in(ExamPaperQuestionOptionEntity::getPaperQuestionId,
                                        questions.stream().map(ExamPaperQuestionEntity::getId).toList())
                                .orderByAsc(ExamPaperQuestionOptionEntity::getSortNo)
                                .orderByAsc(ExamPaperQuestionOptionEntity::getId)
                ).stream()
                .collect(Collectors.groupingBy(
                        ExamPaperQuestionOptionEntity::getPaperQuestionId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }

    private List<QuestionItemVo> loadQuestionVos(List<ExamPaperQuestionEntity> sourceQuestions,
                                                 Map<Long, List<ExamPaperQuestionOptionEntity>> optionEntitiesByQuestionId,
                                                 AnswerSheetEntity sheet) {
        List<ExamPaperQuestionEntity> orderedQuestions = applyQuestionOrder(sourceQuestions, sheet.getQuestionOrderSnapshot());
        Map<Long, List<QuestionOptionVo>> optionsByQuestionId = orderedQuestions.stream()
                .collect(Collectors.toMap(
                        ExamPaperQuestionEntity::getId,
                        question -> applyOptionOrder(
                                optionEntitiesByQuestionId.getOrDefault(question.getId(), List.of()),
                                question.getId(),
                                sheet.getOptionOrderSnapshot()
                        ).stream()
                                .map(option -> new QuestionOptionVo(option.getOptionKey(), option.getOptionText()))
                                .toList(),
                        (left, right) -> right,
                        LinkedHashMap::new
                ));

        Map<Long, List<String>> answersByQuestionId = sheet.getId() == null ? Map.of() : answerItemMapper.selectList(
                        new LambdaQueryWrapper<AnswerItemEntity>().eq(AnswerItemEntity::getSheetId, sheet.getId())
                ).stream()
                .collect(Collectors.toMap(
                        AnswerItemEntity::getPaperQuestionId,
                        item -> readJson(item.getUserAnswer()),
                        (left, right) -> right
                ));

        return orderedQuestions.stream()
                .map(question -> new QuestionItemVo(
                        question.getId(),
                        question.getQuestionType(),
                        question.getDefaultSortNo(),
                        question.getStemSnapshot(),
                        question.getScoreSnapshot(),
                        question.getRequiredFlag() != null && question.getRequiredFlag() == 1,
                        optionsByQuestionId.getOrDefault(question.getId(), List.of()),
                        answersByQuestionId.getOrDefault(question.getId(), List.of())
                ))
                .toList();
    }

    private List<Long> buildRandomQuestionOrder(List<ExamPaperQuestionEntity> questions) {
        List<Long> questionIds = new ArrayList<>(questions.stream().map(ExamPaperQuestionEntity::getId).toList());
        Collections.shuffle(questionIds);
        return questionIds;
    }

    private Map<Long, List<String>> buildRandomOptionOrder(Map<Long, List<ExamPaperQuestionOptionEntity>> optionEntitiesByQuestionId) {
        Map<Long, List<String>> result = new LinkedHashMap<>();
        optionEntitiesByQuestionId.forEach((questionId, options) -> {
            List<String> optionKeys = new ArrayList<>(options.stream().map(ExamPaperQuestionOptionEntity::getOptionKey).toList());
            Collections.shuffle(optionKeys);
            result.put(questionId, optionKeys);
        });
        return result;
    }

    private List<ExamPaperQuestionEntity> applyQuestionOrder(List<ExamPaperQuestionEntity> sourceQuestions, String snapshot) {
        if (!StringUtils.hasText(snapshot)) {
            return sourceQuestions;
        }
        List<Long> orderedIds = readJsonLongList(snapshot);
        Map<Long, ExamPaperQuestionEntity> questionMap = sourceQuestions.stream()
                .collect(Collectors.toMap(ExamPaperQuestionEntity::getId, question -> question));
        List<ExamPaperQuestionEntity> orderedQuestions = orderedIds.stream()
                .map(questionMap::get)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toCollection(ArrayList::new));
        sourceQuestions.stream()
                .filter(question -> orderedQuestions.stream().noneMatch(existing -> existing.getId().equals(question.getId())))
                .forEach(orderedQuestions::add);
        return orderedQuestions;
    }

    private List<ExamPaperQuestionOptionEntity> applyOptionOrder(List<ExamPaperQuestionOptionEntity> sourceOptions,
                                                                 Long questionId,
                                                                 String snapshot) {
        if (!StringUtils.hasText(snapshot) || sourceOptions.isEmpty()) {
            return sourceOptions;
        }
        Map<Long, List<String>> optionOrderMap = readJsonOptionOrderMap(snapshot);
        List<String> orderedKeys = optionOrderMap.get(questionId);
        if (orderedKeys == null || orderedKeys.isEmpty()) {
            return sourceOptions;
        }
        Map<String, ExamPaperQuestionOptionEntity> optionMap = sourceOptions.stream()
                .collect(Collectors.toMap(ExamPaperQuestionOptionEntity::getOptionKey, option -> option));
        List<ExamPaperQuestionOptionEntity> orderedOptions = orderedKeys.stream()
                .map(optionMap::get)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toCollection(ArrayList::new));
        sourceOptions.stream()
                .filter(option -> orderedOptions.stream().noneMatch(existing -> existing.getOptionKey().equals(option.getOptionKey())))
                .forEach(orderedOptions::add);
        return orderedOptions;
    }

    private void updateReceiverStatus(ExamSessionReceiverEntity receiver, String answerStatus, LocalDateTime now) {
        receiver.setAnswerStatus(answerStatus);
        receiver.setLastEnterTime(now);
        examSessionReceiverMapper.updateById(receiver);
    }

    private boolean shouldAutoSubmitTimeout(AnswerSheetEntity sheet) {
        if (sheet.getDeadlineTime() == null) {
            return false;
        }
        if ("finished".equalsIgnoreCase(sheet.getSheetStatus()) || "reviewing".equalsIgnoreCase(sheet.getSheetStatus())) {
            return false;
        }
        return LocalDateTime.now().isAfter(sheet.getDeadlineTime());
    }

    private Integer resolveQuestionSortNo(AnswerSheetEntity sheet, ExamPaperQuestionEntity question) {
        if (question == null) {
            return 0;
        }
        if (StringUtils.hasText(sheet.getQuestionOrderSnapshot())) {
            List<Long> orderedIds = readJsonLongList(sheet.getQuestionOrderSnapshot());
            int index = orderedIds.indexOf(question.getId());
            if (index >= 0) {
                return index + 1;
            }
        }
        return question.getDefaultSortNo() == null ? 0 : question.getDefaultSortNo();
    }

    private int resolveCurrentQuestionIndex(AnswerSheetEntity sheet, int totalQuestionCount) {
        int currentIndex = sheet.getCurrentQuestionIndex() == null ? 0 : sheet.getCurrentQuestionIndex();
        if (currentIndex < 0 || currentIndex >= totalQuestionCount) {
            throw new BizException(ErrorCodeEnum.ANSWER_SHEET_STATUS_INVALID);
        }
        return currentIndex;
    }

    private long remainingSeconds(AnswerSheetEntity sheet) {
        if (sheet.getDeadlineTime() == null) {
            return 0L;
        }
        return Math.max(0L, java.time.Duration.between(LocalDateTime.now(), sheet.getDeadlineTime()).getSeconds());
    }

    private void logAccess(Long sheetId, Long sessionId, Long userId, String eventType) {
        AnswerAccessLogEntity logEntity = new AnswerAccessLogEntity();
        logEntity.setSheetId(sheetId);
        logEntity.setSessionId(sessionId);
        logEntity.setUserId(userId);
        logEntity.setEventType(eventType);
        logEntity.setCreatedAt(LocalDateTime.now());
        answerAccessLogMapper.insert(logEntity);
    }

    private boolean hasManualReview(Long paperId) {
        return examPaperQuestionMapper.selectList(new LambdaQueryWrapper<ExamPaperQuestionEntity>()
                        .eq(ExamPaperQuestionEntity::getPaperId, paperId))
                .stream()
                .anyMatch(question -> isManualQuestion(question.getQuestionType()));
    }

    private boolean isManualQuestion(String questionType) {
        return "subjective".equalsIgnoreCase(questionType) || "blank".equalsIgnoreCase(questionType);
    }

    private AnswerSubmitResultVo buildSubmitResult(AnswerSheetEntity sheet, boolean reviewPending) {
        return new AnswerSubmitResultVo(
                sheet.getId(),
                sheet.getSheetStatus(),
                sheet.getObjectiveScore(),
                sheet.getSubjectiveScore(),
                sheet.getFinalScore(),
                sheet.getPassFlag() != null && sheet.getPassFlag() == 1,
                reviewPending
        );
    }

    private ScoreResult scoreQuestion(ExamPaperQuestionEntity question, List<String> userAnswers) {
        if (isManualQuestion(question.getQuestionType())) {
            return new ScoreResult(0, null);
        }
        List<String> correctAnswers = readJson(question.getCorrectAnswerSnapshot());
        Set<String> correctSet = Set.copyOf(correctAnswers);
        Set<String> userSet = Set.copyOf(userAnswers);
        int score = 0;
        Integer correctFlag = 0;

        if ("single".equalsIgnoreCase(question.getQuestionType()) || "judge".equalsIgnoreCase(question.getQuestionType())) {
            if (userAnswers.size() == 1 && correctAnswers.size() == 1 && correctAnswers.get(0).equals(userAnswers.get(0))) {
                score = question.getScoreSnapshot() == null ? 0 : question.getScoreSnapshot();
                correctFlag = 1;
            }
            return new ScoreResult(score, correctFlag);
        }

        if ("multiple".equalsIgnoreCase(question.getQuestionType())) {
            if (userSet.isEmpty()) {
                return new ScoreResult(0, 0);
            }
            Set<String> wrongSelected = userSet.stream()
                    .filter(answer -> !correctSet.contains(answer))
                    .collect(Collectors.toSet());
            if (!wrongSelected.isEmpty()) {
                return new ScoreResult(0, 0);
            }
            if (userSet.size() == correctSet.size()) {
                return new ScoreResult(question.getScoreSnapshot() == null ? 0 : question.getScoreSnapshot(), 1);
            }
            int fullScore = question.getScoreSnapshot() == null ? 0 : question.getScoreSnapshot();
            int partialScore = (int) Math.floor((double) fullScore * userSet.size() / correctSet.size());
            return new ScoreResult(partialScore, 0);
        }

        return new ScoreResult(0, 0);
    }

    private List<String> readJson(String value) {
        if (!StringUtils.hasText(value)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(value, new TypeReference<>() {
            });
        } catch (JsonProcessingException exception) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
    }

    private List<Long> readJsonLongList(String value) {
        if (!StringUtils.hasText(value)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(value, new TypeReference<>() {
            });
        } catch (JsonProcessingException exception) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
    }

    private Map<Long, List<String>> readJsonOptionOrderMap(String value) {
        if (!StringUtils.hasText(value)) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(value, new TypeReference<>() {
            });
        } catch (JsonProcessingException exception) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value == null ? List.of() : value);
        } catch (JsonProcessingException exception) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
    }

    private String toText(LocalDateTime time) {
        return time == null ? null : time.toString();
    }

    private record SessionContext(
            FeishuUserEntity user,
            ExamSessionEntity session,
            ExamSessionReceiverEntity receiver,
            ExamPaperEntity paper
    ) {
    }

    private record H5SessionContext(
            ExamSessionEntity session,
            AnswerSheetEntity sheet,
            ExamPaperEntity paper
    ) {
    }

    private record ScoreResult(int score, Integer correctFlag) {
    }
}
