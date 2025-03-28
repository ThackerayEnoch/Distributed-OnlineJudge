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
public class GroupUser {
    /**
    * 记录id
    */
    private Long id;

    /**
    * 用户id
    */
    private Long userId;

    /**
    * 班级id
    */
    private Long groupId;

    private Date createTime;

    private Date updateTime;
}