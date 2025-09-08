package com.doj.constant;

import java.io.File;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/11 13:45
 */
public interface FileConstants {
    String HUSTOJ_SESSION_PATH = "/var/lib/php/sessions";
    String HUSTOJ_SESSION_PREFIX = "sess_";
    String BASE_FOLDER_PATH = "/home/ise/distributed-oj/";

    String TESTCASE_FOLDER_PATH = BASE_FOLDER_PATH + "judge" + File.separator + "testcase" + File.separator;

    String PROBLEM_TESTCASE_FOLDER_PREFIX = "problem_";

    String PROBLEM_IMAGE_PREFIX_URL = "/api/p/problem/upload";
    String TMP_FILE_BASE_PATH = BASE_FOLDER_PATH + "file" + File.separator + "tmp";

    String ISSUE_FILE_BASE_PATH = "issue" + File.separator + "file";
    String PROBLEM_FILE_BASE_PATH = "upload" + File.separator + "problem";
    String CONTEST_FILE_BASE_PATH = "upload" + File.separator + "contest";
}
