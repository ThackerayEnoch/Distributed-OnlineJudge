package com.doj.constant;

import java.util.List;

public interface JudgeConstants {
    int NOT_SUBMITTED = -10;
    int SUBMITTED_UNKNOWN_RESULT = -5;
    int CANCELLED = -4;
    int PRESENTATION_ERROR = -3;
    int COMPILE_ERROR = -2;
    int WRONG_ANSWER = -1;
    int ACCEPTED = 0;
    int TIME_LIMIT_EXCEEDED = 1;
    int MEMORY_LIMIT_EXCEEDED = 2;
    int RUNTIME_ERROR = 3;
    int SYSTEM_ERROR = 4;
    int PENDING = 5;
    int COMPILING = 6;
    int JUDGING = 7;
    int PARTIAL_ACCEPTED = 8;
    int SUBMITTING = 9;
    int SUBMITTED_FAILED = 10;
    int NULL = 15;
    int JUDGE_SERVER_SUBMIT_PREFIX = -1002;
    static List<Integer> PENALTY_STATUS = List.of(WRONG_ANSWER, TIME_LIMIT_EXCEEDED, MEMORY_LIMIT_EXCEEDED, RUNTIME_ERROR, PRESENTATION_ERROR);
}

