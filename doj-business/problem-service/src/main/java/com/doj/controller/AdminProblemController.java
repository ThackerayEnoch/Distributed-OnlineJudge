package com.doj.controller;

import com.doj.annotation.RequireProblemAdminAccess;
import com.doj.domain.Problem;
import com.doj.pojo.dto.AdminCreateProblemDTO;
import com.doj.pojo.dto.UpdateProblemTagsDTO;
import com.doj.pojo.dto.AdminLoadProblemsDTO;
import com.doj.pojo.dto.AdminProblemStatusDTO;
import com.doj.pojo.vo.AdminProblemVO;
import com.doj.pojo.vo.ProblemAndTagVO;
import com.doj.pojo.vo.AdminProblemsVO;
import com.doj.service.AdminProblemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
     * @param data 筛选数据
     * @return 题目列表
     * @author ThackerayEnoch
     * @since 2025/2/6 21:36
     **/
    @GetMapping("/admin/problems")
    @PreAuthorize("hasAuthority('problem:view')")
    public List<AdminProblemsVO> getAdminProblems(@Valid @ModelAttribute AdminLoadProblemsDTO data) {
        return adminProblemService.getAdminProblems(data);
    }

    /**
     * Admin界面获取所有题目数量
     *
     * @return 题目总数量
     * @author ThackerayEnoch
     * @since 2025/2/6 21:38
     **/
    @GetMapping("/admin/problems/count")
    @PreAuthorize("hasAuthority('problem:view')")
    public Integer getAdminProblemsCount(@Valid @ModelAttribute AdminLoadProblemsDTO data) {
        return adminProblemService.getAdminProblemsCount(data);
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
    @PreAuthorize("hasAuthority('problem:update')")
    @RequireProblemAdminAccess(problemId = "#id")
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
    @PreAuthorize("@Perm.hasPermissionPrefix('problem:view')")
    @RequireProblemAdminAccess(problemId = "#id")
    public AdminProblemVO getProblemById(@PathVariable Long id) {
        return adminProblemService.getProblemById(id);
    }

    /**
     * 获取题目语言列表
     *
     * @param id 题目ID
     * @return 语言列表
     * @author ThackerayEnoch
     * @since 2025/2/10 13:57
     **/
    @GetMapping("/admin/problem/{id}/languages")
    @PreAuthorize("@Perm.hasPermissionPrefix('problem:view')")
    @RequireProblemAdminAccess(problemId = "#id")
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
    @PreAuthorize("hasAuthority('problem:update')")
    @RequireProblemAdminAccess(problemId = "#id")
    public String updateProblem(@PathVariable Long id, @RequestBody @Valid AdminCreateProblemDTO problem) {
        return adminProblemService.updateProblem(id, problem);
    }

    /**
     * 上传图片
     *
     * @param files 文件数组
     * @author ThackerayEnoch
     * @since 2025/3/27 18:20
     **/
    @PostMapping("/admin/problem/upload")
    @PreAuthorize("hasAuthority('problem:create')")
    public List<String> uploadImages(@RequestPart("files") MultipartFile[] files) {
        return adminProblemService.uploadImages(files);
    }

    /**
     * 更新题目标签
     * @param dto 标签数据
     * @since 2025/4/11 19:15
     * @author ThackerayEnoch
     */
    @PutMapping("/problems/tags")
    @PreAuthorize("hasAuthority('problem:tag:update')")
    public String updateProblemTags(@RequestBody @Valid UpdateProblemTagsDTO dto) {
        return adminProblemService.updateProblemTags(dto);
    }
    /**
     * 获取所有题目(带标签)
     * @since 2025/4/11 19:15
     * @author ThackerayEnoch
     */
    @GetMapping("/admin/problems/tags")
    @PreAuthorize("hasAuthority('tag:view:all')")
    public List<ProblemAndTagVO> getAdminProblemAndTagVO(
            @RequestParam Integer offset,
            @RequestParam Boolean own,
            @RequestParam Integer auth,
            @RequestParam String content) {
        return adminProblemService.getAdminProblemAndTagVO(offset, own, auth, content);
    }
}
