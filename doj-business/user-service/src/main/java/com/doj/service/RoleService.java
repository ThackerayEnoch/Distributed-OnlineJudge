package com.doj.service;

import com.doj.domain.Role;
import com.doj.exception.APIException;
import com.doj.pojo.dto.AddRolePermDTO;
import com.doj.pojo.vo.PermInRoleVO;

import java.util.List;

/**
 * 角色服务接口
 * @author ThackerayEnoch
 * @since 2025/2/3 13:53
 **/
public interface RoleService {
    /**
     * 获取所有角色
     * @return 角色列表
     * @author ThackerayEnoch
     * @since 2025/2/3 14:05
     */
    List<Role> getRoles();
    /**
     * 获取指定角色的所有权限
     * @param roleId 角色ID
     * @return 指定角色的所有权限
     * @exception APIException 角色不存在
     * @author ThackerayEnoch
     * @since 2025/2/3 14:05
     **/
    List<PermInRoleVO> getRolePerm(Long roleId);
    /**
     * 添加角色权限
     * @param perms 权限列表(会挑选出新的自动插入)
     * @return 添加成功
     * @exception APIException 角色不存在
     * @author ThackerayEnoch
     * @since 2025/2/3 20:15
     **/
    String addRolePerm(AddRolePermDTO perms);
}
