package com.doj.controller;

import com.doj.domain.ProblemCase;
import com.doj.pojo.vo.AdminTestCaseInfoVO;
import com.doj.service.AdminTestCaseService;
import com.sun.istack.NotNull;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 题目测试点控制器
 * @author ThackerayEnoch
 * @since 2025/2/10 19:00
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminTestcaseController {

    private final AdminTestCaseService adminTestCaseService;

    @GetMapping("/admin/testcases/{pid}")
    @PreAuthorize("hasAuthority('problem:view:all')")
    public List<ProblemCase> getTestcases(@PathVariable Long pid) {
        return adminTestCaseService.getTestcases(pid);
    }

    @GetMapping("/admin/testcase/{tid}")
    @PreAuthorize("hasAuthority('problem:view:all')")
    public AdminTestCaseInfoVO getTestcaseById(@PathVariable Long tid) {
        return adminTestCaseService.getTestcaseById(tid);
    }
    @PostMapping("/admin/testcase/upload")
    @PreAuthorize("hasAuthority('problem:update:all')")
    public String uploadMultipleFiles(@RequestParam("id") @NotNull Long id , @NotEmpty @RequestParam("type") String type , @RequestPart("files") MultipartFile[] files) {
        return adminTestCaseService.uploadTestcase(id, type, files);
    }
}
