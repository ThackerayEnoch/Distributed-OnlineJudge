package com.doj.controller;

import com.doj.pojo.dto.LoginLogQueryDTO;
import com.doj.pojo.vo.AdminLoginLogResultVO;
import com.doj.pojo.vo.AdminLoginLogsStatVO;
import com.doj.service.AdminLoginLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 登录日志展示
 * @author ThackerayEnoch
 * @since 2026/5/26 11:00
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminLoginLogController {

    private final AdminLoginLogService adminLoginLogService;

    /**
     * 管理页面登录日志
     * @param dto 查询参数
     * @return 分页登录日志
     * @author ThackerayEnoch
     * @since 2026/5/26 11:13
     **/
    @PostMapping("/admin/login-logs")
    @PreAuthorize("@Perm.hasPermissionPrefix('loginLog:view')")
    AdminLoginLogResultVO getAdminLoginLogs(@RequestBody @Valid LoginLogQueryDTO dto) {
        return adminLoginLogService.getAdminLoginLogs(dto);
    }
    /**
     * 管理页面登录日志统计
     * @return 登录日志统计数据
     * @author ThackerayEnoch
     * @since 2026/5/26 11:14
     **/
    @GetMapping("/admin/login-logs")
    @PreAuthorize("@Perm.hasPermissionPrefix('loginLog:view')")
    AdminLoginLogsStatVO getStat(){
        return adminLoginLogService.getStat();
    }
}
