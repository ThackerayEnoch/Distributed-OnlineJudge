package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/24 22:54
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoVO implements Serializable {
    private String nickname;
    private String course;
    private String tag;
    private String email;
    private Integer totalSubmitCount;
    private Integer solvedCount;
    private Integer rank;
}
