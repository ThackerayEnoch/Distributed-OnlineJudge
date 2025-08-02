package com.doj.validator;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * IP CIDR 验证器
 * @author ThackerayEnoch
 * @since 2025/8/1 20:39
 */
public class IpCidrValidator {

    /**
     * 验证 IPv4 CIDR 表示法是否合法
     * @param ipv4Cidr IPv4 CIDR 表示法，例如 "192.168.1.0/24"
     * @return true 如果合法，false 如果不合法
     */
    public static boolean isValidIPv4CIDR(String ipv4Cidr) {
        if (ipv4Cidr == null || ipv4Cidr.trim().isEmpty() || !ipv4Cidr.contains("/")) {
            return false;
        }

        try {
            String[] parts = ipv4Cidr.trim().split("/", 2);
            if (parts.length != 2) {
                return false;
            }

            String ipAddress = parts[0].trim();
            int prefixLength = Integer.parseInt(parts[1].trim());

            return isValidIPv4CIDR(ipAddress, prefixLength);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 验证 IPv6 CIDR 表示法是否合法
     * @param ipv6Cidr IPv6 CIDR 表示法，例如 "2001:db8::/32"
     * @return true 如果合法，false 如果不合法
     */
    public static boolean isValidIPv6CIDR(String ipv6Cidr) {
        if (ipv6Cidr == null || ipv6Cidr.trim().isEmpty() || !ipv6Cidr.contains("/")) {
            return false;
        }

        try {
            String[] parts = ipv6Cidr.trim().split("/", 2);
            if (parts.length != 2) {
                return false;
            }

            String ipAddress = parts[0].trim();
            int prefixLength = Integer.parseInt(parts[1].trim());

            return isValidIPv6CIDR(ipAddress, prefixLength);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 验证 IPv4 地址和前缀长度的 CIDR 格式
     */
    private static boolean isValidIPv4CIDR(String ipAddress, int prefixLength) {
        // 验证前缀长度（0-32）
        if (prefixLength < 0 || prefixLength > 32) {
            return false;
        }

        try {
            // 验证IP地址格式
            Inet4Address inetAddress = (Inet4Address) InetAddress.getByName(ipAddress);
            byte[] ipBytes = inetAddress.getAddress();

            // 如果前缀长度是0或32，直接返回true（表示所有网络或主机地址）
            if (prefixLength == 0 || prefixLength == 32) {
                return true;
            }

            // 验证网络地址：主机位必须为0
            // 计算应该为0的位数
            int hostBits = 32 - prefixLength;

            // 从右往左检查主机位是否为0
            long ipValue = 0;
            for (int i = 0; i < 4; i++) {
                ipValue = (ipValue << 8) | (ipBytes[i] & 0xFF);
            }

            // 创建主机位掩码
            long hostMask = (1L << hostBits) - 1;

            // 检查主机位是否为0
            return (ipValue & hostMask) == 0;

        } catch (UnknownHostException | ClassCastException e) {
            return false;
        }
    }

    /**
     * 验证 IPv6 地址和前缀长度的 CIDR 格式
     */
    private static boolean isValidIPv6CIDR(String ipAddress, int prefixLength) {
        // 验证前缀长度（0-128）
        if (prefixLength < 0 || prefixLength > 128) {
            return false;
        }

        try {
            // 验证IP地址格式
            Inet6Address inetAddress = (Inet6Address) InetAddress.getByName(ipAddress);
            byte[] ipBytes = inetAddress.getAddress();

            // 如果前缀长度是0或128，直接返回true
            if (prefixLength == 0 || prefixLength == 128) {
                return true;
            }

            // 验证网络地址：主机位必须为0
            int hostBits = 128 - prefixLength;

            // 从右往左检查主机位
            for (int i = 0; i < hostBits; i++) {
                int byteIndex = 15 - (i / 8);  // 从最后一个字节开始
                int bitIndex = i % 8;

                if ((ipBytes[byteIndex] & (1 << bitIndex)) != 0) {
                    return false;
                }
            }

            return true;

        } catch (UnknownHostException | ClassCastException e) {
            return false;
        }
    }
}
