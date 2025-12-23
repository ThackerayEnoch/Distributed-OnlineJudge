package com.doj.domain;

import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContestNotifications implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private String nickname;

    private String title;

    private Long contestId;

    private String content;

    private Date createTime;
}