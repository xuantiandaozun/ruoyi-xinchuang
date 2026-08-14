package com.xc.admin.monitor.online.domain;

import com.xc.framework.web.PageQuery;

public class OnlineUserQuery extends PageQuery {

    private String userName;

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
