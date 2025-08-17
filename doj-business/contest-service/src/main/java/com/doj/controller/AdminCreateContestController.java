package com.doj.controller;

import com.doj.annotation.RequireContestAdminAccess;
import com.doj.pojo.dto.AdminContestStatusUpdateDTO;
import com.doj.pojo.dto.CreateContestDTO;
import com.doj.pojo.vo.*;
import com.doj.pojo.vo.Statistics.StatVO;
import com.doj.service.AdminCreateContestService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 管理员创建比赛API
 * @author ThackerayEnoch
 * @since 2025/7/28 10:00
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminCreateContestController {

    private final AdminCreateContestService adminCreateContestService;
        /**
     * 根据学号解析用户nickname
     *
     * @param usernames 学号列表
     * @return 用户信息
     * @author ThackerayEnoch
     * @since 2025/2/15 11:52
     **/
    @PostMapping("/admin/contest/create/parse")
    @PreAuthorize("hasAuthority('contest:create')")
    public List<AdminParseUsers> createContestParseUsers(@RequestBody List<String> usernames) {
        return adminCreateContestService.createContestParseUser(usernames);
    }

    /**
     * 创建作业解析用户组
     *
     * @param type own:自己创建的, all:全部
     * @return 用户组信息
     * @author ThackerayEnoch
     * @since 2025/2/15 11:55
     **/
    @GetMapping("/admin/contest/create/group")
    @PreAuthorize("hasAuthority('contest:create')")
    public List<AdminContestGroupVO> createContestParseUsersGroup(@NotBlank @RequestParam String type) {
        return adminCreateContestService.createContestParseUserGroup(type);
    }

    /**
     * 创建作业
     *
     * @param data 作业信息
     * @return 创建成功
     * @author ThackerayEnoch
     * @since 2025/2/15 14:03
     **/
    @PostMapping("/admin/contest/create")
    @PreAuthorize("hasAuthority('contest:create')")
    public String createContest(@Valid @RequestBody CreateContestDTO data) {
        return adminCreateContestService.createContest(data);
    }

    /**
     * 获取作业详情
     *
     * @param id 作业id
     * @return 作业详情
     * @author ThackerayEnoch
     * @since 2025/2/16 20:42
     **/
    @GetMapping("/admin/contest")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    @RequireContestAdminAccess(contestId = "#id")
    public AdminContestVO getAdminContest(@RequestParam Long id) {
        return adminCreateContestService.getAdminContest(id);
    }

    /**
     * 更新作业
     *
     * @param data 作业信息
     * @return 更新成功
     * @author ThackerayEnoch
     * @since 2025/2/16 20:43
     **/
    @PutMapping("/admin/contest")
    @PreAuthorize("hasAuthority('contest:update')")
    @RequireContestAdminAccess(contestId = "#data.id")
    public String updateAdminContest(@Valid @RequestBody CreateContestDTO data) {
        return adminCreateContestService.updateAdminContest(data);
    }

    /**
     * 分页获取所有可选择题目
     *
     * @param offset 分页偏移量
     * @author ThackerayEnoch
     * @since 2025/2/17 17:02
     **/
    @GetMapping("/admin/contest/all-problems")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    public List<AdminAllProblemVO> getAdminContestProblems(@RequestParam Integer offset, @RequestParam String type, @RequestParam String content, @RequestParam(required = false,name="tagIds") List<Long> tagIds) {
        return adminCreateContestService.getAdminContestAllProblems(offset, type, content, tagIds);
    }

    /**
     * 获取所有可选择题目数量
     *
     * @author ThackerayEnoch
     * @since 2025/2/17 17:03
     **/
    @GetMapping("/admin/contest/problems/count")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    public Integer getAdminContestProblemsCount(@RequestParam String type, @RequestParam String content,@RequestParam(required = false,name="tagIds") List<Long> tagIds) {
        return adminCreateContestService.getAdminContestProblemsCount(type, content, tagIds);
    }

    /**
     * 获取作业里所有设置的题目
     *
     * @author ThackerayEnoch
     * @since 2025/2/17 17:03
     **/
    @GetMapping("/admin/contest/problems")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    @RequireContestAdminAccess(contestId = "#id")
    public List<AdminProblemVO> getAdminContestProblems(@RequestParam Long id) {
        return adminCreateContestService.getAdminContestProblems(id);
    }
    /**
     * 获取作业统计信息
     * @param cid 作业id
     * @author ThackerayEnoch
     * @since 2025/2/26 13:52
     **/
    @GetMapping("/admin/contest/statistics")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    @RequireContestAdminAccess(contestId = "#cid")
    public StatVO getContestStatistics(@RequestParam Long cid) {
        return adminCreateContestService.getContestStatistics(cid);
    }
    /**
     * 更新作业状态
     * @param data 数据
     * @author ThackerayEnoch
     * @since 2025/2/26 13:52
     **/
    @PutMapping("/admin/contest/status")
    @PreAuthorize("hasAuthority('contest:update')")
    @RequireContestAdminAccess(contestId = "#data.id")
    public String updateContestStatus(@Valid @RequestBody AdminContestStatusUpdateDTO data) {
        return adminCreateContestService.updateContestStatus(data);
    }
    /**
     * 添加图片
     * @param files 图片文件
     * @author ThackerayEnoch
     * @since 2025/3/27 18:29
     **/
    @PostMapping("/admin/contest/upload")
    @PreAuthorize("hasAuthority('contest:create')")
    public List<String> uploadImages(@RequestPart("files") MultipartFile[] files){
        return adminCreateContestService.uploadImages(files);
    }
    /**
     * 搜索协助用户
     * @author ThackerayEnoch
     * @since 2025/4/12 13:06
     **/
    @GetMapping("/admin/contest/collaborators")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    public List<AdminParseUsers> getAdminContestCollaborators(@RequestParam String content) {
        return adminCreateContestService.getAdminContestCollaborators(content);
    }
}
