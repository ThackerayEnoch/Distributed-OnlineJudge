package com.doj.util;


import com.doj.common.JudgeStatusConstants;
import com.doj.common.WorkingDirectoryConstants;


/**
 * @author ThackerayEnoch
 */
public class Constants {
    /**
     * @Description 提交评测结果的状态码
     * @Since 2021/1/1
     */
    public enum Judge {
        // 提交失败
        STATUS_NOT_SUBMITTED(JudgeStatusConstants.STATUS_NOT_SUBMITTED, "Not Submitted"),
        STATUS_CANCELLED(JudgeStatusConstants.STATUS_CANCELLED, "Cancelled"),
        STATUS_PRESENTATION_ERROR(JudgeStatusConstants.STATUS_PRESENTATION_ERROR, "Presentation Error"),
        STATUS_COMPILE_ERROR(JudgeStatusConstants.STATUS_COMPILE_ERROR, "Compile Error"),
        STATUS_WRONG_ANSWER(JudgeStatusConstants.STATUS_WRONG_ANSWER, "Wrong Answer"),
        STATUS_ACCEPTED(JudgeStatusConstants.STATUS_ACCEPTED, "Accepted"),
        STATUS_TIME_LIMIT_EXCEEDED(JudgeStatusConstants.STATUS_TIME_LIMIT_EXCEEDED, "Time Limit Exceeded"),
        STATUS_MEMORY_LIMIT_EXCEEDED(JudgeStatusConstants.STATUS_MEMORY_LIMIT_EXCEEDED, "Memory Limit Exceeded"),
        STATUS_RUNTIME_ERROR(JudgeStatusConstants.STATUS_RUNTIME_ERROR, "Runtime Error"),
        STATUS_SYSTEM_ERROR(JudgeStatusConstants.STATUS_SYSTEM_ERROR, "System Error"),
        STATUS_PENDING(JudgeStatusConstants.STATUS_PENDING, "Pending"),
        STATUS_COMPILING(JudgeStatusConstants.STATUS_COMPILING, "Compiling"),
        // 正在等待结果
        STATUS_JUDGING(JudgeStatusConstants.STATUS_JUDGING, "Judging"),
        STATUS_PARTIAL_ACCEPTED(JudgeStatusConstants.STATUS_PARTIAL_ACCEPTED, "Partial Accepted"),
        STATUS_SUBMITTING(JudgeStatusConstants.STATUS_SUBMITTING, "Submitting"),
        STATUS_SUBMITTED_FAILED(JudgeStatusConstants.STATUS_SUBMITTED_FAILED, "Submitted Failed"),
        STATUS_NULL(JudgeStatusConstants.STATUS_NULL, "No Status");

        private final Integer status;
        private final String name;

         Judge(Integer status, String name) {
            this.status = status;
            this.name = name;
        }

        public static Judge getTypeByStatus(int status) {
            for (Judge judge : Judge.values()) {
                if (judge.getStatus() == status) {
                    return judge;
                }
            }
            return STATUS_NULL;
        }

        public Integer getStatus() {
            return status;
        }

        public String getName() {
            return name;
        }
    }


    public enum RemoteJudge {


        HDU_JUDGE("HDU"),

        CF_JUDGE("CF"),

        GYM_JUDGE("GYM"),

        POJ_JUDGE("POJ"),

        SPOJ_JUDGE("SPOJ"),

        ATCODER_JUDGE("AC"),

        HDU_REMOTE_JUDGE_ACCOUNT("Hdu Remote Judge Account"),

        CF_REMOTE_JUDGE_ACCOUNT("Codeforces Remote Judge Account");

        private final String name;

        RemoteJudge(String remoteJudgeName) {
            this.name = remoteJudgeName;
        }

        public static RemoteJudge getTypeByName(String judgeName) {
            if (judgeName == null) {
                return null;
            }
            for (RemoteJudge remoteJudge : RemoteJudge.values()) {
                if (remoteJudge.getName().equals(judgeName)) {
                    return remoteJudge;
                }
            }
            return null;
        }

        public static String getListNameByOJName(String judgeName) {
            if (judgeName == null) {
                return null;
            }
            return switch (judgeName) {
                case "HDU" -> RemoteJudge.HDU_REMOTE_JUDGE_ACCOUNT.getName();
                case "CF" -> RemoteJudge.CF_REMOTE_JUDGE_ACCOUNT.getName();
                default -> null;
            };
        }

        public String getName() {
            return name;
        }
    }


    public enum JudgeMode {
        TEST("test"),
        DEFAULT("default"),
        SPJ("spj"),
        INTERACTIVE("interactive");

        private final String mode;

        JudgeMode(String mode) {
            this.mode = mode;
        }

        public static JudgeMode getJudgeMode(String mode) {
            for (JudgeMode judgeMode : JudgeMode.values()) {
                if (judgeMode.getMode().equals(mode)) {
                    return judgeMode;
                }
            }
            return null;
        }

        public String getMode() {
            return mode;
        }
    }

    public enum JudgeCaseMode{
        DEFAULT("default"),
        SUBTASK_LOWEST("subtask_lowest"),
        SUBTASK_AVERAGE("subtask_average"),
        ERGODIC_WITHOUT_ERROR("ergodic_without_error");

        private final String mode;

        JudgeCaseMode(String mode) {
            this.mode = mode;
        }

        public String getMode() {
            return mode;
        }
    }

    public enum JudgeDir {

        RUN_WORKPLACE_DIR(WorkingDirectoryConstants.BASE_DIR + "/run"),

        TEST_CASE_DIR(WorkingDirectoryConstants.BASE_DIR + "/testcase"),

        SPJ_WORKPLACE_DIR(WorkingDirectoryConstants.BASE_DIR + "/spj"),

        INTERACTIVE_WORKPLACE_DIR(WorkingDirectoryConstants.BASE_DIR + "/interactive"),

        TMPFS_DIR("/w");


        private final String content;

        JudgeDir(String content) {
            this.content = content;
        }

        public String getContent() {
            return content;
        }
    }

    /**
     * @Description 比赛相关的常量
     * @Since 2021/1/7
     */
    public enum Contest {
        TYPE_ACM(0, "ACM"),
        TYPE_OI(1, "OI"),

        STATUS_SCHEDULED(-1, "Scheduled"),
        STATUS_RUNNING(0, "Running"),
        STATUS_ENDED(1, "Ended"),

        AUTH_PUBLIC(0, "Public"),
        AUTH_PRIVATE(1, "Private"),
        AUTH_PROTECT(2, "Protect"),

        RECORD_NOT_AC_PENALTY(-1, "未AC通过算罚时"),
        RECORD_NOT_AC_NOT_PENALTY(0, "未AC通过不罚时"),
        RECORD_AC(1, "AC通过");

        private final Integer code;
        private final String name;

        Contest(Integer code, String name) {
            this.code = code;
            this.name = name;
        }

        public Integer getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }


}