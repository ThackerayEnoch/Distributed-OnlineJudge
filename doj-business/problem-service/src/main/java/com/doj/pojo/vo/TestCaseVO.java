package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 单个测试点VO
 * @author ThackerayEnoch
 * @since 2025/1/12 13:20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class TestCaseVO {
    private Long id;
    private Integer status;
    private Integer time;
    private Integer memory;
    private Integer score;
}
