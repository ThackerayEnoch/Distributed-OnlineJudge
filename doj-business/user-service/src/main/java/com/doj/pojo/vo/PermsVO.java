package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 获取权限项时返回VO
 *
 * @author ThackerayEnoch
 * @since 2025/2/1 13:33
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermsVO implements Serializable {
    private Long id;
    private String name;
    private String description;
    private String perm;
    private Object type;
    private Long parentId;
    private Boolean status;
    private Date createTime;
    private Date updateTime;
}
