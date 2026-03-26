package com.zhangbo.exam.domain.log.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhangbo.exam.admin.dto.OperationLogQueryDto;
import com.zhangbo.exam.admin.vo.OperationLogListItemVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class OperationLogServiceImpl implements OperationLogService {

    private final ReportExportJobLogMapper reportExportJobLogMapper;
    private final FeishuUserMapper feishuUserMapper;

    public OperationLogServiceImpl(ReportExportJobLogMapper reportExportJobLogMapper,
                                   FeishuUserMapper feishuUserMapper) {
        this.reportExportJobLogMapper = reportExportJobLogMapper;
        this.feishuUserMapper = feishuUserMapper;
    }

    @Override
    public PageResponse<OperationLogListItemVo> list(OperationLogQueryDto queryDto) {
        OperationLogQueryDto actualQuery = queryDto == null
                ? new OperationLogQueryDto(null, null, null, null, null, null, 1, 10)
                : queryDto;
        List<ReportExportJobLogEntity> logs = reportExportJobLogMapper.selectList(
                new LambdaQueryWrapper<ReportExportJobLogEntity>()
                        .orderByDesc(ReportExportJobLogEntity::getId)
        );
        List<ReportExportJobLogEntity> filteredLogs = logs.stream()
                .filter(log -> !StringUtils.hasText(actualQuery.targetType()) || actualQuery.targetType().equalsIgnoreCase(log.getTargetType()))
                .filter(log -> actualQuery.operatorId() == null || Objects.equals(actualQuery.operatorId(), log.getOperatorId()))
                .filter(log -> !StringUtils.hasText(actualQuery.operationType()) || actualQuery.operationType().equalsIgnoreCase(log.getOperationType()))
                .filter(log -> actualQuery.targetId() == null || Objects.equals(actualQuery.targetId(), log.getTargetId()))
                .filter(log -> actualQuery.createdAtFrom() == null || (log.getCreatedAt() != null && !log.getCreatedAt().isBefore(actualQuery.createdAtFrom())))
                .filter(log -> actualQuery.createdAtTo() == null || (log.getCreatedAt() != null && !log.getCreatedAt().isAfter(actualQuery.createdAtTo())))
                .toList();
        List<Long> operatorIds = filteredLogs.stream()
                .map(ReportExportJobLogEntity::getOperatorId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, String> operatorNameMap = operatorIds.isEmpty()
                ? Map.of()
                : feishuUserMapper.selectBatchIds(operatorIds).stream()
                .collect(Collectors.toMap(FeishuUserEntity::getId, FeishuUserEntity::getName));
        int pageNo = actualQuery.pageNo() == null || actualQuery.pageNo() < 1 ? 1 : actualQuery.pageNo();
        int pageSize = actualQuery.pageSize() == null || actualQuery.pageSize() < 1 ? 10 : actualQuery.pageSize();
        int fromIndex = Math.min((pageNo - 1) * pageSize, filteredLogs.size());
        int toIndex = Math.min(fromIndex + pageSize, filteredLogs.size());
        List<OperationLogListItemVo> records = filteredLogs.subList(fromIndex, toIndex).stream()
                .map(log -> new OperationLogListItemVo(
                        log.getId(),
                        log.getSessionId(),
                        log.getPaperId(),
                        log.getOperatorId(),
                        operatorNameMap.get(log.getOperatorId()),
                        log.getOperationType(),
                        log.getTargetType(),
                        log.getTargetId(),
                        log.getContentJson(),
                        log.getCreatedAt()
                )).toList();
        return new PageResponse<>(filteredLogs.size(), records);
    }
}
