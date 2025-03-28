package com.doj.Service;

import com.doj.enums.impl.IssueStatusEnum;
import com.doj.exception.APIException;
import com.doj.model.ImageData;
import com.doj.util.FileUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/27 19:55
 */
@Service
public class FileServiceImpl  implements FileService{
    @Override
    @Cacheable(value = "image", key = "#fileName")
    public ImageData getCachedImageData(String parentPath, String fileName) {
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
    }
}
