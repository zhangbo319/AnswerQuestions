package com.zhangbo.exam.domain.log.service;

import com.zhangbo.exam.admin.dto.OperationLogQueryDto;
import com.zhangbo.exam.admin.vo.OperationLogListItemVo;
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OperationLogServiceImplTests {

    @Mock
    private ReportExportJobLogMapper reportExportJobLogMapper;

    @Mock
    private FeishuUserMapper feishuUserMapper;

    @InjectMocks
    private OperationLogServiceImpl operationLogService;

    @Test
    void shouldListOperationLogsWithFilters() {
        when(reportExportJobLogMapper.selectList(any())).thenReturn(List.of(
                buildLog(1L, 0L, "submit", "report_export_job", 9001L, LocalDateTime.of(2026, 3, 24, 12, 0)),
                buildLog(2L, 0L, "cancel", "report_export_job", 9001L, LocalDateTime.of(2026, 3, 24, 12, 10)),
                buildLog(3L, 1L, "submit", "session", 2001L, LocalDateTime.of(2026, 3, 23, 12, 0))
        ));
        when(feishuUserMapper.selectBatchIds(List.of(0L))).thenReturn(List.of(buildUser(0L, "系统")));

        var result = operationLogService.list(new OperationLogQueryDto(
                "report_export_job",
                0L,
                "submit",
                9001L,
                LocalDateTime.of(2026, 3, 24, 0, 0),
                LocalDateTime.of(2026, 3, 24, 23, 59, 59),
                1,
                10
        ));

        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        OperationLogListItemVo item = result.getRecords().get(0);
        assertEquals("report_export_job", item.targetType());
        assertEquals("submit", item.operationType());
        assertEquals("系统", item.operatorName());
    }

    private ReportExportJobLogEntity buildLog(Long id,
                                              Long operatorId,
                                              String operationType,
                                              String targetType,
                                              Long targetId,
                                              LocalDateTime createdAt) {
        ReportExportJobLogEntity entity = new ReportExportJobLogEntity();
        entity.setId(id);
        entity.setSessionId(2001L);
        entity.setPaperId(null);
        entity.setOperatorId(operatorId);
        entity.setOperationType(operationType);
        entity.setTargetType(targetType);
        entity.setTargetId(targetId);
        entity.setContentJson("{\"jobStatus\":\"processing\"}");
        entity.setCreatedAt(createdAt);
        return entity;
    }

    private FeishuUserEntity buildUser(Long id, String name) {
        FeishuUserEntity user = new FeishuUserEntity();
        user.setId(id);
        user.setName(name);
        return user;
    }
}
