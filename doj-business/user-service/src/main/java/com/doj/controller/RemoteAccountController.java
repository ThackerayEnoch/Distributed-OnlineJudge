package com.doj.controller;

import com.doj.domain.Perm;
import com.doj.domain.RemoteJudgeAccount;
import com.doj.pojo.dto.CreateRemoteAccountDTO;
import com.doj.pojo.dto.UpdateRemoteAccountDTO;
import com.doj.pojo.vo.RemoteJudgeAccountVO;
import com.doj.service.RemoteAccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/19 22:16
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class RemoteAccountController {

    private final RemoteAccountService remoteAccountService;

    /**
     * 获取所有远程评测账号
     *
     * @author ThackerayEnoch
     * @since 2025/8/19 22:21
     **/
    @GetMapping("/admin/remote-judge-accounts")
    @PreAuthorize("@Perm.hasPermissionPrefix('remoteAccount:view:all')")
    List<RemoteJudgeAccountVO> getAdminRemoteJudgeAccounts(@NotNull @RequestParam Integer offset, @RequestParam(required = false) String username,
                                                           @RequestParam(required = false) String oj, @NotNull @RequestParam Integer status,
                                                           @NotNull @RequestParam Integer privateStatus) {
        return remoteAccountService.getAdminRemoteJudgeAccounts(offset, username, oj, status, privateStatus);
    }

    /**
     * 获取远程评测账号数量
     *
     * @author ThackerayEnoch
     * @since 2025/8/19 22:21
     **/
    @GetMapping("/admin/remote-judge-accounts-count")
    @PreAuthorize("@Perm.hasPermissionPrefix('remoteAccount:view:all')")
    Integer getAdminRemoteJudgeAccountsCount(@RequestParam(required = false) String username, @NotNull @RequestParam Integer privateStatus,
                                             @RequestParam(required = false) String oj, @NotNull @RequestParam Integer status) {
        return remoteAccountService.getAdminRemoteJudgeAccountCounts(username, oj, status, privateStatus);
    }

    /**
     * 创建远程评测账号
     *
     * @author ThackerayEnoch
     * @since 2025/8/20 13:30
     **/
    @PostMapping("/admin/remote-judge-accounts")
    @PreAuthorize("@Perm.hasPermissionPrefix('remoteAccount:create')")
    public String createRemoteJudgeAccount(@Valid @RequestBody CreateRemoteAccountDTO dto) {
        return remoteAccountService.createRemoteJudgeAccount(dto);
    }

    /**
     * 更新远程评测账号
     *
     * @author ThackerayEnoch
     * @since 2025/8/20 13:30
     **/
    @PutMapping("/admin/remote-judge-accounts")
    @PreAuthorize("@Perm.hasPermissionPrefix('remoteAccount:update')")
    public String updateRemoteJudgeAccount(@Valid @RequestBody UpdateRemoteAccountDTO dto) {

        return remoteAccountService.updateRemoteJudgeAccount(dto);
    }

    /**
     * 删除远程评测账号
     *
     * @author ThackerayEnoch
     * @since 2025/8/20 13:30
     **/
    @DeleteMapping("/admin/remote-judge-accounts/{id}")
    @PreAuthorize("@Perm.hasPermissionPrefix('remoteAccount:delete')")
    public String deleteRemoteJudgeAccount(@PathVariable("id") Long id) {
        return remoteAccountService.deleteRemoteJudgeAccount(id);
    }

    /**
     * 测试远程评测账号连接
     *
     * @author ThackerayEnoch
     * @since 2025/8/20 13:30
     **/
    @GetMapping("/admin/remote-judge-accounts/test/{id}")
    @PreAuthorize("@Perm.hasPermissionPrefix('remoteAccount:view:all')")
    public String testConnection(@PathVariable("id") @NotNull Long id) {
        return remoteAccountService.testConnection(id);
    }
}
