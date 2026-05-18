package com.doj.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;

public interface LoginIpService {
    boolean checkClientIp(HttpServletRequest request, HttpServletResponse response,
                                 Authentication authentication);
    String buildUserAgentWithIp(HttpServletRequest request);
}
