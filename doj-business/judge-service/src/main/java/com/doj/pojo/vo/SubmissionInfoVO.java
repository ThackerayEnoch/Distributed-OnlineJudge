package com.doj.pojo.vo;

import com.doj.pojo.domain.Judge;
import lombok.Data;

/**
 * @Author: Himit_ZH
 * @Date: 2022/3/11 11:38
 * @Description:
 */
@Data
public class SubmissionInfoVO {

    private Judge submission;

    private Boolean codeShare;
}