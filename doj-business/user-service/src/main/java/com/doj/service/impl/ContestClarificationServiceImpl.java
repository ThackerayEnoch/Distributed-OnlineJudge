package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.doj.domain.ContestClarification;
import com.doj.mapper.ContestClarificationMapper;
import com.doj.pojo.dto.ReplyConversationDTO;
import com.doj.pojo.vo.ConversationMessageVO;
import com.doj.service.AdminContestNotificationsService;
import com.doj.service.ContestClarificationService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/12/23 14:45
 */
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class ContestClarificationServiceImpl implements ContestClarificationService {

    private final ContestClarificationMapper contestClarificationMapper;

    @Override
    public List<ConversationMessageVO> getClarificationMessages(Long contestId) {
        Long uid = AuthUtils.getLoginUserId();
        ContestClarification mainClarification = contestClarificationMapper.selectOne(new LambdaQueryWrapper<ContestClarification>()
                .eq(ContestClarification::getContestId, contestId)
                .eq(ContestClarification::getUserId, uid)
                .isNull(ContestClarification::getParentId)
        );
        if (mainClarification != null) {
            List<ContestClarification> clarifications = contestClarificationMapper.selectList(new LambdaQueryWrapper<ContestClarification>()
                    .eq(ContestClarification::getContestId, contestId)
                    .eq(ContestClarification::getParentId, mainClarification.getId())
                    .orderByAsc(ContestClarification::getCreateTime)
            );
            List<ConversationMessageVO> messages = new ArrayList<>(clarifications.stream().map(clarification -> ConversationMessageVO.builder()
                    .id(clarification.getId())
                    .content(clarification.getContent())
                    .isFromAdmin(clarification.getIsFromAdmin())
                    .nickname(clarification.getNickname())
                    .createTime(clarification.getCreateTime().toString())
                    .build()
            ).toList());
            // 添加主消息到最前面
            messages.add(0, ConversationMessageVO.builder()
                    .id(mainClarification.getId())
                    .content(mainClarification.getContent())
                    .isFromAdmin(mainClarification.getIsFromAdmin())
                    .nickname(mainClarification.getNickname())
                    .createTime(mainClarification.getCreateTime().toString())
                    .build());
            // 获取ID 统一更新为已读
            List<Long> idsToUpdate = new ArrayList<>();
            for (ContestClarification clarification : clarifications) {
                if (clarification.getIsFromAdmin() && !clarification.getIsRead()) {
                    idsToUpdate.add(clarification.getId());
                }
            }
            if (!idsToUpdate.isEmpty()) {
                contestClarificationMapper.update(new LambdaUpdateWrapper<ContestClarification>()
                        .in(ContestClarification::getId, idsToUpdate)
                        .eq(ContestClarification::getIsFromAdmin, true)
                        .set(ContestClarification::getIsRead, true));
            }
            return messages;
        }
        return List.of();
    }

    @Override
    public Long replyClarification(ReplyConversationDTO dto) {
        Long uid = AuthUtils.getLoginUserId();
        ContestClarification mainClarification = contestClarificationMapper.selectOne(new LambdaQueryWrapper<ContestClarification>()
                .eq(ContestClarification::getContestId, dto.getContestId())
                .eq(ContestClarification::getUserId, uid)
                .isNull(ContestClarification::getParentId)
                .select(ContestClarification::getId)
        );
        ContestClarification clarification = ContestClarification.builder()
                .contestId(dto.getContestId())
                .userId(uid)
                .content(dto.getContent())
                .isFromAdmin(false)
                .nickname(AuthUtils.getLoginUser().getNickname())
                .createTime(new Date())
                .build();
        if (mainClarification != null) {
            clarification.setParentId(mainClarification.getId());
        }
        int insertResult = contestClarificationMapper.insert(clarification);
        if (insertResult > 0) {
            return clarification.getId();
        }
        return 0L;
    }
}
