package com.xc.admin.system.role.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysRoleDeptMapper {

    @Delete("DELETE FROM SYS_ROLE_DEPT WHERE DEPT_ID = #{deptId}")
    int deleteByDeptId(@Param("deptId") Long deptId);
}
