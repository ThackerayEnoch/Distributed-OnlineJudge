package com.doj.utils;

import com.doj.util.NetworkUtil;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.lionsoul.ip2region.xdb.Searcher;
import org.lionsoul.ip2region.xdb.Version;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * @author ThackerayEnoch
 * @since 2026/5/26 12:35
 */
@Service
public class Ip2RegionService {
    // 服务启动时初始化 Searcher
    private Searcher ipV4Searcher;
    private Searcher ipV6Searcher;

    @PostConstruct
    public void init() throws IOException {
        initV4Searcher();
        initV6Searcher();
    }

    private void initV4Searcher() throws IOException {
        try {
            // 使用 ClassPathResource 加载类路径中的数据库文件
            Resource resource = new ClassPathResource("ip2region_v4.xdb");
            if (!resource.exists()) {
                throw new IOException("Unable to find " + "ip2region_v4.xdb" + " in classpath");
            }

            // 获取文件的输入流
            InputStream inputStream = resource.getInputStream();

            // 将 InputStream 保存到临时文件
            Path tempFile = Files.createTempFile("ip2regionv4", ".xdb");
            try (OutputStream out = new FileOutputStream(tempFile.toFile())) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }

            // 使用临时文件创建 Searcher 对象
            ipV4Searcher = Searcher.newWithFileOnly(Version.IPv4, tempFile.toString());

        } catch (IOException e) {
            System.out.printf("failed to create ipv4 searcher with `%s`: %s\n", "ip2region_v4.xdb", e);
            throw new IOException("Failed to initialize IP2Region searcher", e);
        }
    }

    private void initV6Searcher() throws IOException {
        try {
            // 使用 ClassPathResource 加载类路径中的数据库文件
            Resource resource = new ClassPathResource("ip2region_v6.xdb");
            if (!resource.exists()) {
                throw new IOException("Unable to find " + "ip2region_v6.xdb" + " in classpath");
            }

            // 获取文件的输入流
            InputStream inputStream = resource.getInputStream();

            // 将 InputStream 保存到临时文件
            Path tempFile = Files.createTempFile("ip2regionv6", ".xdb");
            try (OutputStream out = new FileOutputStream(tempFile.toFile())) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }

            // 使用临时文件创建 Searcher 对象
            ipV6Searcher = Searcher.newWithFileOnly(Version.IPv6, tempFile.toString());

        } catch (IOException e) {
            System.out.printf("failed to create ipv6 searcher with `%s`: %s\n", "ip2region_v6.xdb", e);
            throw new IOException("Failed to initialize IP2Region searcher", e);
        }
    }

    public String getRegion(String ip) {
        if (NetworkUtil.isPrivateAddress(ip)) {
            return "内网IP";
        } else if (NetworkUtil.isIPv4(ip)) {
            return getIpV4CityInfo(ip);
        } else if (NetworkUtil.isIPv6(ip)) {
            return getIpV6CityInfo(ip);
        } else {
            System.out.printf("invalid IP address: %s\n", ip);
            return null;
        }
    }

    // 查询 IP 地理位置
    public String getIpV4CityInfo(String ip) {
        try {
            // 查询 IP 地址
            return ipV4Searcher.search(ip);
        } catch (Exception e) {
            System.out.printf("failed to search(%s): %s\n", ip, e);
            return null;
        }
    }

    public String getIpV6CityInfo(String ip) {
        try {
            // 查询 IP 地址
            return ipV6Searcher.search(ip);
        } catch (Exception e) {
            System.out.printf("failed to search(%s): %s\n", ip, e);
            return null;
        }
    }

    @PreDestroy
    public void close() throws IOException {
        if (ipV4Searcher != null) {
            ipV4Searcher.close();
        }
        if (ipV6Searcher != null) {
            ipV6Searcher.close();
        }
    }
}
