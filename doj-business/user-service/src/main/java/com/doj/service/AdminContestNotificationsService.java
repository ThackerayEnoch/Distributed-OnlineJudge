package com.doj.service;

import com.doj.pojo.dto.CreateContestNoticeDTO;
import com.doj.pojo.dto.ReplyConversationDTO;
import com.doj.pojo.vo.AdminConversationVO;
import com.doj.pojo.vo.ContestNoticeVO;
import com.doj.pojo.vo.ConversationMessageVO;
import com.doj.pojo.vo.QueryNoticeAndConversationVO;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface AdminContestNotificationsService {
    List<ContestNoticeVO> getContestNotices(Long contestId);

    String createContestNotice(CreateContestNoticeDTO dto);

    List<AdminConversationVO> getAdminConversations(Long contestId);

    List<ConversationMessageVO> getConversationMessages(Long contestId,Long conversationId);

    Long adminReplyConversation(ReplyConversationDTO dto);

    QueryNoticeAndConversationVO queryNoticeAndConversation(Long contestId);
}
