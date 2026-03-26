package com.zhangbo.exam.domain.question.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhangbo.exam.admin.dto.ImportJobErrorQueryDto;
import com.zhangbo.exam.admin.dto.ImportJobBatchRetryDto;
import com.zhangbo.exam.admin.dto.ImportJobQueryDto;
import com.zhangbo.exam.admin.dto.QuestionBankQueryDto;
import com.zhangbo.exam.admin.dto.QuestionBankQuestionQueryDto;
import com.zhangbo.exam.admin.dto.QuestionBankQuestionSaveDto;
import com.zhangbo.exam.admin.dto.QuestionBankSaveDto;
import com.zhangbo.exam.admin.vo.ImportJobErrorItemVo;
import com.zhangbo.exam.admin.vo.ImportJobErrorExportResultVo;
import com.zhangbo.exam.admin.vo.ImportJobBatchRetryResultVo;
import com.zhangbo.exam.admin.vo.ImportJobDetailVo;
import com.zhangbo.exam.admin.vo.ImportJobListItemVo;
import com.zhangbo.exam.admin.vo.QuestionBankDetailVo;
import com.zhangbo.exam.admin.vo.QuestionBankImportResultVo;
import com.zhangbo.exam.admin.vo.QuestionBankImportTaskSubmitVo;
import com.zhangbo.exam.admin.vo.QuestionBankListItemVo;
import com.zhangbo.exam.admin.vo.QuestionBankQuestionItemVo;
import com.zhangbo.exam.admin.vo.QuestionBankQuestionOptionVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
import com.zhangbo.exam.domain.category.mapper.DictCategoryMapper;
import com.zhangbo.exam.domain.question.entity.QuestionBankEntity;
import com.zhangbo.exam.domain.question.entity.ImportJobEntity;
import com.zhangbo.exam.domain.question.entity.ImportJobErrorEntity;
import com.zhangbo.exam.domain.question.entity.QuestionItemEntity;
import com.zhangbo.exam.domain.question.entity.QuestionOptionEntity;
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.question.mapper.ImportJobErrorMapper;
import com.zhangbo.exam.domain.question.mapper.ImportJobMapper;
import com.zhangbo.exam.domain.question.mapper.QuestionBankMapper;
import com.zhangbo.exam.domain.question.mapper.QuestionItemMapper;
import com.zhangbo.exam.domain.question.mapper.QuestionOptionMapper;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Arrays;
import java.util.function.Function;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

@Service
public class QuestionBankServiceImpl implements QuestionBankService {

    private static final int MAX_IMPORT_RETRY_COUNT = 3;

    private final QuestionBankMapper questionBankMapper;
    private final QuestionItemMapper questionItemMapper;
    private final QuestionOptionMapper questionOptionMapper;
    private final DictCategoryMapper dictCategoryMapper;
    private final ImportJobMapper importJobMapper;
    private final ImportJobErrorMapper importJobErrorMapper;
    private final Executor questionBankImportExecutor;
    private final ReportExportJobLogMapper reportExportJobLogMapper;

    public QuestionBankServiceImpl(QuestionBankMapper questionBankMapper,
                                   QuestionItemMapper questionItemMapper,
                                   QuestionOptionMapper questionOptionMapper,
                                   DictCategoryMapper dictCategoryMapper,
                                   ImportJobMapper importJobMapper,
                                   ImportJobErrorMapper importJobErrorMapper,
                                   @Qualifier("questionBankImportExecutor") Executor questionBankImportExecutor,
                                   ReportExportJobLogMapper reportExportJobLogMapper) {
        this.questionBankMapper = questionBankMapper;
        this.questionItemMapper = questionItemMapper;
        this.questionOptionMapper = questionOptionMapper;
        this.dictCategoryMapper = dictCategoryMapper;
        this.importJobMapper = importJobMapper;
        this.importJobErrorMapper = importJobErrorMapper;
        this.questionBankImportExecutor = questionBankImportExecutor;
        this.reportExportJobLogMapper = reportExportJobLogMapper;
    }

    @Override
    public PageResponse<QuestionBankListItemVo> list(QuestionBankQueryDto queryDto) {
        Page<QuestionBankEntity> page = new Page<>(
                queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto.pageSize() == null ? 20 : queryDto.pageSize()
        );
        LambdaQueryWrapper<QuestionBankEntity> wrapper = new LambdaQueryWrapper<QuestionBankEntity>()
                .like(StringUtils.hasText(queryDto.keyword()), QuestionBankEntity::getBankName, queryDto.keyword())
                .eq(StringUtils.hasText(queryDto.bankType()), QuestionBankEntity::getBankType, queryDto.bankType())
                .orderByDesc(QuestionBankEntity::getId);
        Page<QuestionBankEntity> resultPage = questionBankMapper.selectPage(page, wrapper);
        List<QuestionBankListItemVo> records = resultPage.getRecords().stream()
                .map(bank -> new QuestionBankListItemVo(
                        bank.getId(),
                        bank.getBankName(),
                        bank.getBankType(),
                        bank.getSourceType(),
                        bank.getStatus()
                ))
                .toList();
        return new PageResponse<>(resolveBankPageTotal(resultPage.getTotal(), wrapper, records.size()), records);
    }

    @Override
    public QuestionBankDetailVo detail(Long bankId) {
        QuestionBankEntity bank = requireBank(bankId);
        List<QuestionItemEntity> questions = questionItemMapper.selectList(
                new LambdaQueryWrapper<QuestionItemEntity>()
                        .eq(QuestionItemEntity::getBankId, bankId)
                        .orderByAsc(QuestionItemEntity::getSortNo)
                        .orderByAsc(QuestionItemEntity::getId)
        );
        Map<Long, List<QuestionBankQuestionOptionVo>> optionMap = loadQuestionOptionMap(
                questions.stream().map(QuestionItemEntity::getId).toList()
        );
        List<QuestionBankQuestionItemVo> questionItems = questions.stream()
                .map(question -> new QuestionBankQuestionItemVo(
                        question.getId(),
                        question.getQuestionType(),
                        question.getStem(),
                        question.getCorrectAnswer(),
                        question.getAnalysis(),
                        question.getScore(),
                        question.getCategoryId(),
                        question.getRequiredFlag(),
                        question.getSortNo(),
                        optionMap.getOrDefault(question.getId(), List.of())
                ))
                .toList();
        return new QuestionBankDetailVo(
                bank.getId(),
                bank.getBankName(),
                bank.getBankType(),
                bank.getSourceType(),
                bank.getStatus(),
                questionItems
        );
    }

    @Override
    public PageResponse<QuestionBankQuestionItemVo> listQuestions(QuestionBankQuestionQueryDto queryDto) {
        requireBank(queryDto.bankId());
        Page<QuestionItemEntity> page = new Page<>(
                queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto.pageSize() == null ? 10 : queryDto.pageSize()
        );
        LambdaQueryWrapper<QuestionItemEntity> wrapper = new LambdaQueryWrapper<QuestionItemEntity>()
                .eq(QuestionItemEntity::getBankId, queryDto.bankId())
                .orderByAsc(QuestionItemEntity::getSortNo)
                .orderByAsc(QuestionItemEntity::getId);
        Page<QuestionItemEntity> resultPage = questionItemMapper.selectPage(page, wrapper);
        Map<Long, List<QuestionBankQuestionOptionVo>> optionMap = loadQuestionOptionMap(
                resultPage.getRecords().stream().map(QuestionItemEntity::getId).toList()
        );
        List<QuestionBankQuestionItemVo> records = resultPage.getRecords().stream()
                .map(question -> new QuestionBankQuestionItemVo(
                        question.getId(),
                        question.getQuestionType(),
                        question.getStem(),
                        question.getCorrectAnswer(),
                        question.getAnalysis(),
                        question.getScore(),
                        question.getCategoryId(),
                        question.getRequiredFlag(),
                        question.getSortNo(),
                        optionMap.getOrDefault(question.getId(), List.of())
                ))
                .toList();
        return new PageResponse<>(resolveQuestionPageTotal(resultPage.getTotal(), wrapper, records.size()), records);
    }

    @Override
    public Long save(QuestionBankSaveDto saveDto) {
        if (saveDto.id() == null) {
            QuestionBankEntity entity = new QuestionBankEntity();
            entity.setBankName(saveDto.bankName());
            entity.setBankType(saveDto.bankType());
            entity.setSourceType(saveDto.sourceType());
            entity.setStatus(saveDto.status());
            questionBankMapper.insert(entity);
            insertOperationLog("question_bank", entity.getId(), "save",
                    "{\"bankType\":\"" + sanitizeLogValue(entity.getBankType()) + "\",\"sourceType\":\"" + sanitizeLogValue(entity.getSourceType()) + "\"}");
            return entity.getId();
        }
        QuestionBankEntity existing = requireBank(saveDto.id());
        existing.setBankName(saveDto.bankName());
        existing.setBankType(saveDto.bankType());
        existing.setSourceType(saveDto.sourceType());
        existing.setStatus(saveDto.status());
        questionBankMapper.updateById(existing);
        insertOperationLog("question_bank", existing.getId(), "save",
                "{\"bankType\":\"" + sanitizeLogValue(existing.getBankType()) + "\",\"sourceType\":\"" + sanitizeLogValue(existing.getSourceType()) + "\"}");
        return existing.getId();
    }

    @Override
    public Integer saveQuestions(QuestionBankQuestionSaveDto saveDto) {
        QuestionBankEntity bank = requireBank(saveDto.bankId());
        List<QuestionItemEntity> existingQuestions = questionItemMapper.selectList(
                new LambdaQueryWrapper<QuestionItemEntity>().eq(QuestionItemEntity::getBankId, bank.getId())
        );
        List<Long> existingQuestionIds = existingQuestions.stream().map(QuestionItemEntity::getId).toList();
        if (!existingQuestionIds.isEmpty()) {
            questionOptionMapper.delete(new LambdaQueryWrapper<QuestionOptionEntity>()
                    .in(QuestionOptionEntity::getQuestionId, existingQuestionIds));
        }
        questionItemMapper.delete(new LambdaQueryWrapper<QuestionItemEntity>()
                .eq(QuestionItemEntity::getBankId, bank.getId()));
        if (saveDto.questions() == null || saveDto.questions().isEmpty()) {
            return 0;
        }
        for (QuestionBankQuestionSaveDto.QuestionItem question : saveDto.questions()) {
            QuestionItemEntity entity = new QuestionItemEntity();
            entity.setBankId(bank.getId());
            entity.setQuestionType(question.questionType());
            entity.setStem(question.stem());
            entity.setCorrectAnswer(question.correctAnswer());
            entity.setAnalysis(question.analysis());
            entity.setScore(question.score());
            entity.setCategoryId(question.categoryId());
            entity.setRequiredFlag(question.requiredFlag());
            entity.setSortNo(question.sortNo());
            entity.setStatus(1);
            questionItemMapper.insert(entity);
            if (question.options() == null || question.options().isEmpty()) {
                continue;
            }
            for (QuestionBankQuestionSaveDto.OptionItem option : question.options()) {
                QuestionOptionEntity optionEntity = new QuestionOptionEntity();
                optionEntity.setQuestionId(entity.getId());
                optionEntity.setOptionKey(option.optionKey());
                optionEntity.setOptionText(option.optionText());
                optionEntity.setSortNo(option.sortNo());
                questionOptionMapper.insert(optionEntity);
            }
        }
        insertOperationLog("question_bank", bank.getId(), "save_questions",
                "{\"questionCount\":" + saveDto.questions().size() + "}");
        return saveDto.questions().size();
    }

    @Override
    public QuestionBankImportResultVo importQuestionsFromFile(String bankName, String bankType, MultipartFile file) {
        validateImportRequest(bankName, bankType, file);
        String originalFilename = file.getOriginalFilename();
        String sourceType = resolveSourceType(originalFilename);
        byte[] fileBytes = readFileBytes(file);
        ImportJobEntity importJob = createImportJob(originalFilename, sourceType, bankName, bankType, fileBytes, null, 0);
        QuestionBankImportResultVo result = executeImportJob(bankName, bankType, sourceType, fileBytes, importJob);
        if (result.bankId() != null) {
            insertOperationLog("question_bank", result.bankId(), "import",
                    "{\"jobId\":" + result.jobId() + ",\"importedCount\":" + result.importedCount() + ",\"failedCount\":" + result.failedCount() + "}");
        }
        return result;
    }

    @Override
    public QuestionBankImportTaskSubmitVo submitImportTask(String bankName, String bankType, MultipartFile file) {
        validateImportRequest(bankName, bankType, file);
        String originalFilename = file.getOriginalFilename();
        String sourceType = resolveSourceType(originalFilename);
        byte[] fileBytes = readFileBytes(file);
        ImportJobEntity importJob = createImportJob(originalFilename, sourceType, bankName, bankType, fileBytes, null, 0);
        insertOperationLog("import_job", importJob.getId(), "submit",
                "{\"bankName\":\"" + sanitizeLogValue(bankName) + "\",\"bankType\":\"" + sanitizeLogValue(bankType) + "\"}");
        questionBankImportExecutor.execute(() -> {
            try {
                executeImportJob(bankName, bankType, sourceType, fileBytes, importJob);
            } catch (Exception exception) {
                persistImportErrors(importJob.getId(), List.of(
                        new QuestionBankImportResultVo.ImportErrorItem(0, "system", "导入任务执行失败")
                ));
                finishImportJob(importJob, 0, 0, 1, "failed");
            }
        });
        return new QuestionBankImportTaskSubmitVo(importJob.getId(), "processing");
    }

    @Override
    public QuestionBankImportTaskSubmitVo retryImportJob(Long jobId) {
        ImportJobEntity importJob = importJobMapper.selectById(jobId);
        if (importJob == null) {
            throw new BizException(ErrorCodeEnum.IMPORT_JOB_NOT_FOUND);
        }
        if (!"failed".equals(importJob.getJobStatus())) {
            throw new BizException(ErrorCodeEnum.IMPORT_JOB_STATUS_INVALID);
        }
        if (importJob.getFileContent() == null || importJob.getFileContent().length == 0
                || !StringUtils.hasText(importJob.getBankName())
                || !StringUtils.hasText(importJob.getBankType())
                || !StringUtils.hasText(importJob.getFileType())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        if (importJob.getRetryCount() != null && importJob.getRetryCount() >= MAX_IMPORT_RETRY_COUNT) {
            throw new BizException(ErrorCodeEnum.IMPORT_JOB_RETRY_LIMIT_REACHED);
        }
        ImportJobEntity retryJob = createImportJob(
                importJob.getFileName(),
                importJob.getFileType(),
                importJob.getBankName(),
                importJob.getBankType(),
                importJob.getFileContent(),
                importJob.getId(),
                (importJob.getRetryCount() == null ? 0 : importJob.getRetryCount()) + 1
        );
        insertOperationLog("import_job", retryJob.getId(), "retry",
                "{\"retryFromJobId\":" + importJob.getId() + "}");
        questionBankImportExecutor.execute(() -> {
            try {
                executeImportJob(importJob.getBankName(), importJob.getBankType(), importJob.getFileType(), importJob.getFileContent(), retryJob);
            } catch (Exception exception) {
                persistImportErrors(retryJob.getId(), List.of(
                        new QuestionBankImportResultVo.ImportErrorItem(0, "system", "导入任务执行失败")
                ));
                finishImportJob(retryJob, 0, 0, 1, "failed");
            }
        });
        return new QuestionBankImportTaskSubmitVo(retryJob.getId(), "processing");
    }

    @Override
    public ImportJobBatchRetryResultVo batchRetryImportJobs(ImportJobBatchRetryDto retryDto) {
        if (retryDto == null || retryDto.jobIds() == null || retryDto.jobIds().isEmpty()) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        List<ImportJobBatchRetryResultVo.BatchRetryItemVo> items = new ArrayList<>();
        int submittedCount = 0;
        for (Long jobId : retryDto.jobIds().stream().filter(Objects::nonNull).distinct().toList()) {
            try {
                QuestionBankImportTaskSubmitVo result = retryImportJob(jobId);
                items.add(new ImportJobBatchRetryResultVo.BatchRetryItemVo(
                        jobId,
                        result.jobId(),
                        true,
                        result.jobStatus(),
                        null
                ));
                submittedCount++;
            } catch (BizException exception) {
                items.add(new ImportJobBatchRetryResultVo.BatchRetryItemVo(
                        jobId,
                        null,
                        false,
                        null,
                        exception.getMessage()
                ));
            }
        }
        return new ImportJobBatchRetryResultVo(
                items.size(),
                submittedCount,
                items.size() - submittedCount,
                items
        );
    }

    @Override
    public QuestionBankImportResultVo getImportResult(Long jobId) {
        ImportJobEntity importJob = importJobMapper.selectById(jobId);
        if (importJob == null) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        QuestionBankEntity bank = questionBankMapper.selectOne(
                new LambdaQueryWrapper<QuestionBankEntity>().eq(QuestionBankEntity::getImportJobId, jobId).last("limit 1")
        );
        List<QuestionBankImportResultVo.ImportErrorItem> errors = importJobErrorMapper.selectList(
                new LambdaQueryWrapper<ImportJobErrorEntity>()
                        .eq(ImportJobErrorEntity::getJobId, jobId)
                        .orderByAsc(ImportJobErrorEntity::getRowNo)
                        .orderByAsc(ImportJobErrorEntity::getId)
        ).stream().map(error -> new QuestionBankImportResultVo.ImportErrorItem(
                error.getRowNo(),
                error.getColumnName(),
                error.getErrorMessage()
        )).toList();
        return new QuestionBankImportResultVo(
                importJob.getId(),
                bank == null ? null : bank.getId(),
                importJob.getSuccessRows(),
                importJob.getTotalRows(),
                importJob.getFailedRows(),
                "finished".equals(importJob.getJobStatus()) && (importJob.getFailedRows() == null || importJob.getFailedRows() == 0),
                errors
        );
    }

    @Override
    public PageResponse<ImportJobListItemVo> listImportJobs(ImportJobQueryDto queryDto) {
        List<Long> matchedJobIds = null;
        if (StringUtils.hasText(queryDto.bankName())) {
            matchedJobIds = questionBankMapper.selectList(
                    new LambdaQueryWrapper<QuestionBankEntity>()
                            .like(QuestionBankEntity::getBankName, queryDto.bankName())
                            .isNotNull(QuestionBankEntity::getImportJobId)
            ).stream()
                    .map(QuestionBankEntity::getImportJobId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            if (matchedJobIds.isEmpty()) {
                return new PageResponse<>(0, List.of());
            }
        }
        Page<ImportJobEntity> page = new Page<>(
                queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto.pageSize() == null ? 20 : queryDto.pageSize()
        );
        LambdaQueryWrapper<ImportJobEntity> wrapper = new LambdaQueryWrapper<ImportJobEntity>()
                .like(StringUtils.hasText(queryDto.keyword()), ImportJobEntity::getFileName, queryDto.keyword())
                .in(matchedJobIds != null && !matchedJobIds.isEmpty(), ImportJobEntity::getId, matchedJobIds)
                .eq(StringUtils.hasText(queryDto.jobStatus()), ImportJobEntity::getJobStatus, queryDto.jobStatus())
                .eq(StringUtils.hasText(queryDto.bankType()), ImportJobEntity::getBankType, queryDto.bankType())
                .ge(queryDto.startedAtFrom() != null, ImportJobEntity::getStartedAt, queryDto.startedAtFrom())
                .le(queryDto.startedAtTo() != null, ImportJobEntity::getStartedAt, queryDto.startedAtTo())
                .orderByDesc(ImportJobEntity::getId);
        Page<ImportJobEntity> resultPage = importJobMapper.selectPage(page, wrapper);
        List<Long> jobIds = resultPage.getRecords().stream().map(ImportJobEntity::getId).toList();
        Map<Long, QuestionBankEntity> bankMap = jobIds.isEmpty()
                ? Map.of()
                : questionBankMapper.selectList(
                new LambdaQueryWrapper<QuestionBankEntity>()
                        .in(QuestionBankEntity::getImportJobId, jobIds)
        ).stream().filter(bank -> bank.getImportJobId() != null)
                        .collect(Collectors.toMap(QuestionBankEntity::getImportJobId, Function.identity(), (left, right) -> left));
        List<ImportJobListItemVo> records = resultPage.getRecords().stream()
                .map(job -> {
                    QuestionBankEntity bank = bankMap.get(job.getId());
                    return new ImportJobListItemVo(
                            job.getId(),
                            job.getFileName(),
                            job.getFileType(),
                            job.getBankType(),
                            job.getJobStatus(),
                            job.getTotalRows(),
                            job.getSuccessRows(),
                            job.getFailedRows(),
                            bank == null ? null : bank.getId(),
                            bank == null ? null : bank.getBankName(),
                            job.getRetryCount(),
                            job.getRetryFromJobId()
                    );
                })
                .toList();
        return new PageResponse<>(resolveImportJobPageTotal(resultPage.getTotal(), wrapper, records.size()), records);
    }

    @Override
    public ImportJobDetailVo getImportJobDetail(Long jobId) {
        ImportJobEntity job = importJobMapper.selectById(jobId);
        if (job == null) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        QuestionBankEntity bank = questionBankMapper.selectOne(
                new LambdaQueryWrapper<QuestionBankEntity>()
                        .eq(QuestionBankEntity::getImportJobId, jobId)
                        .last("limit 1")
        );
        return new ImportJobDetailVo(
                job.getId(),
                job.getFileName(),
                job.getFileType(),
                job.getBankType(),
                job.getJobStatus(),
                job.getTotalRows(),
                job.getSuccessRows(),
                job.getFailedRows(),
                bank == null ? null : bank.getId(),
                bank == null ? null : bank.getBankName(),
                job.getRetryCount(),
                job.getRetryFromJobId(),
                job.getStartedAt(),
                job.getFinishedAt()
        );
    }

    @Override
    public PageResponse<ImportJobErrorItemVo> listImportJobErrors(ImportJobErrorQueryDto queryDto) {
        Page<ImportJobErrorEntity> page = new Page<>(
                queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto.pageSize() == null ? 20 : queryDto.pageSize()
        );
        LambdaQueryWrapper<ImportJobErrorEntity> wrapper = new LambdaQueryWrapper<ImportJobErrorEntity>()
                .eq(queryDto.jobId() != null, ImportJobErrorEntity::getJobId, queryDto.jobId())
                .eq(queryDto.rowNo() != null, ImportJobErrorEntity::getRowNo, queryDto.rowNo())
                .like(StringUtils.hasText(queryDto.columnName()), ImportJobErrorEntity::getColumnName, queryDto.columnName())
                .orderByAsc(ImportJobErrorEntity::getRowNo)
                .orderByAsc(ImportJobErrorEntity::getId);
        Page<ImportJobErrorEntity> resultPage = importJobErrorMapper.selectPage(page, wrapper);
        List<ImportJobErrorItemVo> records = resultPage.getRecords().stream()
                .map(error -> new ImportJobErrorItemVo(
                        error.getId(),
                        error.getJobId(),
                        error.getRowNo(),
                        error.getColumnName(),
                        error.getErrorMessage()
                ))
                .toList();
        return new PageResponse<>(resolveImportJobErrorPageTotal(resultPage.getTotal(), wrapper, records.size()), records);
    }

    @Override
    public ImportJobErrorItemVo getImportJobErrorDetail(Long errorId) {
        ImportJobErrorEntity error = importJobErrorMapper.selectById(errorId);
        if (error == null) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        return new ImportJobErrorItemVo(
                error.getId(),
                error.getJobId(),
                error.getRowNo(),
                error.getColumnName(),
                error.getErrorMessage()
        );
    }

    @Override
    public ImportJobErrorExportResultVo exportImportJobErrors(Long jobId) {
        ImportJobEntity job = importJobMapper.selectById(jobId);
        if (job == null) {
            throw new BizException(ErrorCodeEnum.IMPORT_JOB_NOT_FOUND);
        }
        List<ImportJobErrorEntity> errors = importJobErrorMapper.selectList(
                new LambdaQueryWrapper<ImportJobErrorEntity>()
                        .eq(ImportJobErrorEntity::getJobId, jobId)
                        .orderByAsc(ImportJobErrorEntity::getRowNo)
                        .orderByAsc(ImportJobErrorEntity::getId)
        );
        String fileName = "import-errors-" + jobId + ".csv";
        try {
            Path filePath = Files.createTempFile("import-errors-" + jobId + "-", ".csv");
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                writer.write("rowNo,columnName,errorMessage");
                writer.newLine();
                for (ImportJobErrorEntity error : errors) {
                    writer.write(csvValue(String.valueOf(error.getRowNo())));
                    writer.write(",");
                    writer.write(csvValue(error.getColumnName()));
                    writer.write(",");
                    writer.write(csvValue(error.getErrorMessage()));
                    writer.newLine();
                }
            }
            return new ImportJobErrorExportResultVo(fileName, filePath.toString(), true);
        } catch (IOException exception) {
            throw new BizException(ErrorCodeEnum.SYSTEM_ERROR);
        }
    }

    private ImportJobEntity createImportJob(String fileName,
                                            String fileType,
                                            String bankName,
                                            String bankType,
                                            byte[] fileContent,
                                            Long retryFromJobId,
                                            Integer retryCount) {
        ImportJobEntity importJob = new ImportJobEntity();
        importJob.setFileName(fileName);
        importJob.setFileType(fileType);
        importJob.setBankName(bankName);
        importJob.setBankType(bankType);
        importJob.setFileContent(fileContent);
        importJob.setRetryFromJobId(retryFromJobId);
        importJob.setRetryCount(retryCount == null ? 0 : retryCount);
        importJob.setJobStatus("processing");
        importJob.setTotalRows(0);
        importJob.setSuccessRows(0);
        importJob.setFailedRows(0);
        importJob.setStartedAt(LocalDateTime.now());
        importJobMapper.insert(importJob);
        return importJob;
    }

    private void finishImportJob(ImportJobEntity importJob,
                                 int totalRows,
                                 int successRows,
                                 int failedRows,
                                 String jobStatus) {
        importJob.setTotalRows(totalRows);
        importJob.setSuccessRows(successRows);
        importJob.setFailedRows(failedRows);
        importJob.setJobStatus(jobStatus);
        importJob.setFinishedAt(LocalDateTime.now());
        importJobMapper.updateById(importJob);
    }

    private void persistImportErrors(Long jobId, List<QuestionBankImportResultVo.ImportErrorItem> errors) {
        if (jobId == null || errors == null || errors.isEmpty()) {
            return;
        }
        for (QuestionBankImportResultVo.ImportErrorItem error : errors) {
            ImportJobErrorEntity entity = new ImportJobErrorEntity();
            entity.setJobId(jobId);
            entity.setRowNo(error.rowNo());
            entity.setColumnName(error.columnName());
            entity.setErrorMessage(error.errorMessage());
            importJobErrorMapper.insert(entity);
        }
    }

    private void bindImportJobToBank(Long bankId, Long importJobId) {
        if (bankId == null || importJobId == null) {
            return;
        }
        QuestionBankEntity bank = questionBankMapper.selectById(bankId);
        if (bank == null) {
            return;
        }
        bank.setImportJobId(importJobId);
        questionBankMapper.updateById(bank);
    }

    private QuestionBankEntity requireBank(Long bankId) {
        QuestionBankEntity bank = questionBankMapper.selectById(bankId);
        if (bank == null) {
            throw new BizException(ErrorCodeEnum.QUESTION_BANK_NOT_FOUND);
        }
        return bank;
    }

    private void insertOperationLog(String targetType, Long targetId, String operationType, String contentJson) {
        ReportExportJobLogEntity log = new ReportExportJobLogEntity();
        log.setSessionId(null);
        log.setPaperId(null);
        log.setOperatorId(null);
        log.setOperationType(operationType);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setContentJson(contentJson);
        reportExportJobLogMapper.insert(log);
    }

    private String sanitizeLogValue(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private long resolveBankPageTotal(Long pageTotal,
                                      LambdaQueryWrapper<QuestionBankEntity> wrapper,
                                      int recordSize) {
        if (pageTotal != null && pageTotal > 0) {
            return pageTotal;
        }
        Long counted = questionBankMapper.selectCount(wrapper);
        if (counted != null && counted > 0) {
            return counted;
        }
        return recordSize;
    }

    private long resolveImportJobPageTotal(Long pageTotal,
                                           LambdaQueryWrapper<ImportJobEntity> wrapper,
                                           int recordSize) {
        if (pageTotal != null && pageTotal > 0) {
            return pageTotal;
        }
        Long counted = importJobMapper.selectCount(wrapper);
        if (counted != null && counted > 0) {
            return counted;
        }
        return recordSize;
    }

    private long resolveImportJobErrorPageTotal(Long pageTotal,
                                                LambdaQueryWrapper<ImportJobErrorEntity> wrapper,
                                                int recordSize) {
        if (pageTotal != null && pageTotal > 0) {
            return pageTotal;
        }
        Long counted = importJobErrorMapper.selectCount(wrapper);
        if (counted != null && counted > 0) {
            return counted;
        }
        return recordSize;
    }

    private long resolveQuestionPageTotal(Long pageTotal,
                                          LambdaQueryWrapper<QuestionItemEntity> wrapper,
                                          int recordSize) {
        if (pageTotal != null && pageTotal > 0) {
            return pageTotal;
        }
        Long counted = questionItemMapper.selectCount(wrapper);
        if (counted != null && counted > 0) {
            return counted;
        }
        return recordSize;
    }

    private Map<Long, List<QuestionBankQuestionOptionVo>> loadQuestionOptionMap(List<Long> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            return Map.of();
        }
        return questionOptionMapper.selectList(
                        new LambdaQueryWrapper<QuestionOptionEntity>()
                                .in(QuestionOptionEntity::getQuestionId, questionIds)
                                .orderByAsc(QuestionOptionEntity::getSortNo)
                                .orderByAsc(QuestionOptionEntity::getId)
                ).stream()
                .collect(Collectors.groupingBy(
                        QuestionOptionEntity::getQuestionId,
                        Collectors.mapping(
                                option -> new QuestionBankQuestionOptionVo(
                                        option.getOptionKey(),
                                        option.getOptionText(),
                                        option.getSortNo()
                                ),
                                Collectors.toList()
                        )
                ));
    }

    private ParseImportResult parseQuestions(MultipartFile file, String sourceType, String bankType) {
        return parseQuestions(readFileBytes(file), sourceType, bankType);
    }

    private ParseImportResult parseQuestions(byte[] fileBytes, String sourceType, String bankType) {
        return switch (sourceType) {
            case "csv" -> parseCsvQuestions(fileBytes, bankType);
            case "xls", "xlsx" -> parseExcelQuestions(fileBytes, bankType);
            default -> throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        };
    }

    private ParseImportResult parseCsvQuestions(byte[] fileBytes, String bankType) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(fileBytes), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (!StringUtils.hasText(headerLine)) {
                return new ParseImportResult(List.of(), 0, List.of(
                        new QuestionBankImportResultVo.ImportErrorItem(1, "questionType", "缺少文件表头")
                ));
            }
            List<String> headers = parseCsvLine(headerLine);
            List<QuestionBankImportResultVo.ImportErrorItem> headerErrors = validateHeaders(headers, bankType);
            if (!headerErrors.isEmpty()) {
                return new ParseImportResult(List.of(), 1, headerErrors);
            }
            List<QuestionBankQuestionSaveDto.QuestionItem> questions = new ArrayList<>();
            List<QuestionBankImportResultVo.ImportErrorItem> errors = new ArrayList<>();
            String line;
            int rowIndex = 2;
            int totalCount = 0;
            while ((line = reader.readLine()) != null) {
                if (!StringUtils.hasText(line)) {
                    rowIndex++;
                    continue;
                }
                totalCount++;
                addParsedQuestion(questions, errors, toHeaderValueMap(headers, parseCsvLine(line)), rowIndex, totalCount);
                rowIndex++;
            }
            return new ParseImportResult(questions, totalCount, errors);
        } catch (IOException exception) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
    }

    private ParseImportResult parseExcelQuestions(byte[] fileBytes, String bankType) {
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(fileBytes))) {
            Sheet sheet = workbook.getNumberOfSheets() == 0 ? null : workbook.getSheetAt(0);
            if (sheet == null || sheet.getPhysicalNumberOfRows() == 0) {
                return new ParseImportResult(List.of(), 0, List.of(
                        new QuestionBankImportResultVo.ImportErrorItem(1, "questionType", "缺少文件表头")
                ));
            }
            DataFormatter formatter = new DataFormatter();
            Row headerRow = sheet.getRow(sheet.getFirstRowNum());
            List<String> headers = extractHeaders(headerRow, formatter);
            List<QuestionBankImportResultVo.ImportErrorItem> headerErrors = validateHeaders(headers, bankType);
            if (!headerErrors.isEmpty()) {
                return new ParseImportResult(List.of(), 1, headerErrors);
            }
            List<QuestionBankQuestionSaveDto.QuestionItem> questions = new ArrayList<>();
            List<QuestionBankImportResultVo.ImportErrorItem> errors = new ArrayList<>();
            int totalCount = 0;
            for (int i = sheet.getFirstRowNum() + 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                List<String> values = new ArrayList<>();
                for (int cellIndex = 0; cellIndex < headers.size(); cellIndex++) {
                    values.add(formatter.formatCellValue(row.getCell(cellIndex)));
                }
                if (values.stream().noneMatch(StringUtils::hasText)) {
                    continue;
                }
                totalCount++;
                addParsedQuestion(questions, errors, toHeaderValueMap(headers, values), i + 1, totalCount);
            }
            return new ParseImportResult(questions, totalCount, errors);
        } catch (IOException exception) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
    }

    private void addParsedQuestion(List<QuestionBankQuestionSaveDto.QuestionItem> questions,
                                   List<QuestionBankImportResultVo.ImportErrorItem> errors,
                                   Map<String, String> row,
                                   int actualRowNo,
                                   int defaultSortNo) {
        RowValidationResult validationResult = validateQuestionItem(row, defaultSortNo);
        if (!validationResult.errors().isEmpty()) {
            validationResult.errors().forEach(error -> errors.add(
                    new QuestionBankImportResultVo.ImportErrorItem(actualRowNo, displayColumnName(error.columnName()), error.errorMessage())
            ));
            return;
        }
        questions.add(validationResult.questionItem());
    }

    private RowValidationResult validateQuestionItem(Map<String, String> row, int defaultSortNo) {
        List<RowValidationError> errors = new ArrayList<>();
        String questionType = normalizeQuestionType(requiredValue(row, "questiontype", errors));
        String stem = requiredValue(row, "stem", errors);
        String correctAnswer = nullableValue(row, "correctanswer");
        Integer score = parsePositiveInteger(nullableValue(row, "score"), "score", errors);
        Long categoryId = resolveCategoryId(row, errors);
        Integer requiredFlag = parseIntegerOrDefault(nullableValue(row, "requiredflag"), 1, "requiredflag", errors);
        Integer sortNo = parseIntegerOrDefault(nullableValue(row, "sortno"), defaultSortNo, "sortno", errors);
        List<QuestionBankQuestionSaveDto.OptionItem> options = buildOptions(row);
        validateQuestionTypeSpecific(questionType, correctAnswer, options, errors);
        if (!errors.isEmpty()) {
            return new RowValidationResult(null, errors);
        }
        return new RowValidationResult(new QuestionBankQuestionSaveDto.QuestionItem(
                questionType,
                stem,
                correctAnswer,
                nullableValue(row, "analysis"),
                score,
                categoryId,
                requiredFlag,
                sortNo,
                options
        ), List.of());
    }

    private void validateQuestionTypeSpecific(String questionType,
                                              String correctAnswer,
                                              List<QuestionBankQuestionSaveDto.OptionItem> options,
                                              List<RowValidationError> errors) {
        if (!StringUtils.hasText(questionType)) {
            return;
        }
        String normalizedType = questionType.trim().toLowerCase();
        if (("single".equals(normalizedType) || "multiple".equals(normalizedType)) && options.size() < 2) {
            errors.add(new RowValidationError("optiona", "客观题至少需要两个选项"));
        }
        if (("subjective".equals(normalizedType) || "blank".equals(normalizedType)) && !options.isEmpty()) {
            errors.add(new RowValidationError("optiona", "主观题和填空题不允许配置客观题选项"));
        }
        List<String> answerValues = splitAnswerValues(correctAnswer);
        if ("single".equals(normalizedType) && answerValues.isEmpty()) {
            errors.add(new RowValidationError("correctanswer", "单选题答案不能为空"));
        }
        if ("multiple".equals(normalizedType) && answerValues.isEmpty()) {
            errors.add(new RowValidationError("correctanswer", "多选题答案不能为空"));
        }
        if (("single".equals(normalizedType) || "judge".equals(normalizedType)) && answerValues.size() > 1) {
            errors.add(new RowValidationError("correctanswer", "该题型只允许一个答案"));
        }
        if ("multiple".equals(normalizedType) && !answerValues.isEmpty() && answerValues.size() < 2) {
            errors.add(new RowValidationError("correctanswer", "多选题至少需要两个正确答案"));
        }
        Set<String> optionKeys = options.stream()
                .map(QuestionBankQuestionSaveDto.OptionItem::optionKey)
                .filter(StringUtils::hasText)
                .map(String::trim)
                .map(String::toUpperCase)
                .collect(Collectors.toSet());
        if ("single".equals(normalizedType) && answerValues.size() == 1 && !optionKeys.isEmpty()
                && !optionKeys.contains(answerValues.get(0).toUpperCase())) {
            errors.add(new RowValidationError("correctanswer", "单选题答案必须存在于选项中"));
        }
        if ("multiple".equals(normalizedType) && !answerValues.isEmpty()) {
            boolean hasUnknownAnswer = answerValues.stream()
                    .map(String::toUpperCase)
                    .anyMatch(answer -> !optionKeys.contains(answer));
            if (hasUnknownAnswer) {
                errors.add(new RowValidationError("correctanswer", "多选题答案必须存在于选项中"));
            }
        }
        if ("judge".equals(normalizedType)) {
            if (!StringUtils.hasText(correctAnswer)) {
                errors.add(new RowValidationError("correctanswer", "判断题答案不能为空"));
                return;
            }
            String normalizedAnswer = correctAnswer.trim().toLowerCase();
            if (!Set.of("a", "b", "true", "false", "正确", "错误").contains(normalizedAnswer)) {
                errors.add(new RowValidationError("correctanswer", "判断题答案非法"));
            }
        }
    }

    private List<String> splitAnswerValues(String correctAnswer) {
        if (!StringUtils.hasText(correctAnswer)) {
            return List.of();
        }
        return Arrays.stream(correctAnswer.split("[,，]"))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }

    private String normalizeQuestionType(String questionType) {
        if (!StringUtils.hasText(questionType)) {
            return questionType;
        }
        String value = questionType.trim().toLowerCase();
        return switch (value) {
            case "single", "单选", "单选题" -> "single";
            case "multiple", "多选", "多选题" -> "multiple";
            case "judge", "判断", "判断题" -> "judge";
            case "blank", "填空", "填空题" -> "blank";
            case "subjective", "主观", "主观题", "问答", "问答题" -> "subjective";
            default -> questionType.trim();
        };
    }

    private List<QuestionBankImportResultVo.ImportErrorItem> validateHeaders(List<String> headers, String bankType) {
        Set<String> normalizedHeaders = headers.stream()
                .map(this::normalizeHeader)
                .collect(Collectors.toCollection(HashSet::new));
        List<QuestionBankImportResultVo.ImportErrorItem> errors = new ArrayList<>();
        if (!normalizedHeaders.contains("questiontype")) {
            errors.add(new QuestionBankImportResultVo.ImportErrorItem(1, "questionType", "缺少必填表头"));
        }
        if (!normalizedHeaders.contains("stem")) {
            errors.add(new QuestionBankImportResultVo.ImportErrorItem(1, "stem", "缺少必填表头"));
        }
        if ("exam".equalsIgnoreCase(bankType) && !normalizedHeaders.contains("score")) {
            errors.add(new QuestionBankImportResultVo.ImportErrorItem(1, "score", "缺少必填表头"));
        }
        return errors;
    }

    private List<QuestionBankQuestionSaveDto.OptionItem> buildOptions(Map<String, String> row) {
        List<QuestionBankQuestionSaveDto.OptionItem> options = new ArrayList<>();
        row.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith("option"))
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    if (!StringUtils.hasText(entry.getValue())) {
                        return;
                    }
                    String suffix = entry.getKey().substring("option".length()).toUpperCase();
                    String optionKey = StringUtils.hasText(suffix) ? suffix : String.valueOf((char) ('A' + options.size()));
                    options.add(new QuestionBankQuestionSaveDto.OptionItem(optionKey, entry.getValue().trim(), options.size() + 1));
                });
        return options;
    }

    private Map<String, String> toHeaderValueMap(List<String> headers, List<String> values) {
        Map<String, String> row = new LinkedHashMap<>();
        for (int i = 0; i < headers.size(); i++) {
            row.put(normalizeHeader(headers.get(i)), i < values.size() ? values.get(i) : "");
        }
        return row;
    }

    private List<String> extractHeaders(Row headerRow, DataFormatter formatter) {
        List<String> headers = new ArrayList<>();
        if (headerRow == null) {
            return headers;
        }
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            headers.add(formatter.formatCellValue(headerRow.getCell(i)));
        }
        return headers;
    }

    private List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        if (line == null) {
            return values;
        }
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int index = 0; index < line.length(); index++) {
            char currentChar = line.charAt(index);
            if (currentChar == '"') {
                if (inQuotes && index + 1 < line.length() && line.charAt(index + 1) == '"') {
                    current.append('"');
                    index++;
                    continue;
                }
                inQuotes = !inQuotes;
                continue;
            }
            if (currentChar == ',' && !inQuotes) {
                values.add(current.toString().trim());
                current.setLength(0);
                continue;
            }
            current.append(currentChar);
        }
        values.add(current.toString().trim());
        return values;
    }

    private String resolveSourceType(String originalFilename) {
        if (!StringUtils.hasText(originalFilename) || !originalFilename.contains(".")) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        String extension = originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();
        if (!List.of("csv", "xls", "xlsx").contains(extension)) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        return extension;
    }

    private void validateImportRequest(String bankName, String bankType, MultipartFile file) {
        if (!StringUtils.hasText(bankName) || !StringUtils.hasText(bankType) || file == null || file.isEmpty()) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
    }

    private byte[] readFileBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException exception) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
    }

    private String csvValue(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n") || escaped.contains("\r")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    private QuestionBankImportResultVo executeImportJob(String bankName,
                                                        String bankType,
                                                        String sourceType,
                                                        byte[] fileBytes,
                                                        ImportJobEntity importJob) {
        ParseImportResult parseResult = parseQuestions(fileBytes, sourceType, bankType);
        if (!parseResult.errors().isEmpty()) {
            persistImportErrors(importJob.getId(), parseResult.errors());
            finishImportJob(importJob, parseResult.totalCount(), 0, parseResult.errors().size(), "failed");
            return new QuestionBankImportResultVo(
                    importJob.getId(),
                    null,
                    0,
                    parseResult.totalCount(),
                    parseResult.errors().size(),
                    false,
                    parseResult.errors()
            );
        }
        List<QuestionBankQuestionSaveDto.QuestionItem> questions = parseResult.questions();
        Long bankId = save(new QuestionBankSaveDto(null, bankName, bankType, sourceType, 1));
        bindImportJobToBank(bankId, importJob.getId());
        Integer importedCount = saveQuestions(new QuestionBankQuestionSaveDto(bankId, questions));
        finishImportJob(importJob, questions.size(), importedCount, 0, "finished");
        return new QuestionBankImportResultVo(importJob.getId(), bankId, importedCount, questions.size(), 0, true, List.of());
    }

    private String normalizeHeader(String header) {
        if (header == null) {
            return "";
        }
        String normalized = header.replace(" ", "").replace("_", "").toLowerCase();
        return switch (normalized) {
            case "题型" -> "questiontype";
            case "题干" -> "stem";
            case "正确答案", "答案" -> "correctanswer";
            case "解析" -> "analysis";
            case "分值" -> "score";
            case "分类编码" -> "categorycode";
            case "是否必答" -> "requiredflag";
            case "排序" -> "sortno";
            case "选项a" -> "optiona";
            case "选项b" -> "optionb";
            case "选项c" -> "optionc";
            case "选项d" -> "optiond";
            case "选项e" -> "optione";
            case "选项f" -> "optionf";
            default -> normalized;
        };
    }

    private String displayColumnName(String normalizedColumnName) {
        return switch (normalizedColumnName) {
            case "questiontype" -> "questionType";
            case "correctanswer" -> "correctAnswer";
            case "categoryid" -> "categoryId";
            case "categorycode" -> "categoryCode";
            case "categoryname" -> "categoryName";
            case "optiona" -> "optionA";
            case "requiredflag" -> "requiredFlag";
            case "sortno" -> "sortNo";
            default -> normalizedColumnName;
        };
    }

    private String requiredValue(Map<String, String> row, String key, List<RowValidationError> errors) {
        String value = nullableValue(row, key);
        if (!StringUtils.hasText(value)) {
            errors.add(new RowValidationError(key, "必填字段不能为空"));
            return null;
        }
        return value;
    }

    private String nullableValue(Map<String, String> row, String key) {
        return row.entrySet().stream()
                .filter(entry -> Objects.equals(entry.getKey(), key))
                .map(Map.Entry::getValue)
                .findFirst()
                .map(String::trim)
                .orElse(null);
    }

    private Integer parseInteger(String value, String columnName, List<RowValidationError> errors) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException exception) {
            errors.add(new RowValidationError(columnName, "字段格式非法"));
            return null;
        }
    }

    private Integer parseIntegerOrDefault(String value, int defaultValue, String columnName, List<RowValidationError> errors) {
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException exception) {
            errors.add(new RowValidationError(columnName, "字段格式非法"));
            return defaultValue;
        }
    }

    private Long parseLong(String value, String columnName, List<RowValidationError> errors) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException exception) {
            errors.add(new RowValidationError(columnName, "字段格式非法"));
            return null;
        }
    }

    private Integer parsePositiveInteger(String value, String columnName, List<RowValidationError> errors) {
        Integer result = parseInteger(value, columnName, errors);
        if (result == null) {
            return null;
        }
        if (result == null || result <= 0) {
            errors.add(new RowValidationError(columnName, "字段值非法"));
            return null;
        }
        return result;
    }

    private Long resolveCategoryId(Map<String, String> row, List<RowValidationError> errors) {
        String categoryIdValue = nullableValue(row, "categoryid");
        if (StringUtils.hasText(categoryIdValue)) {
            Long categoryId = parseLong(categoryIdValue, "categoryid", errors);
            if (categoryId == null) {
                return null;
            }
            if (dictCategoryMapper.selectById(categoryId) == null) {
                errors.add(new RowValidationError("categoryid", "题目分类不存在"));
                return null;
            }
            return categoryId;
        }
        String categoryCodeValue = nullableValue(row, "categorycode");
        if (StringUtils.hasText(categoryCodeValue)) {
            var category = dictCategoryMapper.selectOne(new LambdaQueryWrapper<com.zhangbo.exam.domain.category.entity.DictCategoryEntity>()
                    .eq(com.zhangbo.exam.domain.category.entity.DictCategoryEntity::getCode, categoryCodeValue)
                    .last("LIMIT 1"));
            if (category == null) {
                category = dictCategoryMapper.selectOne(new LambdaQueryWrapper<com.zhangbo.exam.domain.category.entity.DictCategoryEntity>()
                        .eq(com.zhangbo.exam.domain.category.entity.DictCategoryEntity::getName, categoryCodeValue)
                        .last("LIMIT 1"));
            }
            if (category == null) {
                errors.add(new RowValidationError("categorycode", "题目分类不存在"));
                return null;
            }
            return category.getId();
        }
        String categoryNameValue = nullableValue(row, "categoryname");
        if (StringUtils.hasText(categoryNameValue)) {
            var category = dictCategoryMapper.selectOne(new LambdaQueryWrapper<com.zhangbo.exam.domain.category.entity.DictCategoryEntity>()
                    .eq(com.zhangbo.exam.domain.category.entity.DictCategoryEntity::getName, categoryNameValue)
                    .last("LIMIT 1"));
            if (category == null) {
                errors.add(new RowValidationError("categoryname", "题目分类不存在"));
                return null;
            }
            return category.getId();
        }
        return null;
    }

    private record ParseImportResult(
            List<QuestionBankQuestionSaveDto.QuestionItem> questions,
            int totalCount,
            List<QuestionBankImportResultVo.ImportErrorItem> errors
    ) {
    }

    private record RowValidationResult(
            QuestionBankQuestionSaveDto.QuestionItem questionItem,
            List<RowValidationError> errors
    ) {
    }

    private record RowValidationError(
            String columnName,
            String errorMessage
    ) {
    }
}
