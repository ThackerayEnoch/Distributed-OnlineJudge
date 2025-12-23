package com.doj.controller;

import com.doj.annotation.RequireContestAdminAccess;
import com.doj.pojo.dto.CreateContestNoticeDTO;
import com.doj.pojo.dto.ReplyConversationDTO;
import com.doj.pojo.vo.AdminConversationVO;
import com.doj.pojo.vo.ConversationMessageVO;
import com.doj.service.AdminContestNotificationsService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since  2025/12/22 20:37
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class ContestAdminNotAndClaController {
    private final AdminContestNotificationsService adminContestNotificationsService;
    /**
     * 创建比赛公告
     * @param dto 创建比赛公告DTO
     * @author ThackerayEnoch
     * @since 2025/12/23 13:50
     **/
    @PostMapping("/contest/admin/notice")
    @RequireContestAdminAccess(contestId = "#dto.contestId")
    public String createContestNotice(@Valid @RequestBody CreateContestNoticeDTO dto){
        return adminContestNotificationsService.createContestNotice(dto);
    }
    /**
     * 获取比赛管理员对话列表
     * @param contestId 比赛ID
     * @author ThackerayEnoch
     * @since 2025/12/23 13:50
     **/
    @GetMapping("/contest/admin/conversations")
    @RequireContestAdminAccess(contestId = "#contestId")
    public List<AdminConversationVO> getAdminConversations(@NotNull @RequestParam Long contestId){
        return adminContestNotificationsService.getAdminConversations(contestId);
    }
    /**
     * 获取比赛管理员对话消息列表
     * @param contestId 比赛ID
     * @author ThackerayEnoch
     * @since 2025/12/23 13:50
     **/
    @GetMapping("/contest/admin/conversation/messages")
    @RequireContestAdminAccess(contestId = "#contestId")
    public List<ConversationMessageVO> getConversationMessages(@NotNull @RequestParam Long contestId,@NotNull @RequestParam Long conversationId){
        return adminContestNotificationsService.getConversationMessages(contestId,conversationId);
    }
    /**
     * 管理员回复对话
     * @param dto 回复对话DTO
     * @author ThackerayEnoch
     * @since 2025/12/23 13:51
     **/
    @PostMapping("/contest/admin/conversation/reply")
    @RequireContestAdminAccess(contestId = "#dto.contestId")
    public Long adminReplyConversation(@Valid @RequestBody ReplyConversationDTO dto){
        return adminContestNotificationsService.adminReplyConversation(dto);
    }
}
