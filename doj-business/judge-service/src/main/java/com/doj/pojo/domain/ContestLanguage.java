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
public class ContestLanguage {
    /**
    * 记录id
    */
    private Long id;

    private Long contestId;

    private Long languageId;

    private Date createTime;

    private Date updateTime;
}