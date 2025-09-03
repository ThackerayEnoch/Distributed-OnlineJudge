package com.doj.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.io.IoUtil;
import com.doj.constant.FileConstants;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.IssueStatusEnum;
import com.doj.exception.APIException;
import com.doj.model.ImageData;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

/**
 * 文件工具类
 *
 * @author ThackerayEnoch
 * @since 2025/2/12 15:33
 */
public class FileUtils {
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    /**
     * 检查目录下是否存在子文件夹
     */
    public static boolean containsSubdirectory(File dir) {
        File[] files = dir.listFiles();
        if (files == null) {
            return false;
        }
        for (File file : files) {
            if (file.isDirectory()) {
                // 发现子文件夹，返回 true
                return true;
            }
        }
        return false;
    }

    /**
     * 使用Hutool进行文件回滚操作(删除)
     *
     * @param files 文件绝对路径
     * @throws IORuntimeException 文件操作异常
     * @author ThackerayEnoch
     * @since 2025/2/12 15:48
     **/
    public static void rollbackFiles(List<String> files) throws IORuntimeException {
        for (String file : files) {
            FileUtil.del(file);
        }
    }

    /**
     * 添加图片文件到指定目录
     *
     * @param parentPath 在OJ目录下的位置, 不是从/开始,开头结尾无/
     * @param files      文件, 支持jpg jpeg png gif
     * @return URLS 输入path+图片名.后缀, 如/file/capoo.png
     * @author ThackerayEnoch
     * @since 2025/3/27 16:38
     **/
    public static List<String> uploadFiles(String parentPath, MultipartFile[] files) {
        // Initialize collections
        List<String> fileUrls = new ArrayList<>();
        // Validate file array
        if (files == null || files.length == 0) {
            throw new APIException(CommonStatusEnum.FILE_NOT_EMPTY);
        }
        // Prepare upload directory
        String uploadDir = buildUploadDir(parentPath);
        FileUtil.mkdir(uploadDir);
        // Process each file
        for (MultipartFile file : files) {
            try {
                validateFile(file);
                // Generate unique filename and destination
                String originalFilename = file.getOriginalFilename();
                String uniqueFileName = generateUniqueFileName(originalFilename);
                File destination = new File(uploadDir, uniqueFileName);
                // Save file and add URL
                saveFile(file, destination);
                fileUrls.add(uniqueFileName);
            } catch (Exception e) {
                throw new APIException(CommonStatusEnum.FILE_SAVE_ERROR, e.getMessage());
            }
        }
        return fileUrls;
    }

    /**
     * 获取图片
     *
     * @param parentPath 在OJ路径下的文件夹路径，前后无/
     * @return Resource 图片资源
     * @author ThackerayEnoch
     * @since 2025/3/27 17:59
     **/
    public static Resource loadImage(String parentPath, String filename) {
        // 校验文件名，只允许合法字符
        if (!filename.matches("^[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_]+)?$")) {
            throw new APIException(IssueStatusEnum.FILE_FORMAT_ERROR, "文件名非法");
        }
        try {
            String basePath = FileConstants.BASE_FOLDER_PATH + parentPath + File.separator;
            File file = new File(basePath, filename);
            String canonicalPath = file.getCanonicalPath();
            if (!canonicalPath.startsWith(new File(basePath).getCanonicalPath())) {
                throw new APIException(IssueStatusEnum.FILE_NOT_FOUND, "非法文件路径");
            }
            if (!file.exists() || !file.isFile() || !file.canRead() || Files.isSymbolicLink(file.toPath())) {
                throw new APIException(IssueStatusEnum.FILE_NOT_FOUND, "文件不存在或非法访问");
            }
            return new FileSystemResource(file);
        } catch (IOException e) {
            throw new APIException(IssueStatusEnum.FILE_NOT_FOUND, "文件读取失败");
        }
    }

    /**
     * 获取图片ContentType
     *
     * @param filename 文件名
     * @return ContentType字符串
     * @author ThackerayEnoch
     * @since 2025/3/27 18:00
     **/
    public static String getImageContentType(String filename) {
        if (!filename.contains(".")) {
            throw new APIException(CommonStatusEnum.FILE_FORMAT_ERROR, "文件名无扩展名");
        }
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        return switch (extension) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            default -> throw new APIException(CommonStatusEnum.FILE_FORMAT_ERROR, "不支持的文件类型");
        };
    }

    // Helper methods
    private static String buildUploadDir(String path) {
        return FileConstants.BASE_FOLDER_PATH + File.separator + path + File.separator;
    }

    private static void validateFile(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new APIException(CommonStatusEnum.FILE_FORMAT_ERROR, "文件名为空");
        }
        // 检查文件是否为空
        if (file.isEmpty()) {
            throw new APIException(CommonStatusEnum.FILE_NOT_EMPTY);
        }
        // 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new APIException(CommonStatusEnum.FILE_FORMAT_ERROR, "文件大小超过限制");
        }
        // 校验文件名，只允许合法字符
        if (!filename.matches("^[a-zA-Z0-9_][a-zA-Z0-9_-]*\\.[a-zA-Z0-9]+$")) {
            throw new APIException(CommonStatusEnum.INVALID_FILE_NAME, "文件名非法");
        }

        // 检查 MIME 类型
        String contentType = file.getContentType();
        Set<String> allowedTypes = Set.of("image/jpeg", "image/png", "image/gif");
        if (contentType == null || !allowedTypes.contains(contentType.toLowerCase())) {
            throw new APIException(CommonStatusEnum.FILE_FORMAT_ERROR, "文件类型错误");
        }
        // Implement file format validation logic
        String[] allowedExtensions = {".jpg", ".png", ".gif", ".jpeg", ".webp"};
        if (Arrays.stream(allowedExtensions).noneMatch(filename.toLowerCase()::endsWith)) {
            throw new APIException(CommonStatusEnum.FILE_FORMAT_ERROR, "文件后缀格式错误");
        }
    }

    private static String generateUniqueFileName(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new APIException(CommonStatusEnum.INVALID_FILE_NAME, "文件名缺少扩展名");
        }
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        String[] allowedExtensions = {".jpg", ".png", ".gif", ".jpeg", ".webp"};
        if (!Arrays.asList(allowedExtensions).contains(extension)) {
            throw new APIException(CommonStatusEnum.INVALID_FILE_NAME, "文件扩展名不支持");
        }
        // 使用 UUID 作为主文件名，避免用户控制文件名
        return UUID.randomUUID() + extension;
    }

    private static void saveFile(MultipartFile file, File destination) throws IOException {
        try (FileOutputStream out = new FileOutputStream(destination)) {
            IoUtil.copy(file.getInputStream(), out);
        }
    }
}
