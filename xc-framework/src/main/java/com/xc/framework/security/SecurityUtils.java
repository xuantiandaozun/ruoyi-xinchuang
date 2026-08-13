package com.xc.framework.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof LoginUser) {
            return (LoginUser) principal;
        }
        return null;
    }

    public static String getUsername() {
        LoginUser user = getLoginUser();
        return user == null || user.getUserName() == null ? "" : user.getUserName();
    }

    public static boolean isAdmin(Long userId) {
        return userId != null && userId == 1L;
    }
}
