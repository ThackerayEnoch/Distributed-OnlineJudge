package com.doj.pojo.vo;

import lombok.Data;

/**
 * 获取全部作业的VO
 * @author ThackerayEnoch
 * @since 2025/1/24 19:57
 */
@Data
public class HomeworkProblemVO {
    private int displayId;
    private int problemId;
    private int contestId;
    private int userId;
    private String title;
    private int submitCount;
    private int acceptCount;
}