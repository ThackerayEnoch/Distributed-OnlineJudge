package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 角色权限数据VO
 * @author ThackerayEnoch
 * @since 2025/2/3 13:59
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PermInRoleDataVO implements Serializable {
    private Long id;
    private String name;
    private String code;
    private String description;
    private Date createTime;
    private Date updateTime;
}
