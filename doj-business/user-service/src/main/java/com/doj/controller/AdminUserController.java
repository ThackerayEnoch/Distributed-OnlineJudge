package com.doj.controller;

import com.doj.pojo.dto.AdminCreateUserInfoDTO;
import com.doj.pojo.dto.AdminUpdateUserDTO;
import com.doj.pojo.dto.EnableUser;
import com.doj.pojo.dto.UpdateUserExpireTimeDTO;
import com.doj.pojo.vo.AdminUserInfoVO;
import com.doj.service.AdminUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 *
 * @author ThackerayEnoch
 * @since 2025/2/23 13:05
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminUserController {
    private final AdminUserService adminUserService;

    /**
     * 获取用户信息
     *
     * @param offset  分页偏移量
     * @param limit   分页大小
     * @param content 搜索内容
     * @author ThackerayEnoch
     * @since 2025/2/23 13:09
     **/
    @PreAuthorize("hasAuthority('user:view:all')")
    @GetMapping("/admin/users")
    public List<AdminUserInfoVO> getAdminUserInfo(@NotNull @RequestParam Integer offset, @NotNull @RequestParam Integer limit, @RequestParam String content) {
        return adminUserService.getAdminUserInfo(offset, limit, content);
    }
    /**
     * 获取用户数量
     * @param content 搜索内容
     * @author ThackerayEnoch
     * @since 2025/2/23 19:28
     **/
    @PreAuthorize("hasAuthority('user:view:all')")
    @GetMapping("/admin/users/count")
    public Integer getAdminUserCount(@RequestParam String content) {
        return adminUserService.getAdminUserCount(content);
    }
    /**
     * 更新用户信息
     * @param data 用户信息
     * @author ThackerayEnoch
     * @since 2025/2/23 19:51
     **/
    @PreAuthorize("@Perm.hasPermissionPrefix('user:update')")
    @PutMapping("/admin/user")
    public String updateUserInfo(@Valid @RequestBody AdminUpdateUserDTO data) {
        return adminUserService.updateUserInfo(data);
    }
    /**
     * 更新用户过期时间
     * @param dto 用户ID与过期时间
     * @author ThackerayEnoch
     * @since 2025/2/23 19:51
     **/
    @PreAuthorize("@Perm.hasPermissionPrefix('user:update')")
    @PutMapping("/admin/user/expire")
    public String updateUserExpireTime(@Valid @RequestBody UpdateUserExpireTimeDTO dto) {
        return adminUserService.updateUserExpireTime(dto);
    }
    /**
     * 添加用户信息
     * @param data 用户信息
     * @return 创建成功
     * @since 2025/2/23 19:51
     * @author ThackerayEnoch
     */
    @PreAuthorize("@Perm.hasPermissionPrefix('user:create')")
    @PostMapping("/admin/user")
    public String addUserInfo(@Valid @RequestBody AdminCreateUserInfoDTO data) {
        return adminUserService.addUserInfo(data);
    }
    /**
     * 批量添加用户信息
     * @param data 用户信息
     * @return 创建成功
     * @author ThackerayEnoch
     * @since 2025/2/24 22:19
     **/
    @PreAuthorize("@Perm.hasPermissionPrefix('user:create')")
    @PostMapping("/admin/users")
    public String addUserInfoBatch(@Valid @RequestBody List<AdminCreateUserInfoDTO> data) {
        return adminUserService.addUserInfoBatch(data);
    }
    /**
     * 启用用户
     * @param users 用户ID列表
     * @author ThackerayEnoch
     * @since 2025/3/30 16:03
     **/
    @Deprecated
    @PostMapping("/admin/user/enable")
    @PreAuthorize("hasAuthority('user:enable')")
    public String enableUser(@Valid @RequestBody List<EnableUser> users) {
        return adminUserService.enableUser(users);
    }
}
