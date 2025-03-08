package com.doj.pojo.vo.Statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ThackerayEnoch
 * @since 2025/2/19 16:32
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentsVO {
    private Long id;
    private String nickname;
    private Integer solved;
    private Integer attempts;
}
