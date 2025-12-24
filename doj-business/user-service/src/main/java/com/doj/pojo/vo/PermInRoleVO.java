package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 角色权限VO
 * @author ThackerayEnoch
 * @since 2025/2/3 13:57
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PermInRoleVO implements Serializable {
    private String key;
    private PermInRoleDataVO data;
    private List<PermInRoleVO> children;
}
