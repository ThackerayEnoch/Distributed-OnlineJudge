package com.doj.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/26 13:51
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminContestStatusUpdateDTO {
    private Long id;
    private Boolean status;
}
