package com.xc.framework.security;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.dao.SaTokenDaoRedisJackson;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.util.StringUtils;

@Configuration
@EnableConfigurationProperties(TokenProperties.class)
public class SaTokenRedisConfiguration {

    @Bean
    @ConditionalOnProperty(name = "xc.token.store", havingValue = "redis", matchIfMissing = true)
    public LettuceConnectionFactory tokenRedisConnectionFactory(TokenProperties properties) {
        TokenProperties.Redis redis = properties.getRedis();
        RedisStandaloneConfiguration conf = new RedisStandaloneConfiguration();
        conf.setHostName(redis.getHost());
        conf.setPort(redis.getPort());
        conf.setDatabase(redis.getDatabase());
        if (StringUtils.hasText(redis.getPassword())) {
            conf.setPassword(redis.getPassword());
        }
        LettuceConnectionFactory factory = new LettuceConnectionFactory(conf);
        factory.afterPropertiesSet();
        try {
            factory.getConnection().ping();
        } catch (Exception e) {
            throw new IllegalStateException("会话缓存连不上，请检查 xc.token.redis 地址，或显式设置 xc.token.store=memory", e);
        }
        return factory;
    }

    @Bean
    @ConditionalOnProperty(name = "xc.token.store", havingValue = "redis", matchIfMissing = true)
    public SaTokenDao saTokenDaoRedisJackson(LettuceConnectionFactory tokenRedisConnectionFactory,
                                            TokenProperties properties) {
        SaTokenDaoRedisJackson dao = new SaTokenDaoRedisJackson();
        dao.init(tokenRedisConnectionFactory);
        return new NamespacedSaTokenDao(dao, properties.getRedis().getKeyPrefix());
    }
}
