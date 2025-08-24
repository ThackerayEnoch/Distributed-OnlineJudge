package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

/**
 *判题状态详情VO
 * @author ThackerayEnoch
 * @since 2025/1/12 13:19
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class StatusDetailVO {

    private Long id;
    private Long pId;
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
    private Boolean openCase;
    private Boolean codeShare;
    private Boolean isRemote;
    private List<TestCaseVO> testcase;
}
