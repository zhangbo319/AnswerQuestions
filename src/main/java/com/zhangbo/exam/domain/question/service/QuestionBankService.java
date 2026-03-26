package com.zhangbo.exam.domain.question.service;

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
import com.zhangbo.exam.common.api.PageResponse;
import org.springframework.web.multipart.MultipartFile;

public interface QuestionBankService {

    PageResponse<QuestionBankListItemVo> list(QuestionBankQueryDto queryDto);

    QuestionBankDetailVo detail(Long bankId);

    PageResponse<QuestionBankQuestionItemVo> listQuestions(QuestionBankQuestionQueryDto queryDto);

    Long save(QuestionBankSaveDto saveDto);

    Integer saveQuestions(QuestionBankQuestionSaveDto saveDto);

    QuestionBankImportResultVo importQuestionsFromFile(String bankName, String bankType, MultipartFile file);

    QuestionBankImportTaskSubmitVo submitImportTask(String bankName, String bankType, MultipartFile file);

    QuestionBankImportTaskSubmitVo retryImportJob(Long jobId);

    ImportJobBatchRetryResultVo batchRetryImportJobs(ImportJobBatchRetryDto retryDto);

    QuestionBankImportResultVo getImportResult(Long jobId);

    PageResponse<ImportJobListItemVo> listImportJobs(ImportJobQueryDto queryDto);

    ImportJobDetailVo getImportJobDetail(Long jobId);

    PageResponse<ImportJobErrorItemVo> listImportJobErrors(ImportJobErrorQueryDto queryDto);

    ImportJobErrorItemVo getImportJobErrorDetail(Long errorId);

    ImportJobErrorExportResultVo exportImportJobErrors(Long jobId);
}
