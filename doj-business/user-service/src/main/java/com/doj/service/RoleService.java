package com.doj.service;

import com.doj.domain.Role;
import com.doj.exception.APIException;
import com.doj.pojo.dto.AddRolePermDTO;
import com.doj.pojo.dto.AddRoleUserDTO;
import com.doj.pojo.vo.PermInRoleVO;
import com.doj.pojo.vo.RoleUser;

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
    String updateRolePerm(AddRolePermDTO perms);
    /**
     * 获取角色下的用户
     * @param roleId 角色id
     * @return 用户列表
     * @author ThackerayEnoch
     * @since 2025/2/3 22:24
     **/
    List<RoleUser> getRoleUsers(Long roleId, Integer currentPage, Integer pageSize);
    /**
     * 获取角色下的用户数量
     * @param  roleId 角色id
     * @author ThackerayEnoch
     * @since 2025/2/4 12:21
     **/
    Integer getRoleUsersCount(Long roleId);
    /**
     * 添加角色用户
     * @param roleId 角色id
     * @param userId 用户id
     * @return 添加成功
     * @exception APIException 角色或用户不存在
     * @author ThackerayEnoch
     * @since 2025/2/3 22:25
     **/
    String addRoleUser(AddRoleUserDTO roleUser);
    /**
     * 删除角色中的用户
     * @param roleId 角色id
     * @param userId 用户id
     * @return 删除成功
     * @exception APIException 角色或用户不存在
     * @author ThackerayEnoch
     * @since 2025/2/3 22:26
     **/
    String deleteRoleUser(Long roleId, Long userId);

    List<Role> getNormalRoles();
}
