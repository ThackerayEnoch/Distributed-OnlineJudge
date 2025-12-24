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
 * @since 2025/8/3 15:40
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WhitelistImportParseVO implements Serializable {
    private Long userId;
    private String username;
    private String nickname;
}
