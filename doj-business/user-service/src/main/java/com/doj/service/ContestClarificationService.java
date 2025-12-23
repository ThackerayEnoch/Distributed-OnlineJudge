package com.doj.service;

import com.doj.pojo.dto.ReplyConversationDTO;
import com.doj.pojo.vo.ConversationMessageVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface ContestClarificationService {
    List<ConversationMessageVO> getClarificationMessages(Long contestId);

    Long replyClarification(ReplyConversationDTO dto);
}
