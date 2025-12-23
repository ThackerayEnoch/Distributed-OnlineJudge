package com.doj.controller;

import com.doj.annotation.RequireContestAccess;
import com.doj.annotation.RequireContestAdminAccess;
import com.doj.pojo.dto.ReplyConversationDTO;
import com.doj.pojo.vo.ContestNoticeVO;
import com.doj.pojo.vo.ConversationMessageVO;
import com.doj.service.ContestClarificationService;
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
public class ContestClarificationController {

    private final ContestClarificationService contestClarificationService;
    /**
     * 获取比赛消息
     * @param contestId 比赛ID
     * @author ThackerayEnoch
     * @since 2025/12/23 14:40
     **/
    @GetMapping("/contest/clarifications")
    @RequireContestAccess(contestId = "#contestId")
    List<ConversationMessageVO> getClarificationMessages(@NotNull @RequestParam Long contestId){
        return contestClarificationService.getClarificationMessages(contestId);
    }
    /**
     * 回复比赛消息
     * @param dto 回复对话DTO
     * @author ThackerayEnoch
     * @since 2025/12/23 14:40
     **/
    @PostMapping("/contest/clarification/reply")
    @RequireContestAccess(contestId = "#dto.contestId")
    Long replyClarification(@Valid @RequestBody ReplyConversationDTO dto){
        return contestClarificationService.replyClarification(dto);
    }
}
