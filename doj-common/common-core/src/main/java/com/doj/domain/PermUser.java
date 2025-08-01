package com.doj.domain;

import lombok.Data;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/4/30 14:59
 */
@Data
public class PermUser {
    private Long id;
    private String username;
    private Integer isParticipant;
    private Integer isCreatorOrContributor;

    public boolean hasAccess() {
        return isParticipant == 1 || isCreatorOrContributor == 1;
    }
}
