package com.doj.controller;

import com.doj.annotation.RequireContestPreview;
import com.doj.pojo.vo.ContestNoticeVO;
import com.doj.pojo.vo.QueryNoticeAndConversationVO;
import com.doj.service.AdminContestNotificationsService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/12/22 20:36
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class ContestNotificationsController {

    private  final AdminContestNotificationsService adminContestNotificationsService;
    /**
     * 获取比赛公告
     * @param  contestId 比赛ID
     * @author ThackerayEnoch
     * @since 2025/12/23 19:34
     **/
    @GetMapping("/contest/notices")
    @RequireContestPreview(contestId = "#contestId")
    public List<ContestNoticeVO> getContestNotices(@NotNull @RequestParam Long contestId){
        return adminContestNotificationsService.getContestNotices(contestId);
    }
    /**
     * 查询比赛公告和对话
     * @param contestId 比赛ID
     * @author ThackerayEnoch
     * @since 2025/12/23 19:34
     **/
    @GetMapping("/contest/notice-and-conversations")
    @RequireContestPreview(contestId = "#contestId")
    public QueryNoticeAndConversationVO queryNoticeAndConversation(@NotNull @RequestParam Long contestId){
        return adminContestNotificationsService.queryNoticeAndConversation(contestId);
    }
}
