package com.doj.entity;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since  2026/5/18 12:38
 */
@Data
@Builder
@RequiredArgsConstructor
@AllArgsConstructor
public class CaptchaParam {
    private HttpServletRequest request;
    private String captchaToken;
    private String username;
    private String sessionId;
}
