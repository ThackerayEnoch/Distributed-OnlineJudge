package com.doj.util;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.net.util.SubnetUtils;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.regex.Pattern;

/**
 * @author ThackerayEnoch
 * @since 2025/2/23 22:35
 */
public class NetworkUtil {

    // IPv4 私有地址范围
    private static final String[] IPV4_PRIVATE_RANGES = {
            "10.0.0.0/8",
            "172.16.0.0/12",
            "192.168.0.0/16",
            "127.0.0.0/8"  // 回环地址
    };

    // IPv6 私有地址范围
    private static final String[] IPV6_PRIVATE_RANGES = {
            "fc00::/7",  // 唯一本地地址
            "fe80::/10", // 链路本地地址
            "::1/128"    // 回环地址
    };

    // IPv4 正则表达式
    private static final Pattern IPV4_PATTERN = Pattern.compile(
            "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    );

    // IPv6 正则表达式
    private static final Pattern IPV6_PATTERN = Pattern.compile(
            "^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$|" +
            "^::([0-9a-fA-F]{1,4}:){0,6}[0-9a-fA-F]{1,4}$|" +
            "^([0-9a-fA-F]{1,4}:){1,7}:$|" +
            "^([0-9a-fA-F]{1,4}:){1,6}:[0-9a-fA-F]{1,4}$|" +
            "^([0-9a-fA-F]{1,4}:){1,5}(:[0-9a-fA-F]{1,4}){1,2}$|" +
            "^([0-9a-fA-F]{1,4}:){1,4}(:[0-9a-fA-F]{1,4}){1,3}$|" +
            "^([0-9a-fA-F]{1,4}:){1,3}(:[0-9a-fA-F]{1,4}){1,4}$|" +
            "^([0-9a-fA-F]{1,4}:){1,2}(:[0-9a-fA-F]{1,4}){1,5}$|" +
            "^[0-9a-fA-F]{1,4}:((:[0-9a-fA-F]{1,4}){1,6})$|" +
            "^:((:[0-9a-fA-F]{1,4}){1,7}|:)$"
    );

    public static String getClientIp(HttpServletRequest request) {
        // 优先检查 X-Real-IP，因为 NGINX 明确设置了此头部
        String ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            // 处理多级代理的情况，X-Forwarded-For 可能会返回多个 IP
            return ip.split(",")[0].trim();
        }
        ip = request.getHeader("Proxy-Client-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        ip = request.getHeader("WL-Proxy-Client-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        ip = request.getHeader("HTTP_CLIENT_IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        return request.getRemoteAddr();
    }

    /**
     * 判断IP地址是IPv4还是IPv6
     *
     * @param ip IP地址字符串
     * @return "IPv4", "IPv6", 或 "INVALID"
     */
    public static String getIpVersion(String ip) {
        if (ip == null || ip.trim().isEmpty()) {
            return "INVALID";
        }

        try {
            InetAddress addr = InetAddress.getByName(ip.trim());
            if (addr instanceof Inet4Address) {
                return "IPv4";
            } else if (addr instanceof Inet6Address) {
                return "IPv6";
            }
        } catch (UnknownHostException e) {
            // 使用正则表达式作为备用方案
            if (IPV4_PATTERN.matcher(ip.trim()).matches()) {
                return "IPv4";
            } else if (IPV6_PATTERN.matcher(ip.trim()).matches()) {
                return "IPv6";
            }
        }

        return "INVALID";
    }

    /**
     * 判断IP地址是否为IPv4
     *
     * @param ip IP地址字符串
     * @return true如果是IPv4
     */
    public static boolean isIPv4(String ip) {
        return "IPv4".equals(getIpVersion(ip));
    }

    /**
     * 判断IP地址是否为IPv6
     *
     * @param ip IP地址字符串
     * @return true如果是IPv6
     */
    public static boolean isIPv6(String ip) {
        return "IPv6".equals(getIpVersion(ip));
    }

    /**
     * 判断IPv4地址是否为私有地址
     *
     * @param ip IPv4地址字符串
     * @return true如果是私有地址
     */
    public static boolean isIPv4Private(String ip) {
        if (!isIPv4(ip)) {
            return false;
        }

        try {
            for (String range : IPV4_PRIVATE_RANGES) {
                SubnetUtils subnet = new SubnetUtils(range);
                if (subnet.getInfo().isInRange(ip)) {
                    return true;
                }
            }
        } catch (Exception e) {
            return false;
        }

        return false;
    }

    /**
     * 判断IPv6地址是否为私有地址
     *
     * @param ip IPv6地址字符串
     * @return true如果是私有地址
     */
    public static boolean isIPv6Private(String ip) {
        if (!isIPv6(ip)) {
            return false;
        }

        try {
            InetAddress addr = InetAddress.getByName(ip);
            if (addr instanceof Inet6Address) {
                Inet6Address ipv6Addr = (Inet6Address) addr;

                // 检查回环地址
                if (ipv6Addr.isLoopbackAddress()) {
                    return true;
                }

                // 检查链路本地地址
                if (ipv6Addr.isLinkLocalAddress()) {
                    return true;
                }

                // 检查站点本地地址
                if (ipv6Addr.isSiteLocalAddress()) {
                    return true;
                }

                // 检查唯一本地地址 (fc00::/7)
                byte[] bytes = ipv6Addr.getAddress();
                if ((bytes[0] & 0xfe) == 0xfc) {
                    return true;
                }
            }
        } catch (UnknownHostException e) {
            return false;
        }

        return false;
    }

    /**
     * 判断IP地址是否为私有地址（支持IPv4和IPv6）
     *
     * @param ip IP地址字符串
     * @return true如果是私有地址
     */
    public static boolean isPrivateAddress(String ip) {
        if (isIPv4(ip)) {
            return isIPv4Private(ip);
        } else if (isIPv6(ip)) {
            return isIPv6Private(ip);
        }
        return false;
    }

    /**
     * 判断IPv4地址是否在指定的CIDR范围内
     *
     * @param ip   IPv4地址
     * @param cidr CIDR表示法的网络范围，如 "192.168.1.0/24"
     * @return true如果在范围内
     */
    public static boolean isIPv4InCIDR(String ip, String cidr) {
        try {
            SubnetUtils subnet = new SubnetUtils(cidr);
            subnet.setInclusiveHostCount(true);
            return subnet.getInfo().isInRange(ip);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 判断IPv6地址是否在指定的CIDR范围内
     *
     * @param ip   IPv6地址
     * @param cidr CIDR表示法的网络范围，如 "2001:db8::/32"
     * @return true如果在范围内
     */
    public static boolean isIPv6InCIDR(String ip, String cidr) {
        try {
            String[] parts = cidr.split("/");
            if (parts.length != 2) {
                return false;
            }

            InetAddress targetAddr = InetAddress.getByName(ip);
            InetAddress networkAddr = InetAddress.getByName(parts[0]);
            int prefixLength = Integer.parseInt(parts[1]);

            if (!(targetAddr instanceof Inet6Address) || !(networkAddr instanceof Inet6Address)) {
                return false;
            }

            byte[] targetBytes = targetAddr.getAddress();
            byte[] networkBytes = networkAddr.getAddress();

            // 计算需要比较的字节数和位数
            int bytesToCompare = prefixLength / 8;
            int bitsToCompare = prefixLength % 8;

            // 比较完整字节
            for (int i = 0; i < bytesToCompare; i++) {
                if (targetBytes[i] != networkBytes[i]) {
                    return false;
                }
            }

            // 比较剩余位
            if (bitsToCompare > 0 && bytesToCompare < 16) {
                int mask = 0xFF << (8 - bitsToCompare);
                return (targetBytes[bytesToCompare] & mask) == (networkBytes[bytesToCompare] & mask);
            }

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 判断IP地址是否在指定的CIDR范围内（自动判断IPv4或IPv6）
     *
     * @param ip   IP地址
     * @param cidr CIDR表示法的网络范围
     * @return true如果在范围内
     */
    public static boolean isIPInCIDR(String ip, String cidr) {
        if (isIPv4(ip)) {
            return isIPv4InCIDR(ip, cidr);
        } else if (isIPv6(ip)) {
            return isIPv6InCIDR(ip, cidr);
        }
        return false;
    }
}
