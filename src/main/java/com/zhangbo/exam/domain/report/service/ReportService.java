package com.zhangbo.exam.domain.report.service;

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

import java.util.List;

public interface ReportService {

    ReportSummaryVo summary(Long sessionId, ReportQueryDto queryDto);

    PageResponse<ReportQuestionStatVo> questionStats(Long sessionId, ReportQueryDto queryDto);

    PageResponse<ReportSubjectiveStatVo> subjectiveQuestionStats(Long sessionId, ReportQueryDto queryDto);

    ReportExportResultVo export(Long sessionId, ReportQueryDto queryDto);

    ReportExportJobSubmitVo submitExportJob(Long sessionId, ReportQueryDto queryDto);

    ReportExportJobDetailVo getExportJobDetail(Long jobId);

    List<ReportExportJobLogItemVo> listExportJobLogs(Long jobId);

    PageResponse<ReportExportJobLogItemVo> listExportJobLogs(ReportExportJobLogQueryDto queryDto);

    PageResponse<ReportExportJobListItemVo> listExportJobs(ReportExportJobQueryDto queryDto);

    ReportExportJobSubmitVo retryExportJob(Long jobId);

    ReportExportJobSubmitVo cancelExportJob(Long jobId);

    ReportExportJobBatchCancelResultVo batchCancelExportJobs(ReportExportJobBatchCancelDto cancelDto);

    ReportExportJobBatchRetryResultVo batchRetryExportJobs(ReportExportJobBatchRetryDto retryDto);
}
