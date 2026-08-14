package com.xc.admin.system.config.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.xc.admin.system.config.domain.SysConfig;

@Mapper
public interface SysConfigMapper extends BaseMapper<SysConfig> {

    int countByConfigKey(@Param("configKey") String configKey, @Param("excludeId") Long excludeId);
}
