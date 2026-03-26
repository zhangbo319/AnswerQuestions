package com.zhangbo.exam.admin.support;

public final class AdminSessionSendCardLogListSupport {

    private AdminSessionSendCardLogListSupport() {
    }

    public static String requestJson() {
        return """
                {
                  "receiverId": 5001,
                  "operationType": "retry_send_card_item",
                  "success": false,
                  "errorCode": 20002,
                  "rawErrorCode": "20002",
                  "batchNo": "RETRY-002",
                  "createdAtFrom": "2026-03-24T13:00:00",
                  "createdAtTo": "2026-03-24T15:00:00",
                  "pageNo": 1,
                  "pageSize": 20
                }
                """;
    }
}
