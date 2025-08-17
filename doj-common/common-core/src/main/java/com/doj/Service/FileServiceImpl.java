package com.doj.Service;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.IssueStatusEnum;
import com.doj.exception.APIException;
import com.doj.model.ImageData;
import com.doj.util.FileUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/27 19:55
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final RedissonClient redissonClient;

    @Override
    @Cacheable(value = "imageCache", key = "#fileName")
    public ImageData getCachedImageData(String parentPath, String fileName) {
        String lockKey = "lock:imageCache:" + parentPath + '/' + fileName;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    // 直接依赖 @Cacheable，Spring Cache 会先检查缓存
                    // 如果缓存未命中，执行数据库查询
                    Resource resource = FileUtils.loadImage(parentPath, fileName);
                    String contentType = FileUtils.getImageContentType(fileName);
                    // 读取图片内容为字节数组
                    byte[] content;
                    try {
                        content = Files.readAllBytes(resource.getFile().toPath());
                    } catch (IOException e) {
                        throw new APIException(IssueStatusEnum.FILE_NOT_FOUND, "文件读取失败");
                    }
                    return new ImageData(content, contentType);
                } finally {
                    lock.unlock();
                }
            } else {
                throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "获取imageCache锁失败: " + parentPath + '/' + fileName);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("imageCache线程被异常中断: {}", parentPath + '/' + fileName, e);
            throw new APIException(CommonStatusEnum.INTERNAL_SERVER_ERROR, "imageCache线程被异常中断: " + parentPath + '/' + fileName);
        }

    }
}
