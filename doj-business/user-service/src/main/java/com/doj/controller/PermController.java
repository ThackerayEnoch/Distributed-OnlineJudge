package com.doj.controller;

import com.doj.domain.Perm;
import com.doj.pojo.dto.AddPermDTO;
import com.doj.pojo.vo.PermsVO;
import com.doj.service.PermService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限控制器
 * @author ThackerayEnoch
 * @since 2025/1/31 20:50
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class PermController {

    private final PermService permService;

    /**
     * 根据类别获取所有权限项
     * @param type 类别
     * @return 权限项数组
     * @author ThackerayEnoch
     **/
    @PreAuthorize("hasAuthority('perm:read')")
    @GetMapping("/perms")
    public List<PermsVO> getPerms( @NotBlank @RequestParam String type,@NotNull @RequestParam String parentId) {
        return permService.getPerms(type,parentId);
    }
    /**
     * 获取单个权限项信息
     * @return 权限项信息
     * @author ThackerayEnoch
     * @since 2025/2/1 17:10
     **/
    @PreAuthorize("hasAuthority('perm:read')")
    @GetMapping("/perm")
    public List<Perm>  getPerm(@NotNull @RequestParam String context,@NotBlank @RequestParam String type) {
        return permService.getPerm(context,type);
    }
    /**
     * 获取权限项数量
     * @param type 类别
     * @return 权限项数量
     * @author ThackerayEnoch
     */
    @PreAuthorize("hasAuthority('perm:read')")
    @GetMapping("/perms/count")
    public Integer getPermsCount(@NotBlank @RequestParam String type,@NotNull @RequestParam String parentId) {
        return permService.getPermsCount(type,parentId);
    }
    /**
     * 添加权限项
     * @param permDTO 权限项信息
     * @return 新建成功
     * @author ThackerayEnoch
     */
    @PreAuthorize("hasAuthority('perm:create')")
    @PostMapping("/perm")
    public String addPerm(@Valid @RequestBody AddPermDTO permDTO) {
        return permService.addPerm(permDTO);
    }
    /**
     * 更新权限项
     * @param addPermDTO 权限项信息
     * @return 更新成功
     * @author ThackerayEnoch
     */
    @PreAuthorize("hasAuthority('perm:update')")
    @PutMapping("/perm")
    public String updatePerm(@Valid @RequestBody AddPermDTO addPermDTO) {
        return permService.updatePerm(addPermDTO);
    }
    /**
     * 删除权限项
     * @param permId 权限项ID
     * @return 删除成功
     * @author ThackerayEnoch
     */
    @PreAuthorize("hasAuthority('perm:delete')")
    @DeleteMapping("/perm/{permId}")
    public String deletePerm(@NotNull @PathVariable("permId") Long permId) {
        return permService.deletePerm(permId);
    }
}
