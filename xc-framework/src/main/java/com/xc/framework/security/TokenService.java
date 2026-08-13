package com.xc.framework.security;

import com.xc.common.core.LoginUser;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * P0 内存令牌。单机开发够用，后面要集群再换存储。
 */
@Service
public class TokenService {

    private final Map<String, LoginUser> tokens = new ConcurrentHashMap<>();

    public String create(LoginUser user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        user.setToken(token);
        tokens.put(token, user);
        return token;
    }

    public LoginUser get(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        return tokens.get(token);
    }

    public void remove(String token) {
        if (token != null) {
            tokens.remove(token);
        }
    }
}
