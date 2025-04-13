
package com.doj.controller;

import com.doj.domain.Role;
import com.doj.exception.APIException;
import com.doj.pojo.dto.AddRolePermDTO;
import com.doj.pojo.dto.AddRoleUserDTO;
import com.doj.pojo.vo.PermInRoleVO;
import com.doj.pojo.vo.RoleUser;
import com.doj.service.RoleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色控制器
 * @author ThackerayEnoch
 * @since 2025/2/3 13:50
 */
@Validated
@RestController
@RequestMapping
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;
    /**
     * 获取所有角色
     * @author ThackerayEnoch
     * @since 2025/2/3 13:55
     **/
    @PreAuthorize("hasAuthority('role:view:all')")
    @GetMapping("/roles")
    public List<Role> getRoles() {
        return roleService.getRoles();
    }
    @PreAuthorize("hasAuthority('role:view')")
    @GetMapping("/roles/normal")
    public List<Role> getNormalRoles(){
        return roleService.getNormalRoles();
    }
    /**
     * 获取指定角色的所有权限
     * @param roleId 角色ID
     * @exception APIException 角色不存在
     * @author ThackerayEnoch
     * @since 2025/2/3 14:02
     **/
    @PreAuthorize("hasAuthority('role:view:all')")
    @GetMapping("/role/perms")
    public List<PermInRoleVO> getRolePerm(@RequestParam @NotNull Long roleId) {
        return roleService.getRolePerm(roleId);
    }
    /**
     * 添加角色权限
     * @param perms 权限列表(会挑选出新的自动插入)
     * @exception APIException 角色不存在
     * @author ThackerayEnoch
     * @since 2025/2/3 20:15
     **/
    @PreAuthorize("hasAuthority('role:update')")
    @PutMapping("/role/perms")
    public String updateRolePerm(@Valid @RequestBody AddRolePermDTO perms) {
        return roleService.updateRolePerm(perms);
    }
    /**
     * 获取角色下的用户
     * @param roleId 角色id
     * @return 用户列表
     * @author ThackerayEnoch
     * @since 2025/2/3 22:24
     **/
    @PreAuthorize("hasAuthority('role:view:all')")
    @GetMapping("/role/users")
    public List<RoleUser> getRoleUsers(@RequestParam @NotNull Long roleId,@RequestParam @NotNull Integer currentPage) {
        return roleService.getRoleUsers(roleId,currentPage,10);
    }
    /**
     * 获取角色下的用户数量
     * @param  roleId 角色id
     * @author ThackerayEnoch
     * @since 2025/2/4 12:21
     **/
    @PreAuthorize("hasAuthority('role:view:all')")
    @GetMapping("role/users/count")
    public Integer getRoleUsersCount(@RequestParam @NotNull Long roleId) {
        return roleService.getRoleUsersCount(roleId);
    }
    /**
     * 添加角色用户
     * @param roleUser 角色用户
     * @return 添加成功
     * @exception APIException 角色或用户不存在
     * @author ThackerayEnoch
     * @since 2025/2/3 22:25
     **/
    @PreAuthorize("@Perm.hasPermissionPrefix('role:assign')")
    @PostMapping("/role/user")
    public String addRoleUser(@RequestBody @Valid AddRoleUserDTO roleUser) {
        return roleService.addRoleUser(roleUser);
    }
    /**
     * 删除角色中的用户
     * @param roleId 角色id
     * @param userId 用户id
     * @return 删除成功
     * @exception APIException 角色或用户不存在
     * @author ThackerayEnoch
     * @since 2025/2/3 22:26
     **/
    @PreAuthorize("hasAuthority('role:delete')")
    @DeleteMapping("/role/user/{roleId}/{userId}")
    public String deleteRoleUser(@PathVariable @NotNull Long roleId, @PathVariable @NotNull Long userId) {
        return roleService.deleteRoleUser(roleId, userId);
    }
}
