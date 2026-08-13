package com.xc.admin.system.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysUserRoleMapper {

    @Select("SELECT ROLE_ID FROM SYS_USER_ROLE WHERE USER_ID = #{userId}")
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    @Select("SELECT USER_ID FROM SYS_USER_ROLE WHERE ROLE_ID = #{roleId}")
    List<Long> selectUserIdsByRoleId(@Param("roleId") Long roleId);

    @Delete("DELETE FROM SYS_USER_ROLE WHERE USER_ID = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    @Delete("DELETE FROM SYS_USER_ROLE WHERE ROLE_ID = #{roleId}")
    int deleteByRoleId(@Param("roleId") Long roleId);

    @Insert("INSERT INTO SYS_USER_ROLE (USER_ID, ROLE_ID) VALUES (#{userId}, #{roleId})")
    int insert(@Param("userId") Long userId, @Param("roleId") Long roleId);
}
