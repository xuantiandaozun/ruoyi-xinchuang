package com.xc.admin.monitor.cache.service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.connection.DataType;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import com.xc.admin.monitor.cache.domain.CacheInfo;
import com.xc.admin.monitor.cache.domain.CacheKey;
import com.xc.admin.monitor.cache.domain.CacheKeyQuery;
import com.xc.admin.monitor.cache.domain.CacheValue;
import com.xc.framework.security.TokenProperties;
import com.xc.framework.web.PageData;
import com.xc.framework.web.ServiceException;

@Service
public class CacheService {

    private static final int MAX_KEYS = 2000;
    private static final int MAX_VALUE_CHARS = 4000;

    private final TokenProperties tokenProperties;
    private final ObjectProvider<LettuceConnectionFactory> connectionFactories;
    private final ObjectMapper objectMapper;

    public CacheService(TokenProperties tokenProperties,
                        ObjectProvider<LettuceConnectionFactory> connectionFactories,
                        ObjectMapper objectMapper) {
        this.tokenProperties = tokenProperties;
        this.connectionFactories = connectionFactories;
        this.objectMapper = objectMapper;
    }

    public CacheInfo info() {
        CacheInfo info = new CacheInfo();
        LettuceConnectionFactory factory = connectionFactories.getIfAvailable();
        if (!redisEnabled() || factory == null) {
            info.setEnabled(false);
            info.setStatus("未使用");
            info.setMessage("当前未使用外部缓存，会话保存在本进程内。");
            return info;
        }
        info.setEnabled(true);
        info.setStatus("已接通");
        info.setAddress(tokenProperties.getRedis().getHost() + ":" + tokenProperties.getRedis().getPort());
        try (RedisConnection conn = factory.getConnection()) {
            fillInfo(info, conn.info("memory"), conn.info("stats"), conn.info("clients"));
        } catch (Exception e) {
            throw new ServiceException("缓存暂时无法访问，请稍后重试");
        }
        return info;
    }

    public PageData<CacheKey> pageKeys(CacheKeyQuery query) {
        LettuceConnectionFactory factory = requireFactory();
        if (query == null) {
            query = new CacheKeyQuery();
        }
        String keyword = query.getCacheKey() == null ? "" : query.getCacheKey().trim();
        String prefix = keyPrefix();
        String pattern = prefix + "*" + (StringUtils.hasText(keyword) ? keyword + "*" : "");
        List<CacheKey> all = new ArrayList<>();
        try (RedisConnection conn = factory.getConnection()) {
            ScanOptions options = ScanOptions.scanOptions().match(pattern).count(200).build();
            try (Cursor<byte[]> cursor = conn.scan(options)) {
                while (cursor.hasNext() && all.size() < MAX_KEYS) {
                    String key = new String(cursor.next(), StandardCharsets.UTF_8);
                    if (!key.startsWith(prefix)) {
                        continue;
                    }
                    CacheKey row = new CacheKey();
                    row.setCacheKey(key);
                    row.setRemainingText(ttlText(conn.ttl(key.getBytes(StandardCharsets.UTF_8))));
                    all.add(row);
                }
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("缓存暂时无法访问，请稍后重试");
        }
        return slice(all, query);
    }

    public CacheValue getValue(String cacheKey) {
        LettuceConnectionFactory factory = requireFactory();
        byte[] rawKey = ownedKey(cacheKey);
        CacheValue result = new CacheValue();
        result.setCacheKey(cacheKey.trim());
        try (RedisConnection conn = factory.getConnection()) {
            result.setRemainingText(ttlText(conn.ttl(rawKey)));
            DataType type = conn.type(rawKey);
            if (type == null || type == DataType.NONE) {
                throw new ServiceException("该缓存已不存在");
            }
            if (type != DataType.STRING) {
                result.setCacheValue("该键不是文本，无法直接阅读");
                return result;
            }
            byte[] raw = conn.get(rawKey);
            result.setCacheValue(displayValue(cacheKey, raw));
            return result;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("缓存暂时无法访问，请稍后重试");
        }
    }

    public void removeKey(String cacheKey) {
        LettuceConnectionFactory factory = requireFactory();
        byte[] rawKey = ownedKey(cacheKey);
        try (RedisConnection conn = factory.getConnection()) {
            Long deleted = conn.del(rawKey);
            if (deleted == null || deleted == 0) {
                throw new ServiceException("该缓存已不存在");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("缓存暂时无法访问，请稍后重试");
        }
    }

    public int clearOwned() {
        LettuceConnectionFactory factory = requireFactory();
        String prefix = keyPrefix();
        int deleted = 0;
        try (RedisConnection conn = factory.getConnection()) {
            ScanOptions options = ScanOptions.scanOptions().match(prefix + "*").count(200).build();
            List<byte[]> batch = new ArrayList<>();
            try (Cursor<byte[]> cursor = conn.scan(options)) {
                while (cursor.hasNext()) {
                    byte[] key = cursor.next();
                    String name = new String(key, StandardCharsets.UTF_8);
                    if (!name.startsWith(prefix)) {
                        continue;
                    }
                    batch.add(key);
                    if (batch.size() >= 100) {
                        deleted += deleteBatch(conn, batch);
                        batch.clear();
                    }
                }
            }
            if (!batch.isEmpty()) {
                deleted += deleteBatch(conn, batch);
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("缓存暂时无法访问，请稍后重试");
        }
        return deleted;
    }

    private boolean redisEnabled() {
        return "redis".equalsIgnoreCase(tokenProperties.getStore());
    }

    private LettuceConnectionFactory requireFactory() {
        LettuceConnectionFactory factory = connectionFactories.getIfAvailable();
        if (!redisEnabled() || factory == null) {
            throw new ServiceException("当前未使用外部缓存");
        }
        return factory;
    }

    private String keyPrefix() {
        String prefix = tokenProperties.getRedis().getKeyPrefix();
        if (!StringUtils.hasText(prefix)) {
            return "xc:";
        }
        return prefix.endsWith(":") ? prefix : prefix + ":";
    }

    private byte[] ownedKey(String cacheKey) {
        if (!StringUtils.hasText(cacheKey)) {
            throw new ServiceException("请选择要操作的缓存");
        }
        String key = cacheKey.trim();
        if (!key.startsWith(keyPrefix())) {
            throw new ServiceException("只能操作本系统写入的缓存");
        }
        return key.getBytes(StandardCharsets.UTF_8);
    }

    private void fillInfo(CacheInfo info, Properties memory, Properties stats, Properties clients) {
        long used = longValue(memory, "used_memory");
        info.setUsedMemory(used > 0 ? bytesText(used) : dash(textValue(memory, "used_memory_human")));
        info.setConnections(dash(textValue(clients, "connected_clients")));
        long hits = longValue(stats, "keyspace_hits");
        long misses = longValue(stats, "keyspace_misses");
        info.setHits(hits >= 0 ? String.valueOf(hits) : "—");
        info.setMisses(misses >= 0 ? String.valueOf(misses) : "—");
        long total = hits + misses;
        info.setHitRate(total <= 0 ? "—" : String.format("%.1f%%", hits * 100.0 / total));
    }

    private String displayValue(String cacheKey, byte[] raw) {
        if (raw == null || raw.length == 0) {
            return "（空）";
        }
        if (sensitiveCacheKey(cacheKey)) {
            return "******";
        }
        String text = new String(raw, StandardCharsets.UTF_8);
        if (!printable(text)) {
            return "二进制数据，无法直接阅读";
        }
        String pretty = prettyJson(text);
        if (pretty.length() > MAX_VALUE_CHARS) {
            return pretty.substring(0, MAX_VALUE_CHARS) + "\n…（已截断）";
        }
        return pretty;
    }

    private String prettyJson(String text) {
        String trimmed = text.trim();
        if (!(trimmed.startsWith("{") || trimmed.startsWith("["))) {
            return text;
        }
        try {
            JsonNode node = objectMapper.readTree(trimmed);
            mask(node);
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(node);
        } catch (Exception e) {
            return text;
        }
    }

    private void mask(JsonNode node) {
        if (node == null || !node.isObject()) {
            if (node != null && node.isArray()) {
                for (JsonNode item : node) {
                    mask(item);
                }
            }
            return;
        }
        ObjectNode object = (ObjectNode) node;
        List<String> names = new ArrayList<>();
        object.fieldNames().forEachRemaining(names::add);
        for (String name : names) {
            if (sensitiveField(name)) {
                object.put(name, "******");
            } else {
                mask(object.get(name));
            }
        }
    }

    private static boolean sensitiveCacheKey(String cacheKey) {
        if (cacheKey == null) {
            return false;
        }
        String key = cacheKey.toLowerCase(Locale.ROOT);
        return key.contains("password") || key.contains("secret") || key.contains("apikey");
    }

    private static boolean sensitiveField(String name) {
        if (name == null) {
            return false;
        }
        String key = name.toLowerCase(Locale.ROOT);
        return key.contains("password") || key.contains("secret") || "token".equals(key)
                || key.contains("apikey") || key.contains("accesskey");
    }

    private static boolean printable(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 32 && c != '\n' && c != '\r' && c != '\t') {
                return false;
            }
        }
        return true;
    }

    private static int deleteBatch(RedisConnection conn, List<byte[]> batch) {
        Long deleted = conn.del(batch.toArray(new byte[0][]));
        return deleted == null ? 0 : deleted.intValue();
    }

    private static String ttlText(Long ttl) {
        if (ttl == null) {
            return "—";
        }
        if (ttl == -1) {
            return "长期";
        }
        if (ttl < 0) {
            return "—";
        }
        if (ttl < 60) {
            return ttl + "秒";
        }
        if (ttl < 3600) {
            return (ttl / 60) + "分钟";
        }
        if (ttl < 86400) {
            return (ttl / 3600) + "小时";
        }
        return (ttl / 86400) + "天";
    }

    private static PageData<CacheKey> slice(List<CacheKey> all, CacheKeyQuery query) {
        int pageNum = query.getPageNum() < 1 ? 1 : (int) query.getPageNum();
        int pageSize = query.getPageSize() < 1 ? 10 : (int) query.getPageSize();
        if (pageSize > 1000) {
            pageSize = 1000;
        }
        int from = (pageNum - 1) * pageSize;
        if (from >= all.size()) {
            return PageData.of(new ArrayList<>(), all.size());
        }
        int to = Math.min(from + pageSize, all.size());
        return PageData.of(new ArrayList<>(all.subList(from, to)), all.size());
    }

    private static long longValue(Properties props, String key) {
        String text = textValue(props, key);
        if (!StringUtils.hasText(text)) {
            return -1;
        }
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String textValue(Properties props, String key) {
        if (props == null || key == null) {
            return "";
        }
        String direct = props.getProperty(key);
        if (StringUtils.hasText(direct)) {
            return direct;
        }
        for (String name : props.stringPropertyNames()) {
            if (name != null && name.endsWith(key)) {
                return props.getProperty(name);
            }
        }
        return "";
    }

    private static String dash(String value) {
        return StringUtils.hasText(value) ? value : "—";
    }

    private static String bytesText(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024) {
            return String.format("%.1f KB", kb);
        }
        double mb = kb / 1024.0;
        if (mb < 1024) {
            return String.format("%.1f MB", mb);
        }
        return String.format("%.2f GB", mb / 1024.0);
    }
}
