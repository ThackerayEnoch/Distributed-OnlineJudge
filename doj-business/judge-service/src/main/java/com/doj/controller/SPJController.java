package com.doj.controller;

import com.doj.pojo.dto.CompileDTO;
import com.doj.service.CompileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ThackerayEnoch
 * @since 2025/11/16 17:44
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class SPJController {
    private final CompileService compileService;
    /**
     * 特判和交互程序的编译
     * @author ThackerayEnoch
     * @since 2025/11/16 17:49
     **/
    @PostMapping("/judge/compile")
    @PreAuthorize("@Perm.hasPermissionPrefix('judge:compile')")
    public String compileCode(@Valid @RequestBody CompileDTO compileDTO) {
        return compileService.compileCode(compileDTO);
    }

}
