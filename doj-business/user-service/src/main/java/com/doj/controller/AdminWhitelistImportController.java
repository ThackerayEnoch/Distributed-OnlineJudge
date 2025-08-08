package com.doj.controller;

import com.doj.pojo.dto.UserWhitelistDTO;
import com.doj.pojo.dto.WhitelistImportParseDTO;
import com.doj.pojo.vo.WhitelistImportParseVO;
import com.doj.service.WhitelistImportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/8/3 15:19
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminWhitelistImportController {

    private final WhitelistImportService whitelistImportService;
    /**
     * 解析用户
     * @param dto 包含用户名的列表
     * @return users 用户名，昵称和ID
     * @author ThackerayEnoch
     * @since 2025/8/6 17:48
     **/
    @PostMapping("/admin/whitelist/import/parse")
    @PreAuthorize("@Perm.hasPermissionPrefix('whitelist:create')")
    public List<WhitelistImportParseVO> parseWhitelistImport(@Valid @RequestBody WhitelistImportParseDTO dto) {
        return whitelistImportService.parseUsers(dto.getUsernames());
    }
    /**
     * 导入白名单
     * @param dto 白名单DTO列表
     * @return 导入结果
     * @author ThackerayEnoch
     * @since 2025/8/6 17:48
     **/
    @PostMapping("/admin/whitelist/import")
    @PreAuthorize("@Perm.hasPermissionPrefix('whitelist:create')")
    public String importWhitelist(@Valid @RequestBody List<UserWhitelistDTO> dto) {
       return whitelistImportService.importWhitelist(dto);
    }
}
