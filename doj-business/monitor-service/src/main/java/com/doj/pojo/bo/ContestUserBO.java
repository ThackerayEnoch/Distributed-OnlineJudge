package com.doj.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/24 19:32
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContestUserBO {
    Long contestId;
    List<Long> problemIds;
    List<Long> userIds;
}
