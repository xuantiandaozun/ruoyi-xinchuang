package com.xc.admin.system.dict.service;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.xc.admin.system.dict.domain.DictDataQuery;
import com.xc.admin.system.dict.domain.DictTypeQuery;
import com.xc.admin.system.dict.domain.SysDictData;
import com.xc.admin.system.dict.domain.SysDictType;
import com.xc.admin.system.dict.mapper.SysDictDataMapper;
import com.xc.admin.system.dict.mapper.SysDictTypeMapper;
import com.xc.framework.security.SecurityUtils;
import com.xc.framework.web.PageData;
import com.xc.framework.web.ServiceException;

@Service
public class DictService {

    private final SysDictTypeMapper sysDictTypeMapper;
    private final SysDictDataMapper sysDictDataMapper;

    public DictService(SysDictTypeMapper sysDictTypeMapper, SysDictDataMapper sysDictDataMapper) {
        this.sysDictTypeMapper = sysDictTypeMapper;
        this.sysDictDataMapper = sysDictDataMapper;
    }

    public PageData<SysDictType> pageTypes(DictTypeQuery query) {
        LambdaQueryWrapper<SysDictType> wrapper = new LambdaQueryWrapper<SysDictType>()
                .like(StringUtils.hasText(query.getDictName()), SysDictType::getDictName, query.getDictName())
                .like(StringUtils.hasText(query.getDictType()), SysDictType::getDictType, query.getDictType())
                .eq(StringUtils.hasText(query.getStatus()), SysDictType::getStatus, query.getStatus())
                .orderByAsc(SysDictType::getDictId);
        Page<SysDictType> page = sysDictTypeMapper.selectPage(query.toPage(), wrapper);
        return PageData.of(page);
    }

    public SysDictType getType(Long dictId) {
        SysDictType type = sysDictTypeMapper.selectById(dictId);
        if (type == null) {
            throw new ServiceException("字典不存在");
        }
        return type;
    }

    @Transactional(rollbackFor = Exception.class)
    public void addType(SysDictType type) {
        validateType(type);
        if (sysDictTypeMapper.countByDictType(type.getDictType().trim(), null) > 0) {
            throw new ServiceException("字典类型已被使用");
        }
        Date now = new Date();
        String operator = SecurityUtils.getUsername();
        type.setDictId(null);
        type.setDictName(type.getDictName().trim());
        type.setDictType(type.getDictType().trim());
        if (!StringUtils.hasText(type.getStatus())) {
            type.setStatus("0");
        }
        type.setCreateBy(operator);
        type.setCreateTime(now);
        type.setUpdateBy(operator);
        type.setUpdateTime(now);
        sysDictTypeMapper.insert(type);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateType(SysDictType type) {
        if (type.getDictId() == null) {
            throw new ServiceException("请选择要修改的字典");
        }
        SysDictType existing = sysDictTypeMapper.selectById(type.getDictId());
        if (existing == null) {
            throw new ServiceException("字典不存在");
        }
        validateType(type);
        String newType = type.getDictType().trim();
        if (sysDictTypeMapper.countByDictType(newType, type.getDictId()) > 0) {
            throw new ServiceException("字典类型已被使用");
        }
        Date now = new Date();
        sysDictTypeMapper.update(null, new LambdaUpdateWrapper<SysDictType>()
                .eq(SysDictType::getDictId, type.getDictId())
                .set(SysDictType::getDictName, type.getDictName().trim())
                .set(SysDictType::getDictType, newType)
                .set(SysDictType::getStatus, StringUtils.hasText(type.getStatus()) ? type.getStatus() : "0")
                .set(SysDictType::getRemark, type.getRemark() == null ? "" : type.getRemark().trim())
                .set(SysDictType::getUpdateBy, SecurityUtils.getUsername())
                .set(SysDictType::getUpdateTime, now));
        if (!newType.equals(existing.getDictType())) {
            sysDictDataMapper.update(null, new LambdaUpdateWrapper<SysDictData>()
                    .eq(SysDictData::getDictType, existing.getDictType())
                    .set(SysDictData::getDictType, newType));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeTypes(Long[] dictIds) {
        if (dictIds == null || dictIds.length == 0) {
            throw new ServiceException("请选择要删除的字典");
        }
        for (Long dictId : dictIds) {
            SysDictType type = sysDictTypeMapper.selectById(dictId);
            if (type == null) {
                continue;
            }
            sysDictDataMapper.delete(new LambdaQueryWrapper<SysDictData>().eq(SysDictData::getDictType, type.getDictType()));
            sysDictTypeMapper.deleteById(dictId);
        }
    }

    public PageData<SysDictData> pageData(DictDataQuery query) {
        if (!StringUtils.hasText(query.getDictType())) {
            throw new ServiceException("请先选择字典");
        }
        LambdaQueryWrapper<SysDictData> wrapper = new LambdaQueryWrapper<SysDictData>()
                .eq(SysDictData::getDictType, query.getDictType())
                .like(StringUtils.hasText(query.getDictLabel()), SysDictData::getDictLabel, query.getDictLabel())
                .eq(StringUtils.hasText(query.getStatus()), SysDictData::getStatus, query.getStatus())
                .orderByAsc(SysDictData::getDictSort)
                .orderByAsc(SysDictData::getDictCode);
        Page<SysDictData> page = sysDictDataMapper.selectPage(query.toPage(), wrapper);
        return PageData.of(page);
    }

    public List<SysDictData> listByType(String dictType) {
        if (!StringUtils.hasText(dictType)) {
            throw new ServiceException("请指定字典类型");
        }
        return sysDictDataMapper.selectList(new LambdaQueryWrapper<SysDictData>()
                .eq(SysDictData::getDictType, dictType)
                .eq(SysDictData::getStatus, "0")
                .orderByAsc(SysDictData::getDictSort)
                .orderByAsc(SysDictData::getDictCode));
    }

    public SysDictData getData(Long dictCode) {
        SysDictData data = sysDictDataMapper.selectById(dictCode);
        if (data == null) {
            throw new ServiceException("字典项不存在");
        }
        return data;
    }

    public void addData(SysDictData data) {
        validateData(data);
        Date now = new Date();
        String operator = SecurityUtils.getUsername();
        data.setDictCode(null);
        fillDataDefaults(data);
        data.setCreateBy(operator);
        data.setCreateTime(now);
        data.setUpdateBy(operator);
        data.setUpdateTime(now);
        sysDictDataMapper.insert(data);
    }

    public void updateData(SysDictData data) {
        if (data.getDictCode() == null) {
            throw new ServiceException("请选择要修改的字典项");
        }
        if (sysDictDataMapper.selectById(data.getDictCode()) == null) {
            throw new ServiceException("字典项不存在");
        }
        validateData(data);
        fillDataDefaults(data);
        sysDictDataMapper.update(null, new LambdaUpdateWrapper<SysDictData>()
                .eq(SysDictData::getDictCode, data.getDictCode())
                .set(SysDictData::getDictSort, data.getDictSort())
                .set(SysDictData::getDictLabel, data.getDictLabel().trim())
                .set(SysDictData::getDictValue, data.getDictValue().trim())
                .set(SysDictData::getDictType, data.getDictType().trim())
                .set(SysDictData::getListClass, data.getListClass())
                .set(SysDictData::getIsDefault, data.getIsDefault())
                .set(SysDictData::getStatus, data.getStatus())
                .set(SysDictData::getRemark, data.getRemark() == null ? "" : data.getRemark().trim())
                .set(SysDictData::getUpdateBy, SecurityUtils.getUsername())
                .set(SysDictData::getUpdateTime, new Date()));
    }

    public void removeData(Long[] dictCodes) {
        if (dictCodes == null || dictCodes.length == 0) {
            throw new ServiceException("请选择要删除的字典项");
        }
        for (Long dictCode : dictCodes) {
            sysDictDataMapper.deleteById(dictCode);
        }
    }

    private void validateType(SysDictType type) {
        if (type == null || !StringUtils.hasText(type.getDictName()) || !StringUtils.hasText(type.getDictType())) {
            throw new ServiceException("请填写字典名称和类型");
        }
        String dictType = type.getDictType().trim();
        if (dictType.contains(" ") || dictType.length() > 64) {
            throw new ServiceException("字典类型不能含空格，最多 64 位");
        }
    }

    private void validateData(SysDictData data) {
        if (data == null || !StringUtils.hasText(data.getDictType())
                || !StringUtils.hasText(data.getDictLabel())
                || !StringUtils.hasText(data.getDictValue())) {
            throw new ServiceException("请填写标签和取值");
        }
    }

    private void fillDataDefaults(SysDictData data) {
        data.setDictLabel(data.getDictLabel().trim());
        data.setDictValue(data.getDictValue().trim());
        data.setDictType(data.getDictType().trim());
        if (data.getDictSort() == null) {
            data.setDictSort(0);
        }
        if (!StringUtils.hasText(data.getStatus())) {
            data.setStatus("0");
        }
        if (!StringUtils.hasText(data.getIsDefault())) {
            data.setIsDefault("N");
        }
        if (data.getListClass() == null) {
            data.setListClass("");
        }
    }
}
