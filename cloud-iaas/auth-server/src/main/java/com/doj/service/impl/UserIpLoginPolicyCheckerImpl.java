package com.doj.service.impl;

import cn.hutool.core.net.NetUtil;
import com.alibaba.cloud.nacos.util.InetIPv6Utils;
import com.doj.domain.UserIpWhitelist;
import com.doj.enums.IpMode;
import com.doj.enums.IpScope;
import com.doj.mapper.UserIpStrategyMapper;
import com.doj.model.IpWhitelistEntry;
import com.doj.model.UserIpStrategy;
import com.doj.service.UserIpLoginPolicyChecker;
import com.doj.util.NetworkUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/8/2 20:10
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserIpLoginPolicyCheckerImpl implements UserIpLoginPolicyChecker {

    private final UserIpStrategyMapper userIpStrategyMapper;

    @Override
    public boolean checkLoginPolicyByUsername(String username, String ipAddress) {
        if (ObjectUtils.isEmpty(username) || ObjectUtils.isEmpty(ipAddress)) {
            throw new IllegalArgumentException("用户名或IP地址不能为空");
        }

        UserIpStrategy strategy = userIpStrategyMapper.getUserIpStrategyByUsername(username);
        if (strategy == null || !strategy.getIsEnabled()) {
            return true;
        }

        // 验证IP地址格式并获取版本信息
        String ipVersion = NetworkUtil.getIpVersion(ipAddress);
        if ("INVALID".equals(ipVersion)) {
            throw new IllegalArgumentException("IP地址格式异常: " + ipAddress);
        }

        // 检查内外网访问策略
        checkIpScopePolicy(strategy, ipAddress, username);

        // 根据IP版本检查访问策略
        IpMode ipMode = "IPv4".equals(ipVersion) ? strategy.getIpv4Mode() : strategy.getIpv6Mode();
        String ipTypeDesc = "IPv4".equals(ipVersion) ? "IPv4" : "IPv6";

        return checkIpModePolicy(ipMode, ipAddress, strategy.getWhitelist(), ipTypeDesc);
    }

    @Override
    public boolean checkLoginPolicyByUserId(Long userId, String ipAddress) {
        if (ObjectUtils.isEmpty(userId) || ObjectUtils.isEmpty(ipAddress)) {
            throw new IllegalArgumentException("用户ID或IP地址不能为空");
        }

        UserIpStrategy strategy = userIpStrategyMapper.getUserIpStrategyById(userId);
        if (strategy == null || !strategy.getIsEnabled()) {
            return true;
        }

        // 验证IP地址格式并获取版本信息
        String ipVersion = NetworkUtil.getIpVersion(ipAddress);
        if ("INVALID".equals(ipVersion)) {
            throw new IllegalArgumentException("IP地址格式异常: " + ipAddress);
        }

        // 检查内外网访问策略
        checkIpScopePolicy(strategy, ipAddress, String.valueOf(userId));

        // 根据IP版本检查访问策略
        IpMode ipMode = "IPv4".equals(ipVersion) ? strategy.getIpv4Mode() : strategy.getIpv6Mode();
        String ipTypeDesc = "IPv4".equals(ipVersion) ? "IPv4" : "IPv6";

        return checkIpModePolicy(ipMode, ipAddress, strategy.getWhitelist(), ipTypeDesc);
    }

    /**
     * 检查内外网访问策略
     */
    private void checkIpScopePolicy(UserIpStrategy strategy, String ipAddress, String username) {
        if (strategy.getIpScope() == null || strategy.getIpScope() == IpScope.ALL) {
            return;
        }

        boolean isPrivateAddress = NetworkUtil.isPrivateAddress(ipAddress);
        String addressType = isPrivateAddress ? "内网" : "公网";

        if (strategy.getIpScope() == IpScope.PRIVATE_ONLY && !isPrivateAddress) {
            log.warn("用户 {} 尝试从{}IP {} 登录，但策略仅允许内网访问", username, addressType, ipAddress);
            throw new DisabledException("用户尝试从公网IP登录，但策略仅允许内网访问");
        }

        if (strategy.getIpScope() == IpScope.PUBLIC_ONLY && isPrivateAddress) {
            log.warn("用户 {} 尝试从{}IP {} 登录，但策略仅允许公网访问", username, addressType, ipAddress);
            throw new DisabledException("用户尝试从内网IP登录，但策略仅允许公网访问");
        }
    }

    /**
     * 检查IP模式策略
     */
    private boolean checkIpModePolicy(IpMode ipMode, String ipAddress, List<IpWhitelistEntry> whitelist, String ipTypeDesc) {
        return switch (ipMode) {
            case ALLOW_ALL -> true;
            case DENY_ALL -> throw new DisabledException("策略禁止所有" + ipTypeDesc + "地址登录");
            case WHITELIST -> {
                boolean passed = whitelist.stream()
                        .anyMatch(entry -> NetworkUtil.isIPInCIDR(ipAddress, entry.getIpCidr()));

                if (!passed) {
                    throw new DisabledException("策略禁止" + ipTypeDesc + "地址 " + ipAddress + " 登录");
                }
                yield true;
            }
        };
    }
}
