package com.doj.controller;

import com.doj.pojo.vo.AdminProblemsVO;
import com.doj.service.AdminProblemService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin里的题目管理部分Controller
 *
 * @author ThackerayEnoch
 * @since 2025/2/6 21:29
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminProblemController {
    private final AdminProblemService adminProblemService;
    /**
     * Admin界面获取所有题目
     * @param offset DataTable分页的偏移量
     * @return 题目列表
     * @author ThackerayEnoch
     * @since 2025/2/6 21:36
     **/
    @GetMapping("/admin/problems")
    @PreAuthorize("hasAuthority('problem:view:all')")
    public List<AdminProblemsVO> getAdminProblems(@RequestParam @NotNull @Min(0) Integer offset) {
        return adminProblemService.getAdminProblems(offset);
    }
    /**
     * Admin界面获取所有题目数量
     * @return 题目总数量
     * @author ThackerayEnoch
     * @since 2025/2/6 21:38
     **/
    @GetMapping("/admin/problems/count")
    @PreAuthorize("hasAuthority('problem:view:all')")
    public Integer getAdminProblemsCount() {
        return adminProblemService.getAdminProblemsCount();
    }
}
