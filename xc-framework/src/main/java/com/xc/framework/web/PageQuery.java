package com.xc.framework.web;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 列表分页入参。页大小上限与适配层拦截器一致。
 */
public class PageQuery {

    private long pageNum = 1;
    private long pageSize = 10;

    public <T> Page<T> toPage() {
        long num = pageNum < 1 ? 1 : pageNum;
        long size = pageSize < 1 ? 10 : pageSize;
        if (size > 1000) {
            size = 1000;
        }
        return new Page<>(num, size);
    }

    public long getPageNum() {
        return pageNum;
    }

    public void setPageNum(long pageNum) {
        this.pageNum = pageNum;
    }

    public long getPageSize() {
        return pageSize;
    }

    public void setPageSize(long pageSize) {
        this.pageSize = pageSize;
    }
}
