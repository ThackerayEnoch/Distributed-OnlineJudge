package com.doj.controller;

import com.doj.domain.Role;
import com.doj.exception.APIException;
import com.doj.pojo.dto.AddRolePermDTO;
import com.doj.pojo.vo.PermInRoleVO;
import com.doj.service.RoleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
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
    @GetMapping("/roles")
    public List<Role> getRoles() {
        return roleService.getRoles();
    }
    /**
     * 获取指定角色的所有权限
     * @param roleId 角色ID
     * @exception APIException 角色不存在
     * @author ThackerayEnoch
     * @since 2025/2/3 14:02
     **/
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
    @PutMapping("/role/perms")
    public String addRolePerm(@Valid @RequestBody AddRolePermDTO perms) {
        return roleService.addRolePerm(perms);
    }
}
