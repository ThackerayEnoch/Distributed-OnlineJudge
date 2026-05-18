package com.doj.service;

import jakarta.servlet.http.HttpServletRequest;

public interface LoginAttemptService {
    boolean isCaptchaRequired(String username);

    void increaseFailCount(String username);

    void clearFailCount(String username);

    boolean isIpBlockedFromLogin(String ip);
}
