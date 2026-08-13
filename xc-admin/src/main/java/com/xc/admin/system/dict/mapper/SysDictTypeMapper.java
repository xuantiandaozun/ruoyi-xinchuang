package com.xc.admin.system.dict.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.xc.admin.system.dict.domain.SysDictType;

@Mapper
public interface SysDictTypeMapper extends BaseMapper<SysDictType> {

    int countByDictType(@Param("dictType") String dictType, @Param("excludeId") Long excludeId);
}
