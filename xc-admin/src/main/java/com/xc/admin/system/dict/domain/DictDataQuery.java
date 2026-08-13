package com.xc.admin.system.dict.domain;

import com.xc.framework.web.PageQuery;

public class DictDataQuery extends PageQuery {

    private String dictType;
    private String dictLabel;
    private String status;

    public String getDictType() {
        return dictType;
    }

    public void setDictType(String dictType) {
        this.dictType = dictType;
    }

    public String getDictLabel() {
        return dictLabel;
    }

    public void setDictLabel(String dictLabel) {
        this.dictLabel = dictLabel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
