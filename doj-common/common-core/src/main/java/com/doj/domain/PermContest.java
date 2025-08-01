package com.doj.domain;

import lombok.Data;

import java.util.Date;

/**
 * @author ThackerayEnoch
 * @since 2025/4/30 20:30
 */
@Data
public class PermContest {
    private Long contestId;
    private Integer auth;
    private Integer visible;
}
