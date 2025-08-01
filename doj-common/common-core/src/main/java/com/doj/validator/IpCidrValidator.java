package com.doj.validator;
import cn.hutool.core.net.NetUtil;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
/**
 * @author ThackerayEnoch
 * @since 2025/8/1 20:39
 */
public class IpCidrValidator {
   /**
     * 验证 IPv4 或 IPv6 CIDR 表示法是否合法
     * @param cidr CIDR 表示法，例如 "192.168.1.0/24" 或 "2001:db8::/32"
     * @return true 如果合法，false 如果不合法
     */
    public static boolean isValidCIDR(String cidr) {
        if (cidr == null || !cidr.contains("/")) {
            return false;
        }

        try {
            // 分割 IP 地址和前缀长度
            String[] parts = cidr.split("/", 2);
            if (parts.length != 2) {
                return false;
            }

            String ipAddress = parts[0];
            int prefixLength = Integer.parseInt(parts[1]);

            // 获取 IP 地址类型
            InetAddress inetAddress = InetAddress.getByName(ipAddress);

            if (inetAddress instanceof Inet4Address) {
                // IPv4 验证
                return validateIPv4CIDR(ipAddress, prefixLength);
            } else if (inetAddress instanceof Inet6Address) {
                // IPv6 验证
                return validateIPv6CIDR(ipAddress, prefixLength);
            } else {
                return false;
            }
        } catch (UnknownHostException | NumberFormatException e) {
            return false;
        }
    }

    private static boolean validateIPv4CIDR(String ipAddress, int prefixLength) {
        if (prefixLength < 0 || prefixLength > 32) {
            return false;
        }

        try {
            Inet4Address inetAddress = (Inet4Address) InetAddress.getByName(ipAddress);
            byte[] ipBytes = inetAddress.getAddress();

            if (prefixLength == 0) {
                return true;
            }

            int mask = 0xffffffff << (32 - prefixLength);
            for (int i = prefixLength; i < 32; i++) {
                int byteIndex = i / 8;
                int bitIndex = 7 - (i % 8);
                if ((ipBytes[byteIndex] & (1 << bitIndex)) != 0) {
                    return false;
                }
            }
            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }

    private static boolean validateIPv6CIDR(String ipAddress, int prefixLength) {
        // 验证前缀长度（0-128）
        if (prefixLength < 0 || prefixLength > 128) {
            return false;
        }

        try {
            Inet6Address inetAddress = (Inet6Address) InetAddress.getByName(ipAddress);
            byte[] ipBytes = inetAddress.getAddress();

            if (prefixLength == 0) {
                return true;
            }

            for (int i = prefixLength; i < 128; i++) {
                int byteIndex = i / 8;
                int bitIndex = 7 - (i % 8);
                if ((ipBytes[byteIndex] & (1 << bitIndex)) != 0) {
                    return false;
                }
            }
            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }
}
