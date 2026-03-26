package com.zhangbo.exam.admin;

import java.util.List;

public final class AdminSessionReceiverBatchRetrySupport {

    private AdminSessionReceiverBatchRetrySupport() {
    }

    public static String requestJson() {
        return """
                {
                  "receiverIds": [5001, 5002]
                }
                """;
    }

    public static List<Long> ids() {
        return List.of(5001L, 5002L);
    }
}
