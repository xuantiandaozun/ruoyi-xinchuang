package com.xc.admin.system.role.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.xc.admin.system.role.domain.SysRole;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    int countByRoleKey(@Param("roleKey") String roleKey, @Param("excludeId") Long excludeId);

    List<String> selectRoleKeysByUserId(@Param("userId") Long userId);
}
