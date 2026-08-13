package com.xc.admin.system.role.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysRoleMenuMapper {

    @Select("SELECT MENU_ID FROM SYS_ROLE_MENU WHERE ROLE_ID = #{roleId}")
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);

    @Delete("DELETE FROM SYS_ROLE_MENU WHERE ROLE_ID = #{roleId}")
    int deleteByRoleId(@Param("roleId") Long roleId);

    @Delete("DELETE FROM SYS_ROLE_MENU WHERE MENU_ID = #{menuId}")
    int deleteByMenuId(@Param("menuId") Long menuId);

    @Insert("INSERT INTO SYS_ROLE_MENU (ROLE_ID, MENU_ID) VALUES (#{roleId}, #{menuId})")
    int insert(@Param("roleId") Long roleId, @Param("menuId") Long menuId);
}
