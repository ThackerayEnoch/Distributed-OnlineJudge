package com.doj.controller;

import com.doj.pojo.vo.AdminContestsVO;
import com.doj.service.AdminContestListService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理员比赛列表API
 * @author ThackerayEnoch
 * @since 2025/7/28 10:03
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminContestListController {

    private final AdminContestListService adminContestListService;
        /**
     * 获取管理员作业列表
     *
     * @param offset 分页偏移量
     * @param type   own:自己创建的, all:全部
     * @return 作业列表
     * @author ThackerayEnoch
     * @since 2025/2/13 20:19
     **/
    @GetMapping("/admin/contests")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    public List<AdminContestsVO> getAdminContestList(@NotNull @RequestParam Integer offset, @NotBlank @RequestParam String type,
                                                     @RequestParam String searchContent) {
        return adminContestListService.getAdminContests(offset, type,searchContent);
    }
        /**
     * 获取管理员总作业数量
     *
     * @param type own:自己创建的, all:全部
     * @return 作业总数量
     * @author ThackerayEnoch
     * @since 2025/2/15 11:52
     **/
    @GetMapping("/admin/contests/count")
    @PreAuthorize("@Perm.hasPermissionPrefix('contest:view')")
    public Integer getAdminHomeworksCount(@NotBlank @RequestParam String type,@RequestParam String searchContent) {
        return adminContestListService.getAdminContestsCount(type,searchContent);
    }
}
