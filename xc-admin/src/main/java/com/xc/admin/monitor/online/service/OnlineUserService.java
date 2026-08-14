package com.xc.admin.monitor.online.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;

import com.xc.admin.monitor.online.domain.OnlineUser;
import com.xc.admin.monitor.online.domain.OnlineUserQuery;
import com.xc.framework.security.LoginUser;
import com.xc.framework.security.SecurityUtils;
import com.xc.framework.web.PageData;
import com.xc.framework.web.ServiceException;

@Service
public class OnlineUserService {

    public PageData<OnlineUser> page(OnlineUserQuery query) {
        if (query == null) {
            query = new OnlineUserQuery();
        }
        String keyword = query.getUserName() == null ? "" : query.getUserName().trim();
        String currentToken = StpUtil.getTokenValue();
        List<OnlineUser> all = new ArrayList<>();
        for (String tokenValue : tokenValues()) {
            OnlineUser row = toRow(tokenValue, currentToken);
            if (row == null) {
                continue;
            }
            if (StringUtils.hasText(keyword)
                    && (row.getUserName() == null || !row.getUserName().contains(keyword))) {
                continue;
            }
            all.add(row);
        }
        return slice(all, query);
    }

    public void forceLogout(String tokenId) {
        if (!StringUtils.hasText(tokenId)) {
            throw new ServiceException("请选择要强退的会话");
        }
        String tokenValue = tokenId.trim();
        if (tokenValue.equals(StpUtil.getTokenValue())) {
            throw new ServiceException("不能强退当前登录");
        }
        Object loginId = StpUtil.getLoginIdByToken(tokenValue);
        if (loginId == null || (!SecurityUtils.isCurrentAdmin() && SecurityUtils.isAdmin(parseUserId(loginId)))) {
            throw new ServiceException("该会话已不在线");
        }
        StpUtil.kickoutByTokenValue(tokenValue);
    }

    private List<String> tokenValues() {
        List<String> keys = StpUtil.searchTokenValue("", 0, -1, false);
        List<String> tokens = new ArrayList<>();
        if (keys == null) {
            return tokens;
        }
        String prefix = tokenKeyPrefix();
        for (Object key : keys) {
            if (key == null) {
                continue;
            }
            String raw = String.valueOf(key);
            if (StringUtils.hasText(prefix) && raw.startsWith(prefix)) {
                tokens.add(raw.substring(prefix.length()));
            } else if (raw.contains(":token:")) {
                tokens.add(raw.substring(raw.indexOf(":token:") + ":token:".length()));
            } else {
                tokens.add(raw);
            }
        }
        return tokens;
    }

    private String tokenKeyPrefix() {
        return StpUtil.getStpLogic().getConfigOrGlobal().getTokenName()
                + ":" + StpUtil.getLoginType() + ":token:";
    }

    private OnlineUser toRow(String tokenValue, String currentToken) {
        Object loginId = StpUtil.getLoginIdByToken(tokenValue);
        if (loginId == null) {
            return null;
        }
        Long userId = parseUserId(loginId);
        if (!SecurityUtils.isCurrentAdmin() && SecurityUtils.isAdmin(userId)) {
            return null;
        }
        SaSession session = StpUtil.getStpLogic().getTokenSessionByToken(tokenValue, false);
        LoginUser stored = null;
        if (session != null) {
            Object value = session.get(SecurityUtils.LOGIN_USER_KEY);
            if (value instanceof LoginUser) {
                stored = (LoginUser) value;
            }
        }
        OnlineUser row = new OnlineUser();
        row.setTokenId(tokenValue);
        row.setCurrent(tokenValue.equals(currentToken));
        row.setRemainingText(remainingText(StpUtil.getStpLogic().getTokenTimeout(tokenValue)));
        if (stored != null) {
            row.setUserName(stored.getUserName());
            row.setNickName(stored.getNickName());
            row.setLoginIp(blankToDash(stored.getLoginIp()));
            row.setClient(blankToDash(stored.getClient()));
            row.setLoginTime(stored.getLoginTime());
        } else {
            row.setUserName(String.valueOf(loginId));
            row.setNickName("—");
            row.setLoginIp("—");
            row.setClient("—");
        }
        return row;
    }

    private static Long parseUserId(Object loginId) {
        if (loginId == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(loginId));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String remainingText(long seconds) {
        if (seconds == -1) {
            return "长期";
        }
        if (seconds < 0) {
            return "—";
        }
        if (seconds < 60) {
            return seconds + "秒";
        }
        if (seconds < 3600) {
            return (seconds / 60) + "分钟";
        }
        if (seconds < 86400) {
            return (seconds / 3600) + "小时";
        }
        return (seconds / 86400) + "天";
    }

    private static String blankToDash(String value) {
        return StringUtils.hasText(value) ? value : "—";
    }

    private static PageData<OnlineUser> slice(List<OnlineUser> all, OnlineUserQuery query) {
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
}
