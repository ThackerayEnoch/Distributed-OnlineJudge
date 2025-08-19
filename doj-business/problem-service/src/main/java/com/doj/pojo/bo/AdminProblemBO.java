package com.doj.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Admin的题目列表BO，即封装从数据库查出来的信息。
 * @author ThackerayEnoch
 * @since 2025/2/6 21:51
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminProblemBO {
    private Long id;
    private String displayId;
    private String title;
    private String createdUser;
    private Date createTime;
    private String modifiedUser;
    private Date updateTime;
    private Boolean isRemote;
    private Integer auth;
}
