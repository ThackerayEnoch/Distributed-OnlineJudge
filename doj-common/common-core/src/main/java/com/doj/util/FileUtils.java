package com.doj.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import com.doj.constant.FileConstants;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * 文件工具类
 *
 * @author ThackerayEnoch
 * @since 2025/2/12 15:33
 */
public class FileUtils {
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
}
