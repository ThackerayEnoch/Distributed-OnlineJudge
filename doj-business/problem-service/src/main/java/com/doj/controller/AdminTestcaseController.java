package com.doj.controller;

import com.doj.annotation.RequireProblemAdminAccess;
import com.doj.domain.ProblemCase;
import com.doj.exception.APIException;
import com.doj.pojo.dto.AdminCreateAndUpdateTestcaseDTO;
import com.doj.pojo.dto.AdminTestcaseRenameDTO;
import com.doj.pojo.vo.AdminTestCaseInfoVO;
import com.doj.service.AdminTestCaseService;
import com.sun.istack.NotNull;
import jakarta.validation.Valid;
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
    /**
     * 获取题目测试点
     * @param pid 题目id
     * @return 题目的测试点
     * @author ThackerayEnoch
     * @since 2025/2/12 20:29
     **/
    @GetMapping("/admin/testcases/{pid}")
    @PreAuthorize("@Perm.hasPermissionPrefix('problem:view')")
    @RequireProblemAdminAccess(problemId = "#pid")
    public List<ProblemCase> getTestcases(@PathVariable Long pid) {
        return adminTestCaseService.getTestcases(pid);
    }
    /**
     * 获取测试点详情
     * @param tid 测试点id
     * @return 测试点详情
     * @author ThackerayEnoch
     * @since 2025/2/12 20:29
     **/
    @GetMapping("/admin/testcase/{tid}")
    @PreAuthorize("@Perm.hasPermissionPrefix('problem:view')")
    public AdminTestCaseInfoVO getTestcaseById(@PathVariable Long tid) {
        return adminTestCaseService.getTestcaseById(tid);
    }
    /**
     * 上传测试点
     * @param id 题目id
     * @param type 测试点上传类型(normal,zip)
     * @return 上传成功
     * @exception APIException 各种IO异常以及文件校验异常
     * @author ThackerayEnoch
     * @since 2025/2/12 20:30
     **/
    @PostMapping("/admin/testcase/upload")
    @PreAuthorize("hasAuthority('problem:testcase:create')")
    @RequireProblemAdminAccess(problemId = "#id")
    public String uploadMultipleFiles(@RequestParam("id") @NotNull Long id , @NotEmpty @RequestParam("type") String type , @RequestPart("files") MultipartFile[] files) {
        return adminTestCaseService.uploadTestcase(id, type, files);
    }
    /**
     * 更新测试点
     * @param tid 测试点id
     * @param data 测试点数据
     * @return 更新成功
     * @author ThackerayEnoch
     * @since 2025/2/12 20:53
     **/
    @PutMapping("/admin/testcase/{tid}")
    @PreAuthorize("hasAuthority('problem:testcase:update')")
    @RequireProblemAdminAccess(problemId = "#data.pid")
    public String updateTestcase(@PathVariable @NotNull Long tid, @RequestBody @Valid AdminCreateAndUpdateTestcaseDTO data) {
        return adminTestCaseService.updateTestcase(tid, data);
    }
    /**
     * 创建测试点
     * @param data 测试点数据
     * @return 创建成功
     * @since 2025/2/12 20:53
     * @author ThackerayEnoch
     * */
    @PostMapping("/admin/testcase")
    @PreAuthorize("hasAuthority('problem:testcase:create')")
    @RequireProblemAdminAccess(problemId = "#data.pid")
    public String createTestcase(@RequestBody @Valid AdminCreateAndUpdateTestcaseDTO data) {
        return adminTestCaseService.createTestcase(data);
    }
    /**
     * 删除测试点
     * @param ids 测试点id
     * @return 删除成功
     * @since 2025/2/12 20:54
     * @author ThackerayEnoch
     * */
    @DeleteMapping("/admin/testcase/{ids}")
    @PreAuthorize("hasAuthority('problem:testcase:delete')")
    public String deleteTestcase(@PathVariable String ids) {
        return adminTestCaseService.deleteTestcase(ids);
    }

    /**
     * 测试点重命名
     * @param data 测试点信息
     * @author ThackerayEnoch
     * @since 2025/2/25 16:22
     **/
    @PutMapping("/admin/testcase/rename")
    @PreAuthorize("hasAuthority('problem:testcase:update')")
    @RequireProblemAdminAccess(problemId = "#data.id")
    public String renameTestcase(@Valid @RequestBody AdminTestcaseRenameDTO data) {
        return adminTestCaseService.renameTestcase(data);
    }
}
