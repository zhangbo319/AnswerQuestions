package com.zhangbo.exam.admin.controller;

import com.zhangbo.exam.admin.dto.QuestionBankQueryDto;
import com.zhangbo.exam.admin.dto.QuestionBankQuestionQueryDto;
import com.zhangbo.exam.admin.dto.QuestionBankQuestionSaveDto;
import com.zhangbo.exam.admin.dto.QuestionBankSaveDto;
import com.zhangbo.exam.admin.dto.ImportJobErrorQueryDto;
import com.zhangbo.exam.admin.dto.ImportJobBatchRetryDto;
import com.zhangbo.exam.admin.dto.ImportJobQueryDto;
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
import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.question.service.QuestionBankService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin/question-bank")
public class AdminQuestionBankController {

    private final QuestionBankService questionBankService;
    private final AdminPermissionGuard adminPermissionGuard;

    public AdminQuestionBankController(QuestionBankService questionBankService,
                                       AdminPermissionGuard adminPermissionGuard) {
        this.questionBankService = questionBankService;
        this.adminPermissionGuard = adminPermissionGuard;
    }

    @PostMapping("/list")
    public ApiResponse<PageResponse<QuestionBankListItemVo>> list(@RequestHeader("Authorization") String authorization,
                                                                  @RequestBody QuestionBankQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "questionbank:list");
        return ApiResponse.success(questionBankService.list(queryDto));
    }

    @GetMapping("/{bankId}")
    public ApiResponse<QuestionBankDetailVo> detail(@RequestHeader("Authorization") String authorization,
                                                    @PathVariable Long bankId) {
        adminPermissionGuard.requirePerm(authorization, "questionbank:list");
        return ApiResponse.success(questionBankService.detail(bankId));
    }

    @PostMapping("/question/list")
    public ApiResponse<PageResponse<QuestionBankQuestionItemVo>> questionList(@RequestHeader("Authorization") String authorization,
                                                                              @RequestBody QuestionBankQuestionQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "questionbank:list");
        return ApiResponse.success(questionBankService.listQuestions(queryDto));
    }

    @PostMapping("/save")
    public ApiResponse<Long> save(@RequestHeader("Authorization") String authorization,
                                  @RequestBody QuestionBankSaveDto saveDto) {
        adminPermissionGuard.requirePerm(authorization, "questionbank:edit");
        return ApiResponse.success(questionBankService.save(saveDto));
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<QuestionBankImportResultVo> importQuestions(@RequestHeader("Authorization") String authorization,
                                                                   @RequestParam String bankName,
                                                                   @RequestParam String bankType,
                                                                   @RequestPart("file") MultipartFile file) {
        adminPermissionGuard.requirePerm(authorization, "questionbank:import");
        return ApiResponse.success(questionBankService.importQuestionsFromFile(bankName, bankType, file));
    }

    @PostMapping(value = "/import-async", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<QuestionBankImportTaskSubmitVo> importQuestionsAsync(@RequestHeader("Authorization") String authorization,
                                                                            @RequestParam String bankName,
                                                                            @RequestParam String bankType,
                                                                            @RequestPart("file") MultipartFile file) {
        adminPermissionGuard.requirePerm(authorization, "questionbank:import");
        return ApiResponse.success(questionBankService.submitImportTask(bankName, bankType, file));
    }

    @GetMapping("/import-result/{jobId}")
    public ApiResponse<QuestionBankImportResultVo> importResult(@RequestHeader("Authorization") String authorization,
                                                                @PathVariable Long jobId) {
        adminPermissionGuard.requirePerm(authorization, "importjob:list");
        return ApiResponse.success(questionBankService.getImportResult(jobId));
    }

    @PostMapping("/import-job/list")
    public ApiResponse<PageResponse<ImportJobListItemVo>> importJobList(@RequestHeader("Authorization") String authorization,
                                                                        @RequestBody ImportJobQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "importjob:list");
        return ApiResponse.success(questionBankService.listImportJobs(queryDto));
    }

    @GetMapping("/import-job/{jobId}")
    public ApiResponse<ImportJobDetailVo> importJobDetail(@RequestHeader("Authorization") String authorization,
                                                          @PathVariable Long jobId) {
        adminPermissionGuard.requirePerm(authorization, "importjob:list");
        return ApiResponse.success(questionBankService.getImportJobDetail(jobId));
    }

    @PostMapping("/import-job/retry/{jobId}")
    public ApiResponse<QuestionBankImportTaskSubmitVo> retryImportJob(@RequestHeader("Authorization") String authorization,
                                                                      @PathVariable Long jobId) {
        adminPermissionGuard.requirePerm(authorization, "questionbank:import");
        return ApiResponse.success(questionBankService.retryImportJob(jobId));
    }

    @PostMapping("/import-job/retry/batch")
    public ApiResponse<ImportJobBatchRetryResultVo> batchRetryImportJobs(@RequestHeader("Authorization") String authorization,
                                                                         @RequestBody ImportJobBatchRetryDto retryDto) {
        adminPermissionGuard.requirePerm(authorization, "questionbank:import");
        return ApiResponse.success(questionBankService.batchRetryImportJobs(retryDto));
    }

    @PostMapping("/import-error/list")
    public ApiResponse<PageResponse<ImportJobErrorItemVo>> importErrorList(@RequestHeader("Authorization") String authorization,
                                                                           @RequestBody ImportJobErrorQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "importjob:list");
        return ApiResponse.success(questionBankService.listImportJobErrors(queryDto));
    }

    @GetMapping("/import-error/{errorId}")
    public ApiResponse<ImportJobErrorItemVo> importErrorDetail(@RequestHeader("Authorization") String authorization,
                                                               @PathVariable Long errorId) {
        adminPermissionGuard.requirePerm(authorization, "importjob:list");
        return ApiResponse.success(questionBankService.getImportJobErrorDetail(errorId));
    }

    @GetMapping("/import-error/export/{jobId}")
    public ApiResponse<ImportJobErrorExportResultVo> exportImportJobErrors(@RequestHeader("Authorization") String authorization,
                                                                           @PathVariable Long jobId) {
        adminPermissionGuard.requirePerm(authorization, "importjob:list");
        return ApiResponse.success(questionBankService.exportImportJobErrors(jobId));
    }

    @PostMapping("/question/save")
    public ApiResponse<Integer> saveQuestions(@RequestHeader("Authorization") String authorization,
                                              @RequestBody QuestionBankQuestionSaveDto saveDto) {
        adminPermissionGuard.requirePerm(authorization, "questionbank:question:save");
        return ApiResponse.success(questionBankService.saveQuestions(saveDto));
    }
}
