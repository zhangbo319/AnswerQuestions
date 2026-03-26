package com.zhangbo.exam.domain.session.service;

import com.zhangbo.exam.admin.dto.SessionReceiverImportDto;
import com.zhangbo.exam.admin.dto.SessionReceiverQueryDto;
import com.zhangbo.exam.admin.dto.SessionSendCardBatchQueryDto;
import com.zhangbo.exam.admin.dto.SessionSendCardBatchRetryDto;
import com.zhangbo.exam.admin.dto.SessionSendCardDto;
import com.zhangbo.exam.admin.dto.SessionSendCardLogQueryDto;
import com.zhangbo.exam.admin.vo.SessionReceiverImportResultVo;
import com.zhangbo.exam.admin.vo.SessionReceiverListItemVo;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchRetryResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchSummaryVo;
import com.zhangbo.exam.admin.vo.SessionSendCardLogItemVo;
import com.zhangbo.exam.admin.vo.SessionSendCardRetryResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardResultVo;
import com.zhangbo.exam.common.api.PageResponse;
import org.springframework.web.multipart.MultipartFile;

public interface SessionReceiverService {

    PageResponse<SessionReceiverListItemVo> list(SessionReceiverQueryDto queryDto);

    SessionReceiverImportResultVo importReceivers(SessionReceiverImportDto importDto);

    SessionReceiverImportResultVo importReceiversFromExcel(Long sessionId, MultipartFile file);

    SessionSendCardResultVo sendCards(SessionSendCardDto sendCardDto);

    SessionSendCardRetryResultVo retrySendCard(Long receiverId);

    SessionSendCardBatchRetryResultVo batchRetrySendCards(SessionSendCardBatchRetryDto batchRetryDto);

    java.util.List<SessionSendCardLogItemVo> listSendCardLogs(Long receiverId);

    java.util.List<SessionSendCardLogItemVo> listSendCardLogsByBatchNo(String batchNo);

    PageResponse<SessionSendCardLogItemVo> listSendCardLogs(SessionSendCardLogQueryDto queryDto);

    PageResponse<SessionSendCardLogItemVo> listSendCardLogsByBatch(SessionSendCardLogQueryDto queryDto);

    SessionSendCardBatchSummaryVo getSendCardBatchSummary(String batchNo);

    PageResponse<SessionSendCardBatchSummaryVo> listSendCardBatchSummaries(SessionSendCardBatchQueryDto queryDto);
}
