package com.doj.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 判题状态详情DTO
 * @author ThackerayEnoch
 * @since 2025/1/12 13:59
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatusDetailJudgeDTO {
    private Long id;
    private Long uId;
    private Long pId;
    private Long cId;
    private Boolean codeShare;
    private Boolean openCaseResult;
    private Integer status;
    private Integer time;
    private Integer memory;
    private Integer length;
    private Integer score;
    private String title;
    private String createTime;
    private String nickname;
    private String language;
    private String code;
    private String errorMessage;
}
