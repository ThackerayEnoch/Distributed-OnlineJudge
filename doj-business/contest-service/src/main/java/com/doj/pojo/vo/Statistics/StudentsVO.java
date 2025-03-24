package com.doj.pojo.vo.Statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author ThackerayEnoch
 * @since 2025/2/19 16:32
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentsVO implements Serializable {
    private Long id;
    private String nickname;
    private Integer solved;
    private Integer attempts;
}
