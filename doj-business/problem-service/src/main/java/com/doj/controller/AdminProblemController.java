package com.doj.controller;

import com.doj.domain.Problem;
import com.doj.pojo.dto.AdminCreateProblemDTO;
import com.doj.pojo.dto.AdminProblemStatusDTO;
import com.doj.pojo.vo.AdminProblemsVO;
import com.doj.service.AdminProblemService;
import jakarta.validation.Valid;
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
     *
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
     *
     * @return 题目总数量
     * @author ThackerayEnoch
     * @since 2025/2/6 21:38
     **/
    @GetMapping("/admin/problems/count")
    @PreAuthorize("hasAuthority('problem:view:all')")
    public Integer getAdminProblemsCount() {
        return adminProblemService.getAdminProblemsCount();
    }

    /**
     * 更新题目状态
     *
     * @param id     题目ID
     * @param status 题目状态
     * @return 更新成功
     * @author ThackerayEnoch
     * @since 2025/2/7 13:08
     **/
    @PutMapping("/admin/problem/{id}/status")
    @PreAuthorize("hasAuthority('problem:update:all')")
    public String updateProblemStatus(@PathVariable Long id, @RequestBody AdminProblemStatusDTO status) {
        return adminProblemService.updateProblemStatus(id, status.getStatus());
    }

    /**
     * 创建题目
     *
     * @param problem 题目信息
     * @return 创建成功
     * @author ThackerayEnoch
     * @since 2025/2/9 15:00
     **/
    @PostMapping("/admin/problem")
    @PreAuthorize("hasAuthority('problem:create')")
    public String createProblem(@RequestBody @Valid AdminCreateProblemDTO problem) {
        return adminProblemService.createProblem(problem);
    }

    /**
     * 根据题目id获取题目信息
     *
     * @param id 题目ID
     * @return 题目信息
     * @author ThackerayEnoch
     * @since 2025/2/10 12:22
     **/
    @GetMapping("/admin/problem/{id}")
    @PreAuthorize("hasAuthority('problem:view:all')")
    public Problem getProblemById(@PathVariable Long id) {
        return adminProblemService.getProblemById(id);
    }

    /**
     * 获取题目语言列表
     * @param id 题目ID
     * @return 语言列表
     * @author ThackerayEnoch
     * @since 2025/2/10 13:57
     **/
    @GetMapping("/admin/problem/{id}/languages")
    @PreAuthorize("hasAuthority('problem:view:all')")
    public List<Long> getProblemLanguages(@PathVariable Long id) {
        return adminProblemService.getProblemLanguages(id);
    }

    /**
     * 更新题目信息
     *
     * @param id      题目ID
     * @param problem 题目信息
     * @return 更新成功
     * @author ThackerayEnoch
     * @since 2025/2/10 12:24
     **/
    @PutMapping("/admin/problem/{id}")
    @PreAuthorize("hasAuthority('problem:update:all')")
    public String updateProblem(@PathVariable Long id, @RequestBody @Valid AdminCreateProblemDTO problem) {
        return adminProblemService.updateProblem(id, problem);
    }
}
