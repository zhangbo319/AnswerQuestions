package com.zhangbo.exam.common.api;

import java.util.List;

public class PageResponse<T> {

    private final long total;
    private final List<T> records;

    public PageResponse(long total, List<T> records) {
        this.total = total;
        this.records = records;
    }

    public long getTotal() {
        return total;
    }

    public List<T> getRecords() {
        return records;
    }
}
