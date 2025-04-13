package com.doj.domain;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContestCollaborator {
    private Long id;

    /**
    * 作业ID
    */
    private Long contestId;

    /**
    * 用户ID
    */
    private Long userId;

    private Date createTime;
}