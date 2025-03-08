package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/28 23:46
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JudgeMonitorVO {
    private Integer userCount;
    private Integer totalUserCount;
    private Integer submitCount;
    private Integer solvedCount;
    private List<Integer> languageCount;
}
