package com.xc.admin.system.config.service;

import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.xc.admin.system.config.domain.ConfigQuery;
import com.xc.admin.system.config.domain.SysConfig;
import com.xc.admin.system.config.mapper.SysConfigMapper;
import com.xc.framework.security.SecurityUtils;
import com.xc.framework.web.PageData;
import com.xc.framework.web.ServiceException;

@Service
public class ConfigService {

    private final SysConfigMapper sysConfigMapper;

    public ConfigService(SysConfigMapper sysConfigMapper) {
        this.sysConfigMapper = sysConfigMapper;
    }

    public PageData<SysConfig> page(ConfigQuery query) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<SysConfig>()
                .like(StringUtils.hasText(query.getConfigName()), SysConfig::getConfigName, query.getConfigName())
                .like(StringUtils.hasText(query.getConfigKey()), SysConfig::getConfigKey, query.getConfigKey())
                .eq(StringUtils.hasText(query.getConfigType()), SysConfig::getConfigType, query.getConfigType())
                .orderByAsc(SysConfig::getConfigId);
        Page<SysConfig> page = sysConfigMapper.selectPage(query.toPage(), wrapper);
        maskSecrets(page.getRecords());
        return PageData.of(page);
    }

    public SysConfig get(Long configId) {
        SysConfig config = sysConfigMapper.selectById(configId);
        if (config == null) {
            throw new ServiceException("参数不存在");
        }
        config.setSecret(isSecretKey(config.getConfigKey()));
        return config;
    }

    public String getValue(String configKey) {
        if (!StringUtils.hasText(configKey)) {
            return null;
        }
        SysConfig config = sysConfigMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, configKey.trim()));
        return config == null ? null : config.getConfigValue();
    }

    public boolean getBoolean(String configKey, boolean defaultValue) {
        String value = getValue(configKey);
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if ("true".equals(normalized) || "1".equals(normalized) || "y".equals(normalized) || "yes".equals(normalized)) {
            return true;
        }
        if ("false".equals(normalized) || "0".equals(normalized) || "n".equals(normalized) || "no".equals(normalized)) {
            return false;
        }
        return defaultValue;
    }

    @Transactional(rollbackFor = Exception.class)
    public void add(SysConfig config) {
        validate(config, null);
        Date now = new Date();
        String operator = SecurityUtils.getUsername();
        config.setConfigId(null);
        config.setConfigName(config.getConfigName().trim());
        config.setConfigKey(config.getConfigKey().trim());
        config.setConfigValue(blankToEmpty(config.getConfigValue()));
        config.setConfigType("N");
        config.setRemark(blankToEmpty(config.getRemark()));
        config.setCreateBy(operator);
        config.setCreateTime(now);
        config.setUpdateBy(operator);
        config.setUpdateTime(now);
        sysConfigMapper.insert(config);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(SysConfig config) {
        if (config.getConfigId() == null) {
            throw new ServiceException("请选择要修改的参数");
        }
        SysConfig existing = sysConfigMapper.selectById(config.getConfigId());
        if (existing == null) {
            throw new ServiceException("参数不存在");
        }
        validate(config, config.getConfigId());
        String newKey = config.getConfigKey().trim();
        if (existing.isBuiltIn() && !newKey.equals(existing.getConfigKey())) {
            throw new ServiceException("系统内置参数不能改键名");
        }
        Date now = new Date();
        sysConfigMapper.update(null, new LambdaUpdateWrapper<SysConfig>()
                .eq(SysConfig::getConfigId, config.getConfigId())
                .set(SysConfig::getConfigName, config.getConfigName().trim())
                .set(SysConfig::getConfigKey, newKey)
                .set(SysConfig::getConfigValue, blankToEmpty(config.getConfigValue()))
                .set(SysConfig::getRemark, blankToEmpty(config.getRemark()))
                .set(SysConfig::getUpdateBy, SecurityUtils.getUsername())
                .set(SysConfig::getUpdateTime, now));
    }

    @Transactional(rollbackFor = Exception.class)
    public void remove(Long[] configIds) {
        if (configIds == null || configIds.length == 0) {
            throw new ServiceException("请选择要删除的参数");
        }
        for (Long configId : configIds) {
            SysConfig existing = sysConfigMapper.selectById(configId);
            if (existing == null) {
                continue;
            }
            if (existing.isBuiltIn()) {
                throw new ServiceException("系统内置参数不能删除，可改取值");
            }
            sysConfigMapper.deleteById(configId);
        }
    }

    static boolean isSecretKey(String configKey) {
        if (!StringUtils.hasText(configKey)) {
            return false;
        }
        String key = configKey.toLowerCase(Locale.ROOT);
        return key.contains("password")
                || key.contains("secret")
                || key.contains("token")
                || key.contains("apikey")
                || key.contains("accesskey")
                || key.contains("appkey");
    }

    private void validate(SysConfig config, Long excludeId) {
        if (config == null || !StringUtils.hasText(config.getConfigName()) || !StringUtils.hasText(config.getConfigKey())) {
            throw new ServiceException("请填写名称和键名");
        }
        if (config.getConfigName().trim().length() > 128) {
            throw new ServiceException("名称最多 128 字");
        }
        String key = config.getConfigKey().trim();
        if (key.length() > 128 || key.contains(" ") || !key.matches("[A-Za-z][A-Za-z0-9._-]*")) {
            throw new ServiceException("键名为英文开头，可含数字、点、下划线和连字符");
        }
        if (config.getConfigValue() != null && config.getConfigValue().length() > 500) {
            throw new ServiceException("取值最多 500 字");
        }
        if (config.getRemark() != null && config.getRemark().length() > 500) {
            throw new ServiceException("备注最多 500 字");
        }
        if (sysConfigMapper.countByConfigKey(key, excludeId) > 0) {
            throw new ServiceException("键名已被使用");
        }
    }

    private void maskSecrets(List<SysConfig> records) {
        if (records == null) {
            return;
        }
        for (SysConfig config : records) {
            boolean secret = isSecretKey(config.getConfigKey());
            config.setSecret(secret);
            if (secret) {
                config.setConfigValue("******");
            }
        }
    }

    private static String blankToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
