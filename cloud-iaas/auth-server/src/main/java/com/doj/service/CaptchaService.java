package com.doj.service;

/**
 * @author ThackerayEnoch
 * @since  2026/5/17 23:29
 */
public interface CaptchaService{
        String generateCaptchaKey();
        String getCaptchaKey(String username);
        void removeCaptchaKey(String username);
}
