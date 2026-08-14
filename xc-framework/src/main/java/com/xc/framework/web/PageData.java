package com.xc.framework.web;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.Collections;
import java.util.List;

/**
 * 分页结果，放在 AjaxResult.data 里。
 */
public class PageData<T> {

    private long total;
    private List<T> records;

    public static <T> PageData<T> of(IPage<T> page) {
        PageData<T> data = new PageData<>();
        data.total = page.getTotal();
        data.records = page.getRecords() == null ? Collections.emptyList() : page.getRecords();
        return data;
    }

    public static <T> PageData<T> of(List<T> records, long total) {
        PageData<T> data = new PageData<>();
        data.total = total;
        data.records = records == null ? Collections.emptyList() : records;
        return data;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public List<T> getRecords() {
        return records;
    }

    public void setRecords(List<T> records) {
        this.records = records;
    }
}
