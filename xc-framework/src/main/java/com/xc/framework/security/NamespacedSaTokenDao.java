package com.xc.framework.security;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.util.StringUtils;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.session.SaSession;

/**
 * 会话键加前缀，避免与同 Redis 上其它 Sa-Token / 若依应用撞车。
 * 读到无法反序列化的旧值时当作未命中并清除，登录不再被旧缓存打断。
 */
public class NamespacedSaTokenDao implements SaTokenDao {

    private static final Logger log = LoggerFactory.getLogger(NamespacedSaTokenDao.class);

    private final SaTokenDao delegate;
    private final String keyPrefix;

    public NamespacedSaTokenDao(SaTokenDao delegate, String keyPrefix) {
        this.delegate = delegate;
        this.keyPrefix = normalizePrefix(keyPrefix);
    }

    static String normalizePrefix(String keyPrefix) {
        if (!StringUtils.hasText(keyPrefix)) {
            return "";
        }
        String prefix = keyPrefix.trim();
        return prefix.endsWith(":") ? prefix : prefix + ":";
    }

    private String k(String key) {
        if (!StringUtils.hasText(keyPrefix) || key == null) {
            return key;
        }
        return keyPrefix + key;
    }

    @Override
    public String get(String key) {
        return delegate.get(k(key));
    }

    @Override
    public void set(String key, String value, long timeout) {
        delegate.set(k(key), value, timeout);
    }

    @Override
    public void update(String key, String value) {
        delegate.update(k(key), value);
    }

    @Override
    public void delete(String key) {
        delegate.delete(k(key));
    }

    @Override
    public long getTimeout(String key) {
        return delegate.getTimeout(k(key));
    }

    @Override
    public void updateTimeout(String key, long timeout) {
        delegate.updateTimeout(k(key), timeout);
    }

    @Override
    public Object getObject(String key) {
        String namespaced = k(key);
        try {
            return delegate.getObject(namespaced);
        } catch (SerializationException e) {
            log.warn("会话缓存无法读取，已清除后按未登录处理: {}", namespaced);
            delegate.deleteObject(namespaced);
            return null;
        }
    }

    @Override
    public void setObject(String key, Object object, long timeout) {
        delegate.setObject(k(key), object, timeout);
    }

    @Override
    public void updateObject(String key, Object object) {
        delegate.updateObject(k(key), object);
    }

    @Override
    public void deleteObject(String key) {
        delegate.deleteObject(k(key));
    }

    @Override
    public long getObjectTimeout(String key) {
        return delegate.getObjectTimeout(k(key));
    }

    @Override
    public void updateObjectTimeout(String key, long timeout) {
        delegate.updateObjectTimeout(k(key), timeout);
    }

    @Override
    public SaSession getSession(String sessionId) {
        Object stored = getObject(sessionId);
        if (stored == null) {
            return null;
        }
        if (stored instanceof SaSession) {
            return (SaSession) stored;
        }
        log.warn("会话缓存类型不兼容，已清除后按未登录处理: {}", k(sessionId));
        deleteObject(sessionId);
        return null;
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public List searchData(String prefix, String keyword, int start, int size, boolean sortType) {
        List keys = delegate.searchData(k(prefix), keyword, start, size, sortType);
        if (!StringUtils.hasText(keyPrefix) || keys == null || keys.isEmpty()) {
            return keys;
        }
        List stripped = new ArrayList(keys.size());
        for (Object key : keys) {
            String s = String.valueOf(key);
            if (s.startsWith(keyPrefix)) {
                stripped.add(s.substring(keyPrefix.length()));
            } else {
                stripped.add(s);
            }
        }
        return stripped;
    }
}
