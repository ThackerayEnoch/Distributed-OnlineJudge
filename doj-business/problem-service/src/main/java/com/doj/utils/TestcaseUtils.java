package com.doj.utils;

import cn.hutool.core.io.FileUtil;
import com.doj.constant.FileConstants;

import java.io.File;

/**
 * @author ThackerayEnoch
 * @since 2025/12/24 10:17
 */
public class TestcaseUtils {
    public static boolean deleteTestcaseInfoFile(Long problemId) {
        if (problemId == null || problemId <= 0) {
            return false;
        }
        // URL /home/ise/distributed-oj/judge/testcase/problem_xxxx
        String testcaseInfoFile = FileConstants.TESTCASE_FOLDER_PATH +
                FileConstants.PROBLEM_TESTCASE_FOLDER_PREFIX +
                problemId + File.separator + "info";
        try {
            if (FileUtil.exist(testcaseInfoFile)) {
                FileUtil.del(testcaseInfoFile);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
