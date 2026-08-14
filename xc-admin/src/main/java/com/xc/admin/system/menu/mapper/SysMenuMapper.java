package com.xc.admin.system.menu.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.xc.admin.system.menu.domain.SysMenu;

@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    List<String> selectPermsByUserId(@Param("userId") Long userId);

    List<SysMenu> selectRouterMenusByUserId(@Param("userId") Long userId);

    List<SysMenu> selectAllRouterMenus();

    List<SysMenu> selectMenusByUserId(@Param("userId") Long userId);

    List<Long> selectMenuIdsByUserId(@Param("userId") Long userId);
}
