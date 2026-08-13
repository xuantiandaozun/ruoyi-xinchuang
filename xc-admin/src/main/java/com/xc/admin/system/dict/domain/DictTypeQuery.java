package com.xc.admin.system.dict.domain;

import com.xc.framework.web.PageQuery;

public class DictTypeQuery extends PageQuery {

    private String dictName;
    private String dictType;
    private String status;

    public String getDictName() {
        return dictName;
    }

    public void setDictName(String dictName) {
        this.dictName = dictName;
    }

    public String getDictType() {
        return dictType;
    }

    public void setDictType(String dictType) {
        this.dictType = dictType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
