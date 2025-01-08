package com.doj.pojo.vo;

import com.doj.pojo.domain.JudgeCase;
import lombok.Data;

import java.util.List;

/**
 * @Author Himit_ZH
 * @Date 2022/8/28
 */
@Data
public class JudgeCaseVO {

    /**
     * 当judgeCaseMode为default时
     */
    private List<JudgeCase> judgeCaseList;

    /**
     * 当judgeCaseMode为subtask_lowest,subtask_average时
     */
    private List<SubTaskJudgeCaseVO> subTaskJudgeCaseVoList;

    /**
     * default,subtask_lowest,subtask_average
     */
    private String judgeCaseMode;
}
