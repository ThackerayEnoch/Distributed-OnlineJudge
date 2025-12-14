package com.doj.util;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.web.util.matcher.IpAddressMatcher;
import org.springframework.util.StringUtils;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * 网络工具类 (基于 Spring Security 和 JDK 原生网络库重构)
 *
 * @author ThackerayEnoch
 * @since 2025/2/23 22:35
 */
@Slf4j
public class NetworkUtil {

    private static final String UNKNOWN = "unknown";

    // 常见的代理头
    private static final String[] IP_HEADERS = {
            "X-Real-IP",
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_CLIENT_IP",
            "HTTP_X_FORWARDED_FOR"
    };

    /**
     * 获取客户端真实IP
     * 优化了头部遍历逻辑
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip;
        for (String header : IP_HEADERS) {
            ip = request.getHeader(header);
            if (isValidIp(ip)) {
                // X-Forwarded-For 可能包含多个IP，第一个为真实IP
                if ("X-Forwarded-For".equalsIgnoreCase(header) && ip.contains(",")) {
                    return ip.split(",")[0].trim();
                }
                return ip;
            }
        }
        return request.getRemoteAddr();
    }

    /**
     * 判断IP地址是 IPv4 还是 IPv6
     * 使用 JDK 原生解析，比正则更准确
     *
     * @param ip IP地址字符串
     * @return "IPv4", "IPv6", 或 "INVALID"
     */
    public static String getIpVersion(String ip) {
        try {
            InetAddress addr = InetAddress.getByName(ip);
            if (addr instanceof Inet4Address) {
                return "IPv4";
            } else if (addr instanceof Inet6Address) {
                return "IPv6";
            }
        } catch (UnknownHostException e) {
            // 忽略异常，视为无效IP
        }
        return "INVALID";
    }

    public static boolean isIPv4(String ip) {
        return "IPv4".equals(getIpVersion(ip));
    }

    public static boolean isIPv6(String ip) {
        return "IPv6".equals(getIpVersion(ip));
    }

    /**
     * 判断IP地址是否为私有地址（支持 IPv4 和 IPv6）
     * 利用 JDK InetAddress 原生方法替代手动维护的 IP 范围数组
     */
    public static boolean isPrivateAddress(String ip) {
        try {
            InetAddress addr = InetAddress.getByName(ip);
            // isSiteLocalAddress: 10.0.0.0/8, 172.16.0.0/12, 192.168.0.0/16, IPv6 fc00::/7
            // isLoopbackAddress: 127.0.0.0/8, ::1
            // isLinkLocalAddress: 169.254.0.0/16, IPv6 fe80::/10
            return addr.isSiteLocalAddress() ||
                    addr.isLoopbackAddress() ||
                    addr.isLinkLocalAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }

    /**
     * 判断 IPv4 是否为私有地址
     */
    public static boolean isIPv4Private(String ip) {
        return isIPv4(ip) && isPrivateAddress(ip);
    }

    /**
     * 判断 IPv6 是否为私有地址
     */
    public static boolean isIPv6Private(String ip) {
        return isIPv6(ip) && isPrivateAddress(ip);
    }

    /**
     * 判断IP地址是否在指定的 CIDR 范围内 (支持 IPv4 和 IPv6)
     * 使用 Spring Security 的 IpAddressMatcher 替代复杂的位运算
     *
     * @param ip   IP地址
     * @param cidr CIDR表示法的网络范围 (e.g. "192.168.1.0/24" or "2001:db8::/32")
     * @return true 如果在范围内
     */
    public static boolean isIPInCIDR(String ip, String cidr) {
        if (!StringUtils.hasText(ip) || !StringUtils.hasText(cidr)) {
            return false;
        }
        try {
            // IpAddressMatcher 是 Spring Security 提供的强大工具
            return new IpAddressMatcher(cidr).matches(ip);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid CIDR or IP format: ip={}, cidr={}", ip, cidr);
            return false;
        }
    }

    // 兼容旧方法的别名，如需区分 v4/v6 可直接调用 isIPInCIDR，因为 matcher 自动处理
    public static boolean isIPv4InCIDR(String ip, String cidr) {
        return isIPv4(ip) && isIPInCIDR(ip, cidr);
    }

    public static boolean isIPv6InCIDR(String ip, String cidr) {
        return isIPv6(ip) && isIPInCIDR(ip, cidr);
    }

    /**
     * 内部辅助方法：检查提取的 Header IP 是否有效
     */
    private static boolean isValidIp(String ip) {
        return StringUtils.hasText(ip) && !UNKNOWN.equalsIgnoreCase(ip);
    }
}