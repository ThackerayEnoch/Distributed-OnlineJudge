package com.doj.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/24 19:50
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContestUserUnresolvedBO {
    private String contestTitle;
    private Long userId;
    private Date endTime;
    private Integer unresolvedCount;
}
