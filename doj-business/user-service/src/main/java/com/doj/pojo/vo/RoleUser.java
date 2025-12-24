package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author ThackerayEnoch
 * @since 2025/2/3 22:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RoleUser implements Serializable {
    private Long id;
    private String username;
    private String nickname;
    private Boolean status;
    private Date createTime;
    private Date updateTime;
}
