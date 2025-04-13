package com.doj.controller;

import com.doj.pojo.dto.AdminAddContestProblems;
import com.doj.pojo.dto.AdminContestStatusUpdateDTO;
import com.doj.pojo.dto.AdminUpdateContestProblemDTO;
import com.doj.pojo.dto.CreateHomeworkDTO;
import com.doj.pojo.vo.*;
import com.doj.pojo.vo.Statistics.StatVO;
import com.doj.service.AdminHomeworkService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 管理员作业API
 *
 * @author ThackerayEnoch
 * @since 2025/2/13 19:55
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminHomeworkController {

    private final AdminHomeworkService adminHomeworkService;

    /**
     * 获取管理员作业列表
     *
     * @param offset 分页偏移量
     * @param type   own:自己创建的, all:全部
     * @return 作业列表
     * @author ThackerayEnoch
     * @since 2025/2/13 20:19
     **/
    @GetMapping("/admin/homeworks")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    public List<AdminHomeworksVO> getAdminHomeworks(@NotNull @RequestParam Integer offset, @NotEmpty @RequestParam String type,
                                                    @RequestParam String searchContent) {
        return adminHomeworkService.getAdminHomeworks(offset, type,searchContent);
    }

    /**
     * 获取管理员总作业数量
     *
     * @param type own:自己创建的, all:全部
     * @return 作业总数量
     * @author ThackerayEnoch
     * @since 2025/2/15 11:52
     **/
    @GetMapping("/admin/homeworks/count")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    public Integer getAdminHomeworksCount(@NotEmpty @RequestParam String type,@RequestParam String searchContent) {
        return adminHomeworkService.getAdminHomeworksCount(type,searchContent);
    }

    /**
     * 根据学号解析用户nickname
     *
     * @param usernames 学号列表
     * @return 用户信息
     * @author ThackerayEnoch
     * @since 2025/2/15 11:52
     **/
    @PostMapping("/admin/homework/create/parse")
    @PreAuthorize("hasAuthority('contest:create')")
    public List<AdminParseUsers> createHomeworkParseUsers(@RequestBody List<String> usernames) {
        return adminHomeworkService.createHomeworkParseUser(usernames);
    }

    /**
     * 创建作业解析用户组
     *
     * @param type own:自己创建的, all:全部
     * @return 用户组信息
     * @author ThackerayEnoch
     * @since 2025/2/15 11:55
     **/
    @GetMapping("/admin/homework/create/group")
    @PreAuthorize("hasAuthority('contest:create')")
    public List<AdminHomeworkGroupVO> createHomeworkParseUsersGroup(@RequestParam String type) {
        return adminHomeworkService.createHomeworkParseUserGroup(type);
    }

    /**
     * 创建作业
     *
     * @param data 作业信息
     * @return 创建成功
     * @author ThackerayEnoch
     * @since 2025/2/15 14:03
     **/
    @PostMapping("/admin/homework/create")
    @PreAuthorize("hasAuthority('contest:create')")
    public String createHomework(@Valid @RequestBody CreateHomeworkDTO data) {
        return adminHomeworkService.createHomework(data);
    }

    /**
     * 获取作业详情
     *
     * @param id 作业id
     * @return 作业详情
     * @author ThackerayEnoch
     * @since 2025/2/16 20:42
     **/
    @GetMapping("/admin/homework")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    public AdminHomeworkVO getAdminHomework(@RequestParam Long id) {
        return adminHomeworkService.getAdminHomework(id);
    }

    /**
     * 更新作业
     *
     * @param data 作业信息
     * @return 更新成功
     * @author ThackerayEnoch
     * @since 2025/2/16 20:43
     **/
    @PutMapping("/admin/homework")
    @PreAuthorize("hasAuthority('contest:update')")
    public String updateAdminHomework(@Valid @RequestBody CreateHomeworkDTO data) {
        return adminHomeworkService.updateAdminHomework(data);
    }

    /**
     * 分页获取所有可选择题目
     *
     * @param offset 分页偏移量
     * @author ThackerayEnoch
     * @since 2025/2/17 17:02
     **/
    @GetMapping("/admin/homework/all-problems")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    public List<AdminAllProblemVO> getAdminHomeworkProblems(@RequestParam Integer offset, @RequestParam String type, @RequestParam String content,@RequestParam(required = false,name="tagIds") List<Long> tagIds) {
        return adminHomeworkService.getAdminHomeworkAllProblems(offset, type, content,tagIds);
    }

    /**
     * 获取所有可选择题目数量
     *
     * @author ThackerayEnoch
     * @since 2025/2/17 17:03
     **/
    @GetMapping("/admin/homework/problems/count")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    public Integer getAdminHomeworkProblemsCount(@RequestParam String type, @RequestParam String content,@RequestParam(required = false,name="tagIds") List<Long> tagIds) {
        return adminHomeworkService.getAdminHomeworkProblemsCount(type, content,tagIds);
    }

    /**
     * 获取作业里所有设置的题目
     *
     * @author ThackerayEnoch
     * @since 2025/2/17 17:03
     **/
    @GetMapping("/admin/homework/problems")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    public List<AdminProblemVO> getAdminHomeworkProblems(@RequestParam Long id) {
        return adminHomeworkService.getAdminHomeworkProblems(id);
    }
    /**
     * 获取作业统计信息
     * @param cid 作业id
     * @author ThackerayEnoch
     * @since 2025/2/26 13:52
     **/
    @GetMapping("/admin/homework/statistics")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    public StatVO getHomeworkStatistics(@RequestParam Long cid) {
        return adminHomeworkService.getHomeworkStatistics(cid);
    }
    /**
     * 更新作业状态
     * @param data 数据
     * @author ThackerayEnoch
     * @since 2025/2/26 13:52
     **/
    @PutMapping("/admin/homework/status")
    @PreAuthorize("hasAuthority('contest:update')")
    public String updateHomeworkStatus(@Valid @RequestBody AdminContestStatusUpdateDTO data) {
        return adminHomeworkService.updateHomeworkStatus(data);
    }
    /**
     * 添加图片
     * @param files 图片文件
     * @author ThackerayEnoch
     * @since 2025/3/27 18:29
     **/
    @PostMapping("/admin/homework/upload")
    @PreAuthorize("hasAuthority('contest:create')")
    public List<String> uploadImages(@RequestPart("files") MultipartFile[] files){
        return adminHomeworkService.uploadImages(files);
    }
    /**
     * 搜索协助用户
     * @author ThackerayEnoch
     * @since 2025/4/12 13:06
     **/
    @GetMapping("/admin/homework/collaborators")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    public List<AdminParseUsers> getAdminHomeworkCollaborators(@RequestParam String content) {
        return adminHomeworkService.getAdminHomeworkCollaborators(content);
    }
}
