package com.doj.constant;

import java.io.File;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/11 13:45
 */
public interface FileConstants {
    String BASE_FOLDER_PATH = "C:\\Users\\ThackerayEnoch\\Desktop\\images\\";

    String TESTCASE_FOLDER_PATH = BASE_FOLDER_PATH + "judge" + File.separator + "testcase" + File.separator;

    String PROBLEM_TESTCASE_FOLDER_PREFIX = "problem_";

    String ISSUE_FILE_BASE_PATH = BASE_FOLDER_PATH + "issue" + File.separator + "file" + File.separator;
}
