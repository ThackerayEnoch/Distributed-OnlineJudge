package com.doj.controller;

import com.doj.model.UserIpStrategy;
import com.doj.pojo.dto.UpdateWhitelistStatus;
import com.doj.pojo.dto.UserWhitelistDTO;
import com.doj.pojo.vo.SearchUsersVO;
import com.doj.pojo.vo.UserIpStrategyVO;
import com.doj.service.AdminUserWhitelistService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户IP白名单控制器
 *
 * @author ThackerayEnoch
 * @since 2025/8/1 17:22
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminUserWhitelistController {

    private final AdminUserWhitelistService adminUserWhitelistService;

    /**
     * 获取用户IP白名单列表
     *
     * @param offset        分页偏移量
     * @param status        状态筛选 0-禁用 1-启用 2-全部
     * @param filter        创建人筛选 all-全部 own-仅自己
     * @param searchContent 搜索内容 昵称或学号
     * @return 用户IP白名单策略列表
     * @author ThackerayEnoch
     * @since 2025/8/1 17:22
     */
    @GetMapping("/admin/user/whitelist")
    @PreAuthorize("@Perm.hasPermissionPrefix('whitelist:view')")
    public List<UserIpStrategyVO> userWhitelists(@RequestParam @NotNull Integer offset, @RequestParam @NotNull Integer status, @RequestParam @NotBlank String filter, @RequestParam(required = false, defaultValue = "") String searchContent) {
        return adminUserWhitelistService.getAdminUserWhitelist(offset, status, filter, searchContent);
    }

    /**
     * 获取用户IP白名单数量(用于分页)
     *
     * @param status        状态筛选 0-禁用 1-启用 2-全部
     * @param searchContent 搜索内容
     *                      @param filter        创建人筛选 all-全部 own-仅自己
     * @return 用户IP白名单数量
     * @author ThackerayEnoch
     * @since 2025/8/1 17:22
     */
    @GetMapping("/admin/user/whitelist/count")
    @PreAuthorize("@Perm.hasPermissionPrefix('whitelist:view')")
    public Integer userWhitelistCount(@RequestParam @NotNull Integer status, @RequestParam @NotBlank String filter, @RequestParam(required = false, defaultValue = "") String searchContent) {
        return adminUserWhitelistService.getAdminUserWhitelistCount(status, filter, searchContent);
    }

    /**
     * 创建用户IP白名单
     *
     * @param dto 用户IP策略
     * @return 操作结果
     * @author ThackerayEnoch
     * @since 2025/8/1 17:22
     */
    @PostMapping("admin/user/whitelist")
    @PreAuthorize("@Perm.hasPermissionPrefix('whitelist:create')")
    public String createUserWhitelist(@Valid @RequestBody UserWhitelistDTO dto) {
        return adminUserWhitelistService.createUserWhitelist(dto);
    }

    /**
     * 更新用户IP白名单状态
     *
     * @param userId 用户ID
     * @param status 状态 0-禁用 1-启用
     * @return 操作结果
     * @author ThackerayEnoch
     * @since 2025/8/1 17:22
     */
    @PutMapping("admin/user/whitelist/{userId}")
    @PreAuthorize("@Perm.hasPermissionPrefix('whitelist:update')")
    public String updateUserWhitelistStatus(@PathVariable Long userId,@NotNull @RequestBody UpdateWhitelistStatus status) {
        return adminUserWhitelistService.updateUserWhitelistStatus(userId, status.getStatus());
    }

    /**
     * 更新用户IP白名单
     *
     * @param dto 用户IP策略
     * @return 操作结果
     * @author ThackerayEnoch
     * @since 2025/8/1 17:22
     */
    @PutMapping("admin/user/whitelist")
    @PreAuthorize("@Perm.hasPermissionPrefix('whitelist:update')")
    public String updateUserWhitelist(@Valid @RequestBody UserWhitelistDTO dto) {
        return adminUserWhitelistService.updateUserWhitelist(dto);
    }

    /**
     * 删除用户IP策略
     *
     * @param userId 用户ID
     * @return 操作结果
     * @author ThackerayEnoch
     * @since 2025/8/1 17:22
     */
    @DeleteMapping("admin/user/whitelist/{userId}")
    @PreAuthorize("@Perm.hasPermissionPrefix('whitelist:delete')")
    public String deleteUserWhitelist(@NotNull @PathVariable Long userId) {
        return adminUserWhitelistService.deleteUserWhitelist(userId);
    }
    /**
     * 用户搜索
     *
     * @param searchContent 搜索内容
     * @return 用户列表
     * @author ThackerayEnoch
     * @since 2025/8/1 17:22
     */
    @GetMapping("/admin/user/whitelist/parse")
    @PreAuthorize("@Perm.hasPermissionPrefix('whitelist:create')")
    public List<SearchUsersVO> searchUserWhitelist(@NotBlank @RequestParam String searchContent) {
        return adminUserWhitelistService.searchUserWhitelist(searchContent);
    }
}
