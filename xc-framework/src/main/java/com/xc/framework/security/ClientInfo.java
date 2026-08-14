package com.xc.framework.security;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 当前请求的客户端信息。供登录日志、操作记录使用。
 */
public final class ClientInfo {

    private ClientInfo() {
    }

    public static String ip() {
        HttpServletRequest request = request();
        if (request == null) {
            return "";
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int comma = forwarded.indexOf(',');
            return comma > 0 ? forwarded.substring(0, comma).trim() : forwarded.trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr() == null ? "" : request.getRemoteAddr();
    }

    public static String method() {
        HttpServletRequest request = request();
        return request == null || request.getMethod() == null ? "" : request.getMethod();
    }

    public static String uri() {
        HttpServletRequest request = request();
        return request == null || request.getRequestURI() == null ? "" : request.getRequestURI();
    }

    public static String userAgent() {
        HttpServletRequest request = request();
        if (request == null) {
            return "";
        }
        String agent = request.getHeader("User-Agent");
        if (agent == null || agent.isBlank()) {
            return "";
        }
        String trimmed = agent.trim();
        return trimmed.length() > 200 ? trimmed.substring(0, 200) : trimmed;
    }

    private static HttpServletRequest request() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes)) {
            return null;
        }
        return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
    }
}
