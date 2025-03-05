package com.doj.common;

/**
 * @author ThackerayEnoch
 */
public interface JudgeStatusConstants {
    int STATUS_NOT_SUBMITTED = -10;
    int STATUS_CANCELLED = -4;
    int STATUS_PRESENTATION_ERROR = -3;
    int STATUS_COMPILE_ERROR = -2;
    int STATUS_WRONG_ANSWER = -1;
    int STATUS_ACCEPTED = 0;
    int STATUS_TIME_LIMIT_EXCEEDED = 1;
    int STATUS_MEMORY_LIMIT_EXCEEDED = 2;
    int STATUS_RUNTIME_ERROR = 3;
    int STATUS_SYSTEM_ERROR = 4;
    int STATUS_PENDING = 5;
    int STATUS_COMPILING = 6;
    // 正在等待结果
    int STATUS_JUDGING = 7;
    int STATUS_PARTIAL_ACCEPTED = 8;
    int STATUS_SUBMITTING = 9;
    int STATUS_SUBMITTED_FAILED = 10;
    int STATUS_NULL = 15;
}
