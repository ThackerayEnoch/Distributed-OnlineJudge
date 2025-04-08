package com.doj.controller;

import com.doj.pojo.dto.AdminCreateGroupDTO;
import com.doj.pojo.vo.AdminGroupInfoVO;
import com.doj.pojo.vo.AdminGroupVO;
import com.doj.service.AdminGroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/23 13:43
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminGroupController {

    private final AdminGroupService adminGroupService;

    /**
     * 获取所有组
     * @param offset 分页偏移量
     * @param type 类型(own是我创建的，all是全部)
     * @param auth 权限
     * @param status 状态(-1全部，0进行中，1已结束)
     * @return 组列表
     * @author ThackerayEnoch
     * @since 2025/3/23 14:33
     **/
    @GetMapping("/admin/groups")
    @PreAuthorize("@Perm.hasPermissionPrefix('group:view')")
    public List<AdminGroupVO> adminGroup(@RequestParam("offset") Integer offset, @RequestParam("type") String type,
                                         @RequestParam("auth") Integer[] auth, @RequestParam("status") Integer status) {
        return adminGroupService.adminGroup(offset, type, auth, status);
    }
    /**
     * 获取组数量
     * @param type 类型(own是我创建的，all是全部)
     * @param auth 权限
     * @param status 状态(-1全部，0进行中，1已结束)
     * @return 组数量
     * @author ThackerayEnoch
     * @since 2025/3/23 15:13
     **/
    @GetMapping("/admin/groups/count")
    @PreAuthorize("@Perm.hasPermissionPrefix('group:view')")
    public Integer adminGroupCount(@RequestParam("type") String type, @RequestParam("auth") Integer[] auth, @RequestParam("status") Integer status) {
        return adminGroupService.adminGroupCount(type, auth, status);
    }
    /**
     * 获取组详情
     * @param id 组id
     * @return 组详情
     * @since 2025/3/23 14:33
     * @author ThackerayEnoch
     **/
    @GetMapping("/admin/group")
    @PreAuthorize("@Perm.hasPermissionPrefix('group:view')")
    public AdminGroupInfoVO getGroup(@RequestParam("id") Long id) {
        return adminGroupService.getGroup(id);
    }
    /**
     * 创建组
     * @param dto 创建组参数
     * @return 创建结果
     * @since 2025/3/23 14:33
     * @author ThackerayEnoch
     **/
    @PostMapping("/admin/group")
    @PreAuthorize("hasAuthority('group:create')")
    public String createGroup(@Valid @RequestBody AdminCreateGroupDTO dto) {
        return adminGroupService.createGroup(dto);
    }
    /**
     * 更新组
     * @param dto 更新组参数
     * @return 更新结果
     * @since 2025/3/23 14:33
     * @author ThackerayEnoch
     **/
    @PutMapping("/admin/group")
    @PreAuthorize("hasAuthority('group:update')")
    public String updateGroup(@Valid @RequestBody AdminCreateGroupDTO dto) {
        return adminGroupService.updateGroup(dto);
    }
    /**
     * 删除组
     * @param id 组id
     * @return 删除结果
     * @since 2025/3/23 14:33
     * @author ThackerayEnoch
     **/
    @DeleteMapping("/admin/group/{id}")
    @PreAuthorize("hasAuthority('group:delete')")
    public String deleteGroup(@PathVariable("id") Long id) {
        return adminGroupService.deleteGroup(id);
    }
}
