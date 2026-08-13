package com.xc.admin.system.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.xc.admin.system.user.domain.SysUser;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    int countByUserName(@Param("userName") String userName, @Param("excludeId") Long excludeId);
}
