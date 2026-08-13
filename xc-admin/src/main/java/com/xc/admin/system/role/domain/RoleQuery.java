package com.xc.admin.system.role.domain;

import com.xc.framework.web.PageQuery;

public class RoleQuery extends PageQuery {

    private String roleName;
    private String roleKey;
    private String status;

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getRoleKey() {
        return roleKey;
    }

    public void setRoleKey(String roleKey) {
        this.roleKey = roleKey;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
