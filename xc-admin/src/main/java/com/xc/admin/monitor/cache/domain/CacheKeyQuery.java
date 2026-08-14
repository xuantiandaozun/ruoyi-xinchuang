package com.xc.admin.monitor.cache.domain;

import com.xc.framework.web.PageQuery;

public class CacheKeyQuery extends PageQuery {

    private String cacheKey;

    public String getCacheKey() {
        return cacheKey;
    }

    public void setCacheKey(String cacheKey) {
        this.cacheKey = cacheKey;
    }
}
