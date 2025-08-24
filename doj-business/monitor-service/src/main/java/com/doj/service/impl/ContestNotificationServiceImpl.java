package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.domain.*;
import com.doj.mapper.*;
import com.doj.model.BatchNotification;
import com.doj.pojo.bo.ContestEndBO;
import com.doj.pojo.bo.ContestUserBO;
import com.doj.pojo.bo.ContestUserUnresolvedBO;
import com.doj.service.ContestNotificationService;
import com.doj.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/24 18:54
 */
@Service
@RequiredArgsConstructor
public class ContestNotificationServiceImpl implements ContestNotificationService {
    private final ContestMapper contestMapper;
    private final ContestUserMapper contestUserMapper;
    private final ContestGroupMapper contestGroupMapper;
    private final GroupUserMapper groupUserMapper;
    private final ContestProblemMapper contestProblemMapper;
    private final ContestRecordMapper contestRecordMapper;
    private final MessageService messageService;

    @Override
    public void sendContestEndNotification() {
        List<ContestEndBO> contests = contestMapper.loadComingToEndContests();
        List<ContestUserUnresolvedBO> finalResult = new ArrayList<>();
        for (ContestEndBO contestEndBO : contests) {
            //准备题目id
            List<Long> problemIds = contestProblemMapper.selectList(new LambdaQueryWrapper<ContestProblem>()
                    .eq(ContestProblem::getContestId, contestEndBO.getId())
                    .select(ContestProblem::getProblemId)).stream().map(ContestProblem::getProblemId).toList();
            //准备用户id
            List<Long> ids = contestUserMapper.selectList(new LambdaQueryWrapper<ContestUser>()
                    .in(ContestUser::getContestId, contestEndBO.getId())
                    .select(ContestUser::getUserId)).stream().map(ContestUser::getUserId).toList();
            List<Long> groupIds = contestGroupMapper.selectList(new LambdaQueryWrapper<ContestGroup>()
                    .eq(ContestGroup::getContestId, contestEndBO.getId())
                    .select(ContestGroup::getGroupId)).stream().map(ContestGroup::getGroupId).toList();
            List<Long> userInGroup = groupUserMapper.selectList(new LambdaQueryWrapper<GroupUser>()
                    .in(GroupUser::getGroupId, groupIds)
                    .select(GroupUser::getUserId)).stream().map(GroupUser::getUserId).toList();
            List<Long> mergedUnique = new ArrayList<>(new LinkedHashSet<>(Stream.concat(ids.stream(), userInGroup.stream())
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList())));
            // 确认用户做题情况
            for (Long id : mergedUnique) {
                int solvedCount = contestRecordMapper.selectList(new LambdaQueryWrapper<ContestRecord>()
                        .eq(ContestRecord::getContestId, contestEndBO.getId())
                        .eq(ContestRecord::getUserId, id)
                        .eq(ContestRecord::getStatus, 1)
                        .in(ContestRecord::getProblemId, problemIds)
                        .select(ContestRecord::getProblemId)).stream().map(ContestRecord::getProblemId).collect(Collectors.toSet()).size();
                if (problemIds.size() - solvedCount == 0) {
                    continue;
                }
                ContestUserUnresolvedBO unresolved = ContestUserUnresolvedBO
                        .builder()
                        .userId(id)
                        .contestTitle(contestEndBO.getTitle())
                        .endTime(contestEndBO.getEndTime())
                        .unresolvedCount(problemIds.size() - solvedCount)
                        .build();
                finalResult.add(unresolved);
            }
        }
        // 批量发送通知
        List<BatchNotification> batchNotifications = new ArrayList<>();
        for (ContestUserUnresolvedBO unresolved : finalResult) {
            String subject = "比赛即将结束通知";
            Date end = unresolved.getEndTime();
            LocalDateTime ldt = LocalDateTime.ofInstant(end.toInstant(), ZoneId.systemDefault());
            String formatted = ldt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            String content = String.format("比赛《%s》将于 %s 结束，你还有 %s 道未完成题目。",
                    unresolved.getContestTitle(),
                    formatted,
                    Objects.toString(unresolved.getUnresolvedCount(), "0"));

            BatchNotification batchNotification = BatchNotification.builder()
                    .subject(subject)
                    .content(content)
                    .receiver(unresolved.getUserId())
                    .build();
            batchNotifications.add(batchNotification);
        }
        messageService.batchSendNotification(batchNotifications);
    }
}
