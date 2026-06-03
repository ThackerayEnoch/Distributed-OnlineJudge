package com.doj.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author ThackerayEnoch
 * @since  2026/6/3 22:50
 */
@Data
@Builder
@AllArgsConstructor
public class OnlineUserDTO {
    private Integer offset;
    private Integer page;
}
