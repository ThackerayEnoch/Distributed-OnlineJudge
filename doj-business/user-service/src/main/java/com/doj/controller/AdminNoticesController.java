package com.doj.controller;

import com.doj.pojo.dto.AddUpdateNoticeDTO;
import com.doj.pojo.vo.AdminNoticesVO;
import com.doj.service.AdminNoticesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/3/29 13:34
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminNoticesController {

    private final AdminNoticesService adminNoticesService;

    /**
     * 获取全部公告
     * @author ThackerayEnoch
     * @since 2025/3/29 14:39
     **/
    @GetMapping("/admin/notices")
    @PreAuthorize("@Perm.hasPermissionPrefix('notices:view')")
    public List<AdminNoticesVO> getAdminNotices() {
        return adminNoticesService.getAdminNotices();
    }
    /**
     * 获取单个公告
     * @param id ID
     * @author ThackerayEnoch
     * @since 2025/3/29 14:39
     **/
    @GetMapping("/admin/notices/{id}")
    @PreAuthorize("@Perm.hasPermissionPrefix('notices:view')")
    public AdminNoticesVO getAdminNoticeById(@PathVariable Long id) {
        return adminNoticesService.getAdminNoticeById(id);
    }
    /**
     * 创建通知
     * @param dto DTO
     * @author ThackerayEnoch
     * @since 2025/3/29 14:39
     **/
    @PostMapping("/admin/notices")
    @PreAuthorize("hasAuthority('notices:create')")
    public String createAdminNotice(@Valid @RequestBody AddUpdateNoticeDTO dto) {
        return adminNoticesService.createAdminNotice(dto);
    }
    /**
     * 更新通知
     *@param dto DTO
     * @author ThackerayEnoch
     * @since 2025/3/29 14:39
     **/
    @PutMapping("/admin/notices/{id}")
    @PreAuthorize("hasAuthority('notices:update')")
    public String updateAdminNotice(@PathVariable Long id,@Valid @RequestBody AddUpdateNoticeDTO dto) {
        return adminNoticesService.updateAdminNotice(id,dto);
    }
    /**
     * 删除通知
     * @param id ID
     * @author ThackerayEnoch
     * @since 2025/3/29 14:41
     **/
    @DeleteMapping("/admin/notices/{id}")
    @PreAuthorize("hasAuthority('notices:delete')")
    public String deleteAdminNotice(@PathVariable Long id) {
        return adminNoticesService.deleteAdminNotice(id);
    }
}
