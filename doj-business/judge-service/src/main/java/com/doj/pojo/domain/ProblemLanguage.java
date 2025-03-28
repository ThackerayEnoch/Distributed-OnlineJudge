package com.doj.pojo.domain;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProblemLanguage {
    private Long id;

    private Long pid;

    private Long lid;

    private Date createTime;

    private Date updateTime;
}