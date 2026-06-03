package com.doj.controller;

import com.doj.pojo.dto.LoginLogQueryDTO;
import com.doj.pojo.dto.OnlineUserDTO;
import com.doj.pojo.vo.AdminTokenListVO;
import com.doj.pojo.vo.AdminTokenVO;
import com.doj.service.AdminTokenService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 在线用户展示
 * @author ThackerayEnoch
 * @since 2026/5/26 11:00
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminTokenController {

    private final AdminTokenService adminTokenService;

    /**
     * 在线用户
     * @param dto 查询DTO
     * @author ThackerayEnoch
     * @since 2026/6/3 22:49
     **/
    @PostMapping("/admin/online-users")
    @PreAuthorize("@Perm.hasPermissionPrefix('online:view')")
    AdminTokenListVO listOnlineUsers(@RequestBody @Valid OnlineUserDTO dto) {
        return adminTokenService.listOnlineUsers(dto);
    }
    /**
     * 踢掉用户
     * @param uid 用户ID
     * @author ThackerayEnoch
     * @since 2026/6/3 22:53
     **/
    @DeleteMapping("/admin/online-users/{uid}")
    @PreAuthorize("@Perm.hasPermissionPrefix('online:delete')")
    String kickOutOnlineUser(@NotNull @PathVariable Long uid) {
        return adminTokenService.kickOutOnlineUser(uid);
    }
}
