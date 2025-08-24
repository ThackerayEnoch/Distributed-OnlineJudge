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
public class ContestGroup {
    private Long id;

    private Long contestId;

    private Long groupId;

    private Date createTime;
}