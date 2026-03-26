package com.zhangbo.exam.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.admin.controller.AdminOperationLogController;
import com.zhangbo.exam.admin.dto.OperationLogQueryDto;
import com.zhangbo.exam.admin.vo.OperationLogListItemVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.log.service.OperationLogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminOperationLogController.class)
class AdminOperationLogControllerTests {

    private static final String AUTHORIZATION = "Bearer admin-token";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OperationLogService operationLogService;

    @MockBean
    private AdminPermissionGuard adminPermissionGuard;

    @Test
    void shouldReturnOperationLogList() throws Exception {
        when(operationLogService.list(any(OperationLogQueryDto.class))).thenReturn(
                new PageResponse<>(1, List.of(
                        new OperationLogListItemVo(
                                1L,
                                2001L,
                                null,
                                0L,
                                "系统",
                                "submit",
                                "report_export_job",
                                9001L,
                                "{\"jobStatus\":\"processing\"}",
                                LocalDateTime.of(2026, 3, 24, 12, 30)
                        )
                ))
        );
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "operationlog:list");

        mockMvc.perform(post("/admin/operation-log/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new OperationLogQueryDto(
                                        "report_export_job",
                                        0L,
                                        "submit",
                                        9001L,
                                        LocalDateTime.of(2026, 3, 24, 0, 0),
                                        LocalDateTime.of(2026, 3, 24, 23, 59, 59),
                                        1,
                                        10
                                )
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].targetType").value("report_export_job"))
                .andExpect(jsonPath("$.data.records[0].operationType").value("submit"))
                .andExpect(jsonPath("$.data.records[0].operatorName").value("系统"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "operationlog:list");

        verify(operationLogService).list(argThat((OperationLogQueryDto dto) ->
                "report_export_job".equals(dto.targetType())
                        && dto.operatorId().equals(0L)
                        && "submit".equals(dto.operationType())
                        && dto.targetId().equals(9001L)
                        && LocalDateTime.of(2026, 3, 24, 0, 0).equals(dto.createdAtFrom())
                        && LocalDateTime.of(2026, 3, 24, 23, 59, 59).equals(dto.createdAtTo())
                        && dto.pageNo().equals(1)
                        && dto.pageSize().equals(10)
        ));
    }
}
