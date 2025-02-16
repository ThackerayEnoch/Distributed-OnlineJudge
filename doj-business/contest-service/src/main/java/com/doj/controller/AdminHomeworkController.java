package com.doj.controller;

import com.doj.domain.Contest;
import com.doj.pojo.dto.CreateHomeworkDTO;
import com.doj.pojo.vo.AdminHomeworkGroupVO;
import com.doj.pojo.vo.AdminHomeworkVO;
import com.doj.pojo.vo.AdminHomeworksVO;
import com.doj.pojo.vo.AdminParseUsers;
import com.doj.service.AdminHomeworkService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员作业API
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
     * @param offset 分页偏移量
     * @param type own:自己创建的, all:全部
     * @return 作业列表
     * @author ThackerayEnoch
     * @since 2025/2/13 20:19
     **/
    @GetMapping("/admin/homeworks")
    public List<AdminHomeworksVO> getAdminHomeworks(@NotNull @RequestParam Integer offset, @NotEmpty @RequestParam String type) {
        return adminHomeworkService.getAdminHomeworks(offset,type);
    }
    /**
     * 获取管理员总作业数量
     * @param type own:自己创建的, all:全部
     * @return 作业总数量
     * @author ThackerayEnoch
     * @since 2025/2/15 11:52
     **/
    @GetMapping("/admin/homeworks/count")
    public Integer getAdminHomeworksCount(@NotEmpty @RequestParam String type) {
        return adminHomeworkService.getAdminHomeworksCount(type);
    }
    /**
     * 根据学号解析用户nickname
     * @param usernames 学号列表
     * @return 用户信息
     * @author ThackerayEnoch
     * @since 2025/2/15 11:52
     **/
    @PostMapping("/admin/homework/create/parse")
    public List<AdminParseUsers> createHomeworkParseUsers(@RequestBody List<String> usernames) {
       return adminHomeworkService.createHomeworkParseUser(usernames);
    }
    /**
     * 创建作业解析用户组
     * @param type own:自己创建的, all:全部
     * @return 用户组信息
     * @author ThackerayEnoch
     * @since 2025/2/15 11:55
     **/
    @GetMapping("/admin/homework/create/group")
    public List<AdminHomeworkGroupVO> createHomeworkParseUsersGroup(@RequestParam String type) {
        return adminHomeworkService.createHomeworkParseUserGroup(type);
    }
    /**
     * 创建作业
     * @param data  作业信息
     * @return 创建成功
     * @author ThackerayEnoch
     * @since 2025/2/15 14:03
     **/
    @PostMapping("/admin/homework/create")
    public String createHomework(@Valid @RequestBody CreateHomeworkDTO data) {
        return adminHomeworkService.createHomework(data);
    }
    /**
     * 获取作业详情
     * @param id 作业id
     * @return 作业详情
     * @author ThackerayEnoch
     * @since 2025/2/16 20:42
     **/
    @GetMapping("/admin/homework")
    public AdminHomeworkVO getAdminHomework(@RequestParam Long id) {
        return adminHomeworkService.getAdminHomework(id);
    }
    /**
     * 更新作业
     * @param data 作业信息
     * @return 更新成功
     * @author ThackerayEnoch
     * @since 2025/2/16 20:43
     **/
    @PutMapping("/admin/homework")
    public String updateAdminHomework(@Valid @RequestBody CreateHomeworkDTO data) {
        return adminHomeworkService.updateAdminHomework(data);
    }
}
