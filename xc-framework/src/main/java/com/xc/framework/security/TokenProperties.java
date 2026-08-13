package com.xc.framework.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "xc.token")
public class TokenProperties {

    /**
     * redis：默认，Redis 协议（现场可换成国产兼容缓存）。
     * memory：无缓存时显式指定。
     */
    private String store = "redis";

    private Redis redis = new Redis();

    public String getStore() {
        return store;
    }

    public void setStore(String store) {
        this.store = store;
    }

    public Redis getRedis() {
        return redis;
    }

    public void setRedis(Redis redis) {
        this.redis = redis;
    }

    public static class Redis {
        private String host = "127.0.0.1";
        private int port = 6379;
        private String password = "";
        private int database = 0;
        /**
         * 会话键前缀。本机 Redis 常被其它若依 / Sa-Token 占用 0 号库，不加前缀会读到对方会话。
         */
        private String keyPrefix = "xc:";

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public int getDatabase() {
            return database;
        }

        public void setDatabase(int database) {
            this.database = database;
        }

        public String getKeyPrefix() {
            return keyPrefix;
        }

        public void setKeyPrefix(String keyPrefix) {
            this.keyPrefix = keyPrefix;
        }
    }
}
