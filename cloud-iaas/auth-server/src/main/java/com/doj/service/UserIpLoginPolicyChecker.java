package com.doj.service;

/**
 * 用户IP登录策略检查器接口
 * @author ThackerayEnoch
 * @since 2025/8/2 20:05
 */
public interface UserIpLoginPolicyChecker {
    /**
     * 检查用户IP登录策略
     * @param username 用户名
     * @param ipAddress 登录IP地址
     * @return 是否允许登录
     */
    boolean checkLoginPolicyByUsername(String username, String ipAddress);
    /**
     * 检查用户ID的IP登录策略
     * @param userId 用户ID
     * @param ipAddress 登录IP地址
     * @return 是否允许登录
     */
    boolean checkLoginPolicyByUserId(Long userId,String ipAddress);
}
