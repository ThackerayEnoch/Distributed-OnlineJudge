package com.doj.service;

public interface TokenService {
    void addTokenForSingleLogin(Long uid, String token, String userJsonStr);
    void deleteToken(String token);
}
