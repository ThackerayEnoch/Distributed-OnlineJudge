package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.*;
import com.doj.domain.*;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.*;
import com.doj.pojo.bo.AdminContestProblemBO;
import com.doj.pojo.bo.AdminContestProblemStatusBO;
import com.doj.pojo.bo.AdminContestUserInfoBO;
import com.doj.pojo.bo.ContestUserInfoBO;
import com.doj.pojo.dao.ContestLanguageMapperService;
import com.doj.pojo.dao.ContestProblemMapperService;
import com.doj.pojo.dao.ContestUsersMapperService;
import com.doj.pojo.dto.AdminContestStatusUpdateDTO;
import com.doj.pojo.dto.AdminProblemDisplay;
import com.doj.pojo.dto.CreateContestDTO;
import com.doj.pojo.vo.*;
import com.doj.pojo.vo.Statistics.*;
import com.doj.service.AdminCreateContestService;
import com.doj.service.OperationLogService;
import com.doj.service.manager.BaseRedisCacheManager;
import com.doj.service.manager.ContestRedisCacheManager;
import com.doj.util.AuthUtils;
import com.doj.util.FileUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * * 管理员创建比赛的Service实现类
 *
 * @author ThackerayEnoch
 * @since 2025/7/28 10:23
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AdminCreateContestServiceImpl implements AdminCreateContestService {

    private final ContestMapper contestMapper;
    private final UserInfoMapper userInfoMapper;
    private final GroupMapper groupMapper;
    private final ContestLanguageMapperService contestLanguageMapperService;
    private final ContestUsersMapperService contestUsersMapperService;
    private final ContestUserMapper contestUserMapper;
    private final ContestProblemMapper contestProblemMapper;
    private final ContestProblemMapperService contestProblemMapperService;
    private final ContestRecordMapper contestRecordMapper;
    private final GroupUserMapper groupUserMapper;
    private final ContestGroupMapper contestGroupMapper;
    private final ContestCollaboratorMapper contestCollaboratorMapper;
    private final ContestRedisCacheManager redisCacheManager;
    private final OperationLogService operationLogService;
    private final UserRoleMapper userRoleMapper;

    @Override
    public List<AdminParseUsers> createContestParseUser(List<String> usernames) {
        List<UserInfo> users = userInfoMapper.selectList(new LambdaQueryWrapper<>(UserInfo.class)
                .in(UserInfo::getUsername, usernames)
                .select(UserInfo::getId, UserInfo::getUsername, UserInfo::getNickname));
        if (users != null) {
            List<AdminParseUsers> result = new ArrayList<>();
            for (UserInfo user : users) {
                AdminParseUsers adminParseUsers = AdminParseUsers.builder()
                        .id(user.getId())
                        .studentId(user.getUsername())
                        .nickname(user.getNickname())
                        .build();
                result.add(adminParseUsers);
            }
            return result;
        }
        return List.of();
    }

    @Override
    public List<AdminContestGroupVO> createContestParseUserGroup(String type) {
        Long uid = AuthUtils.getLoginUserId();
        if (!"own".equals(type) && !"all".equals(type)) {
            throw new APIException(ContestStatusEnum.TYPE_NOT_SUPPORT);
        }
        return groupMapper.getGroup(type, uid);
    }

    @Override
    public String createContest(CreateContestDTO data) {
        Long uid = AuthUtils.getLoginUserId();
        Contest homework = Contest.builder()
                .title(data.getTitle())
                .description(data.getDescription())
                .auth(data.getAuth())
                .source(0)
                .contestType(ContestConstants.CONTEST_TYPE_HOMEWORK)
                .password(data.getPassword().trim())
                .visible(data.getVisible())
                .duplicateCheck(data.getDuplicateCheck())
                .isHideAdminUser(data.getIsHideAdminUser())
                .uid(uid)
                .type(data.getType())
                .startTime(new Date(data.getStartTime()))
                .endTime(new Date(data.getEndTime()))
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        if (data.getStartTime() > data.getEndTime()) {
            throw new APIException(ContestStatusEnum.DATE_FORMAT_ERROR, "开始时间不能大于结束时间");
        }
        if (ObjectUtils.isEmpty(data.getProblems())) {
            throw new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, "请至少添加一道题目");
        }
        if (ObjectUtils.isEmpty(data.getLanguages())) {
            throw new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, "请至少添加一种语言");
        }
        try {
            contestMapper.insert(homework);
        } catch (DuplicateKeyException e) {
            throw new APIException(ContestStatusEnum.TITLE_REPEAT, "作业标题重复");
        }
        // 保存用户组
        List<ContestGroup> groups = new ArrayList<>();
        if (data.getGroupIds() != null && !data.getGroupIds().isEmpty()) {
            List<Long> ids = groupMapper.selectList(new LambdaQueryWrapper<Group>()
                            .in(Group::getId, data.getGroupIds())
                            .select(Group::getId)).stream()
                    .map(Group::getId)
                    .toList();
            for (Long id : ids) {
                ContestGroup group = ContestGroup.builder()
                        .contestId(homework.getId())
                        .groupId(id)
                        .createTime(new Date())
                        .build();
                groups.add(group);
            }
        }
        // 保存语言。
        List<ContestLanguage> languages = new ArrayList<>();
        for (Long language : data.getLanguages()) {
            ContestLanguage contestLanguage = ContestLanguage.builder()
                    .contestId(homework.getId())
                    .languageId(language)
                    .createTime(new Date())
                    .updateTime(new Date())
                    .build();
            languages.add(contestLanguage);
        }
        // 保存题目
        List<ContestProblem> problems = new ArrayList<>();
        for (AdminProblemDisplay problem : data.getProblems()) {
            ContestProblem contestProblem = ContestProblem.builder()
                    .contestId(homework.getId())
                    .problemId(problem.getProblemId())
                    .displayId(problem.getDisplayId())
                    .createTime(new Date())
                    .updateTime(new Date())
                    .build();
            problems.add(contestProblem);
        }
        // 保存用户
        List<ContestUser> users = new ArrayList<>();
        if (data.getUsers() != null) {
            List<String> validUsers = data.getUsers().stream()
                    .filter(username -> username != null && !username.trim().isEmpty())
                    .toList();
            if (!validUsers.isEmpty()) {
                List<UserInfo> userInfoList = userInfoMapper.selectList(new LambdaQueryWrapper<>(UserInfo.class)
                        .in(UserInfo::getUsername, validUsers)
                        .select(UserInfo::getId));
                for (UserInfo user : userInfoList) {
                    ContestUser contestUser = ContestUser.builder()
                            .contestId(homework.getId())
                            .userId(user.getId())
                            .createTime(new Date())
                            .updateTime(new Date())
                            .build();
                    users.add(contestUser);
                }
            }
        }
        // 保存合作者
        List<ContestCollaborator> contestCollaborators = new ArrayList<>();
        if (data.getCollaborators() != null && !data.getCollaborators().isEmpty()) {
            for (Long collaboratorId : data.getCollaborators()) {
                ContestCollaborator contestCollaborator = ContestCollaborator.builder()
                        .contestId(homework.getId())
                        .userId(collaboratorId)
                        .createTime(new Date())
                        .build();
                contestCollaborators.add(contestCollaborator);
            }
        }
        try {
            List<CompletableFuture<Void>> tasks = new ArrayList<>();
            if (!groups.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestGroupMapper.batchInsert(groups)));
            }
            if (!languages.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestLanguageMapperService.saveBatch(languages)));
            }
            if (!problems.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestProblemMapperService.saveBatch(problems)));
            }
            if (!users.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestUsersMapperService.saveBatch(users)));
            }
            if (!contestCollaborators.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestCollaboratorMapper.batchInsert(contestCollaborators)));
                List<Long> collaboratorIds = contestCollaborators.stream()
                        .map(ContestCollaborator::getUserId)
                        .toList();
                tasks.add(CompletableFuture.runAsync(() -> collaboratorInit(collaboratorIds)));
            }
            // **等待所有异步任务完成**
            CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0])).join();
        } catch (Exception e) {
            throw new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, e.getMessage());
        }
        redisCacheManager.clearAllSearchContestCache();
        String content = AuthUtils.getLoginUser().getNickname() + " 创建了作业：" + homework.getId();
        operationLogService.simpleRecordOperation(OperationType.CREATE, "创建作业", homework.getId(), "CONTEST", new Date(), content);
        return "创建成功";
    }

    @Override
    public AdminContestVO getAdminContest(Long id) {
        Contest contest = contestMapper.selectById(id);
        if (contest == null) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST, "作业不存在");
        }
        List<ContestLanguage> languages = contestLanguageMapperService.getBaseMapper().selectList(new LambdaQueryWrapper<>(ContestLanguage.class).eq(ContestLanguage::getContestId, id));
        List<AdminProblemDisplay> problems = contestProblemMapper.selectProblems(id);
        List<String> usernames = contestUserMapper.getContestUsernames(id);
        List<Long> languageIds = new ArrayList<>();
        for (ContestLanguage language : languages) {
            languageIds.add(language.getLanguageId());
        }
        List<AdminContestGroupVO> groupVOS = new ArrayList<>();
        List<Long> groupIds = contestGroupMapper.selectList(new LambdaQueryWrapper<>(ContestGroup.class)
                        .eq(ContestGroup::getContestId, id)
                        .select(ContestGroup::getGroupId)).stream()
                .map(ContestGroup::getGroupId)
                .toList();
        if (ObjectUtils.isNotEmpty(groupIds)) {
            List<Group> groups = groupMapper.selectList(new LambdaQueryWrapper<>(Group.class)
                    .in(Group::getId, groupIds));
            for (Group group : groups) {
                AdminContestGroupVO groupVO = AdminContestGroupVO.builder()
                        .id(group.getId())
                        .name(group.getName())
                        .creator(null)
                        .build();
                groupVOS.add(groupVO);
            }
        }
        List<ContestCollaborator> collaborators = contestCollaboratorMapper.selectList(new LambdaQueryWrapper<>(ContestCollaborator.class)
                .eq(ContestCollaborator::getContestId, id));
        List<Long> collaboratorIds = collaborators.stream()
                .map(ContestCollaborator::getUserId)
                .toList();
        List<AdminParseUsers> collaboratorUsers = new ArrayList<>();
        if (!collaboratorIds.isEmpty()) {
            List<UserInfo> collaboratorUserInfos = userInfoMapper.selectList(new LambdaQueryWrapper<>(UserInfo.class)
                    .in(UserInfo::getId, collaboratorIds));
            for (UserInfo user : collaboratorUserInfos) {
                AdminParseUsers adminParseUsers = AdminParseUsers.builder()
                        .id(user.getId())
                        .studentId(user.getUsername())
                        .nickname(user.getNickname())
                        .build();
                collaboratorUsers.add(adminParseUsers);
            }
        }
        return AdminContestVO.builder()
                .id(contest.getId())
                .title(contest.getTitle())
                .description(contest.getDescription())
                .auth(contest.getAuth())
                .type(contest.getType())
                .isHideAdminUser(contest.getIsHideAdminUser())
                .password(contest.getPassword())
                .visible(contest.getVisible())
                .duplicateCheck(contest.getDuplicateCheck())
                .languages(languageIds)
                .problems(problems)
                .groupIds(groupIds)
                .groups(groupVOS)
                .users(usernames)
                .collaboratorIds(collaboratorIds)
                .collaborators(collaboratorUsers)
                .startTime(contest.getStartTime().getTime())
                .endTime(contest.getEndTime().getTime())
                .createTime(contest.getCreateTime().toString())
                .updateTime(contest.getUpdateTime().toString())
                .build();
    }

    @Override
    public String updateAdminContest(CreateContestDTO data) {
        // **并行查询：用户信息 & 编程语言**
        CompletableFuture<List<ContestUserInfoBO>> userInfoFuture = CompletableFuture.supplyAsync(() ->
                contestUserMapper.getContestUserInfo(data.getId())

        );
        CompletableFuture<List<ContestLanguage>> languagesFuture = CompletableFuture.supplyAsync(() ->
                contestLanguageMapperService.getBaseMapper().selectList(
                        new LambdaQueryWrapper<ContestLanguage>().eq(ContestLanguage::getContestId, data.getId()))
        );
        CompletableFuture<List<ContestProblem>> cProblem = CompletableFuture.supplyAsync(() ->
                contestProblemMapper.selectList(new LambdaQueryWrapper<>(ContestProblem.class).eq(ContestProblem::getContestId, data.getId()))
        );
        CompletableFuture<List<ContestCollaborator>> collaboratorsFuture = CompletableFuture.supplyAsync(() ->
                contestCollaboratorMapper.selectList(new LambdaQueryWrapper<>(ContestCollaborator.class).eq(ContestCollaborator::getContestId, data.getId()))
        );
        // **等待异步任务完成**
        List<ContestUserInfoBO> existUserInfoList = userInfoFuture.join();
        List<ContestLanguage> languages = languagesFuture.join();
        List<ContestProblem> problems = cProblem.join();
        List<ContestCollaborator> collaborators = collaboratorsFuture.join();


        // **构造 Contest 对象（保持 builder 方式）**
        Contest contest = Contest.builder()
                .id(data.getId())
                .title(data.getTitle())
                .isHideAdminUser(data.getIsHideAdminUser())
                .description(data.getDescription())
                .auth(data.getAuth())
                .startTime(new Date(data.getStartTime()))
                .endTime(new Date(data.getEndTime()))
                .visible(data.getVisible())
                .duplicateCheck(data.getDuplicateCheck())
                .updateTime(new Date())
                .build();
        if (data.getAuth().equals(ContestConstants.CONTEST_AUTH_PROTECTED)) {
            contest.setPassword(data.getPassword().trim());
        }
        // 更新班级组
        List<Long> existGroups = contestGroupMapper.selectList(new LambdaQueryWrapper<>(ContestGroup.class)
                .eq(ContestGroup::getContestId, data.getId())
                .select(ContestGroup::getGroupId)).stream().map(ContestGroup::getGroupId).toList();
        // 计算需要删除的用户组
        List<Long> deleteGroups = existGroups.stream()
                .filter(groupId -> !data.getGroupIds().contains(groupId))
                .toList();
        // 计算需要新增的用户组
        List<ContestGroup> addGroups = data.getGroupIds().stream()
                .filter(groupId -> !existGroups.contains(groupId))
                .map(groupId -> ContestGroup.builder()
                        .contestId(data.getId())
                        .groupId(groupId)
                        .createTime(new Date())
                        .build())
                .toList();
        // **计算新增 & 删除的语言**
        Set<Long> existingLanguageIds = languages.stream()
                .map(ContestLanguage::getLanguageId)
                .collect(Collectors.toSet());

        List<ContestLanguage> addLanguages = data.getLanguages().stream()
                .filter(lang -> !existingLanguageIds.contains(lang))
                .map(lang -> ContestLanguage.builder()
                        .contestId(data.getId())
                        .languageId(lang)
                        .createTime(new Date())
                        .updateTime(new Date())
                        .build())
                .collect(Collectors.toList());

        List<Long> deleteLanguages = languages.stream()
                .map(ContestLanguage::getLanguageId)
                .filter(languageId -> !data.getLanguages().contains(languageId))
                .collect(Collectors.toList());

        // **计算新增 & 删除的用户**
        Set<String> userSet = new HashSet<>(data.getUsers());
        List<Long> deleteUserList = existUserInfoList.stream()
                .filter(user -> !userSet.contains(user.getUsername()) && !user.getUsername().trim().isEmpty())
                .map(ContestUserInfoBO::getId)
                .collect(Collectors.toList());

        Set<String> existingUsernames = existUserInfoList.stream()
                .map(ContestUserInfoBO::getUsername)
                .collect(Collectors.toSet());

        Set<String> addUsernames = data.getUsers().stream()
                .filter(username -> !existingUsernames.contains(username) && !username.trim().isEmpty())
                .collect(Collectors.toSet());
        List<UserInfo> addUserInfos = new ArrayList<>();
        if (!addUsernames.isEmpty()) {
            addUserInfos = userInfoMapper.selectList(new LambdaQueryWrapper<>(UserInfo.class)
                    .in(UserInfo::getUsername, addUsernames)
                    .select(UserInfo::getId, UserInfo::getUsername));
        }
        List<Long> addUserIds = addUserInfos.stream()
                .map(UserInfo::getId)
                .toList();
        Set<ContestUser> addUsers = addUserIds.stream()
                .map(userId -> ContestUser.builder()
                        .contestId(data.getId())
                        .userId(userId)
                        .createTime(new Date())
                        .updateTime(new Date())
                        .build())
                .collect(Collectors.toSet());
        // **计算新增 & 删除的题目**
        Set<Long> existingProblemIds = problems.stream()
                .map(ContestProblem::getProblemId)
                .collect(Collectors.toSet());
        Set<Long> removeProblem = problems.stream()
                .map(ContestProblem::getProblemId)
                .filter(problemId -> !data.getProblems().stream().map(AdminProblemDisplay::getProblemId).collect(Collectors.toSet()).contains(problemId))
                .collect(Collectors.toSet());
        Set<Long> addProblem = data.getProblems().stream()
                .map(AdminProblemDisplay::getProblemId)
                .filter(problemId -> !existingProblemIds.contains(problemId))
                .collect(Collectors.toSet());
        List<ContestProblem> addProblemList = new ArrayList<>();
        for (Long problemId : addProblem) {
            ContestProblem contestProblem = ContestProblem.builder()
                    .contestId(data.getId())
                    .problemId(problemId)
                    .displayId(data.getProblems().stream()
                            .filter(p -> p.getProblemId().equals(problemId))
                            .findFirst()
                            .orElseThrow(() -> new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, "题目不存在"))
                            .getDisplayId())
                    .build();
            addProblemList.add(contestProblem);
        }
        List<ContestProblem> updateProblems = new ArrayList<>();
        for (AdminProblemDisplay problem : data.getProblems()) {
            if (removeProblem.contains(problem.getProblemId()) || addProblem.contains(problem.getProblemId())) {
                continue;
            }
            ContestProblem contestProblem = ContestProblem.builder()
                    .id(problems.stream()
                            .filter(p -> p.getProblemId().equals(problem.getProblemId()))
                            .findFirst()
                            .orElseThrow(() -> new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, "题目不存在"))
                            .getId())
                    .contestId(data.getId())
                    .problemId(problem.getProblemId())
                    .displayId(problem.getDisplayId())
                    .build();
            updateProblems.add(contestProblem);
        }
        // 计算需要删除的合作者
        List<Long> existCollaborators = collaborators.stream()
                .map(ContestCollaborator::getUserId)
                .toList();
        List<Long> deleteCollaborators = existCollaborators.stream()
                .filter(userId -> !data.getCollaborators().contains(userId))
                .toList();
        // 计算需要新增的合作者
        List<ContestCollaborator> addCollaborators = data.getCollaborators().stream()
                .filter(userId -> !existCollaborators.contains(userId))
                .map(userId -> ContestCollaborator.builder()
                        .contestId(data.getId())
                        .userId(userId)
                        .createTime(new Date())
                        .build())
                .toList();
        try {
            // **并行执行数据库操作**
            List<CompletableFuture<Void>> tasks = new ArrayList<>();
            if (!deleteGroups.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestGroupMapper.delete(
                        new LambdaQueryWrapper<ContestGroup>()
                                .eq(ContestGroup::getContestId, data.getId())
                                .in(ContestGroup::getGroupId, deleteGroups)
                )));
            }
            if (!addGroups.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestGroupMapper.batchInsert(addGroups)));
            }
            if (!addLanguages.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestLanguageMapperService.saveBatch(addLanguages)));
            }
            if (!removeProblem.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestProblemMapper.delete(new LambdaQueryWrapper<>(ContestProblem.class).eq(ContestProblem::getContestId, data.getId()).in(ContestProblem::getProblemId, removeProblem))));
            }
            if (!updateProblems.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestProblemMapperService.updateBatchById(updateProblems)));
            }
            if (!addProblemList.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestProblemMapperService.saveBatch(addProblemList)));
            }
            if (!deleteLanguages.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestLanguageMapperService.remove(
                        new LambdaQueryWrapper<ContestLanguage>()
                                .eq(ContestLanguage::getContestId, data.getId())
                                .in(ContestLanguage::getLanguageId, deleteLanguages)
                )));
            }
            if (!deleteUserList.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestUsersMapperService.remove(
                        new LambdaQueryWrapper<ContestUser>()
                                .eq(ContestUser::getContestId, data.getId())
                                .in(ContestUser::getUserId, deleteUserList)
                )));
            }
            if (!addUsers.isEmpty()) {
                contestUsersMapperService.saveBatch(addUsers);
            }
            if (!deleteCollaborators.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestCollaboratorMapper.delete(
                        new LambdaQueryWrapper<ContestCollaborator>()
                                .eq(ContestCollaborator::getContestId, data.getId())
                                .in(ContestCollaborator::getUserId, deleteCollaborators)
                )));
            }
            if (!addCollaborators.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestCollaboratorMapper.batchInsert(addCollaborators)));
                // 为新增的合作者异步初始化权限
                List<Long> collaboratorUserIds = addCollaborators.stream()
                        .map(ContestCollaborator::getUserId)
                        .toList();
                tasks.add(CompletableFuture.runAsync(() -> collaboratorInit(collaboratorUserIds)));
            }
            // **更新 Contest**
            tasks.add(CompletableFuture.runAsync(() ->
                    contestMapper.updateById(contest))
            );
            // **等待所有异步任务完成**
            CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0])).join();
        } catch (Exception e) {
            throw new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, e.getMessage());
        }
        redisCacheManager.clearContestCacheOnUpdate(data.getId());
        String content = AuthUtils.getLoginUser().getNickname() + " 更新了作业：" + contest.getId();
        operationLogService.simpleRecordOperation(OperationType.UPDATE, "更新作业", contest.getId(), "CONTEST", new Date(), content);
        return "更新成功";
    }

    @Override
    public Integer getAdminContestProblemsCount(String type, String content, List<Long> tagIds) {
        Long uid = AuthUtils.getLoginUserId();
        if (!"all".equals(type) && !"own".equals(type)) {
            throw new APIException(ContestStatusEnum.TYPE_NOT_SUPPORT, "类型不支持");
        }
        return contestProblemMapper.getAdminHomeworkProblemsCount(uid, content, type, tagIds);
    }

    @Override
    public List<AdminAllProblemVO> getAdminContestAllProblems(Integer offset, String type, String content, List<Long> tagIds) {
        Long uid = AuthUtils.getLoginUserId();
        if (!"all".equals(type) && !"own".equals(type)) {
            throw new APIException(ContestStatusEnum.TYPE_NOT_SUPPORT, "类型不支持");
        }
        return contestProblemMapper.getAdminHomeworkAllProblems(20, offset, uid, content, type, tagIds);
    }

    @Override
    public List<AdminProblemVO> getAdminContestProblems(Long id) {
        return contestProblemMapper.getAdminHomeworkProblems(id);
    }

    @Override
    @Cacheable(value = "ContestStatistics", key = "#cid")
    public StatVO getContestStatistics(Long cid) {
        // 异步并发查询
        CompletableFuture<Contest> contestFuture = CompletableFuture.supplyAsync(() -> contestMapper.selectById(cid));
        CompletableFuture<List<AdminContestUserInfoBO>> usersFuture = CompletableFuture.supplyAsync(() ->
                contestUserMapper.getContestUserInfos(cid)
        );
        CompletableFuture<List<AdminContestProblemStatusBO>> recordsFuture = CompletableFuture.supplyAsync(() ->
                contestRecordMapper.getContestProblemStatus(cid)
        );
        CompletableFuture<List<AdminContestProblemBO>> problemVoFuture = CompletableFuture.supplyAsync(() ->
                contestProblemMapper.getAdminContestProblems(cid)
        );
        // 等待所有异步任务完成
        CompletableFuture.allOf(contestFuture, usersFuture, recordsFuture, problemVoFuture).join();
        // 获取结果
        Contest contest = contestFuture.join();
        // contest的题目信息
        List<AdminContestProblemBO> problems = problemVoFuture.join();
        // contest的用户信息
        List<AdminContestUserInfoBO> users = usersFuture.join();
        // 题目提交记录
        List<AdminContestProblemStatusBO> records = recordsFuture.join();
        if (ObjectUtils.isEmpty(contest) || !contest.getContestType().equals(ContestConstants.CONTEST_TYPE_HOMEWORK)) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST, "作业不存在");
        }
        // 初始化基本变量
        StatVO statVO = new StatVO();
        Set<Long> submitUserIds = new HashSet<>();
        Map<Long, Integer> problemPassCount = new HashMap<>();
        Map<Long, Integer> problemSubmitCount = new HashMap<>();
        if (contest.getAuth().equals(ContestConstants.CONTEST_AUTH_PUBLIC)) {
            users = contestUserMapper.getContestUserInfosInRecords(cid);
            statVO.setTotalUser(users.size());
        }
        if (ObjectUtils.isNotEmpty(contest.getGroupId())) {
            List<GroupUser> groupUsers = groupUserMapper.selectList(new LambdaQueryWrapper<>(GroupUser.class).eq(GroupUser::getGroupId, contest.getGroupId()));
            Set<Long> groupUserIds = groupUsers.stream().map(GroupUser::getUserId).collect(Collectors.toSet());
            users = users.stream().filter(user -> groupUserIds.contains(user.getId())).toList();
            statVO.setTotalUser(users.size());
        }
        statVO.setAuth(contest.getAuth());
        int passCount = 0;
        for (AdminContestProblemStatusBO record : records) {
            submitUserIds.add(record.getUserId());
            problemSubmitCount.put(record.getProblemId(), problemSubmitCount.getOrDefault(record.getProblemId(), 0) + 1);
            if (record.getStatus().equals(JudgeConstants.ACCEPTED)) {
                problemPassCount.put(record.getProblemId(), problemPassCount.getOrDefault(record.getProblemId(), 0) + 1);
                passCount++;
            }
        }

        // TopRateVO 设置
        TopRateVO topRateVO = new TopRateVO();
        topRateVO.setSubmitRate((int) Math.round(submitUserIds.size() * 100.0 / users.size()));
        topRateVO.setPassRate((int) Math.round(passCount * 100.0 / records.size()));
        topRateVO.setAvgRate(Math.round((float) records.size() / users.size()));
        statVO.setTopRateVO(topRateVO);

        // StudentVO 设置
        Map<Long, StudentsVO> studentsMap = new HashMap<>();
        Map<Long, Set<Long>> studentSolvedProblems = new HashMap<>();
        // Initialize StudentsVO for each user
        for (AdminContestUserInfoBO user : users) {
            StudentsVO student = StudentsVO.builder()
                    .id(user.getId())
                    .nickname(user.getNickname())
                    .solved(0)
                    .attempts(0)
                    .build();
            studentsMap.put(user.getId(), student);
            studentSolvedProblems.put(user.getId(), new HashSet<>());
        }
        // Iterate over records to update solved and attempts
        for (AdminContestProblemStatusBO record : records) {
            StudentsVO student = studentsMap.get(record.getUserId());
            if (student != null && !studentSolvedProblems.get(record.getUserId()).contains(record.getProblemId())) {
                student.setAttempts(student.getAttempts() + 1);
                if (record.getStatus().equals(JudgeConstants.ACCEPTED)) {
                    student.setSolved(student.getSolved() + 1);
                    studentSolvedProblems.get(record.getUserId()).add(record.getProblemId());
                }
            }
        }
        statVO.setStudentsVO(studentsMap.values().stream().toList());
        // ProblemVO 设置
        List<ProblemVO> problemVoS = new ArrayList<>();
        for (AdminContestProblemBO problem : problems) {
            ProblemVO problemVO = ProblemVO.builder()
                    .id(problem.getId())
                    .title(problem.getTitle())
                    .displayId(problem.getDisplayId())
                    .build();
            problemVoS.add(problemVO);
        }
        // 填充通过率和提交数
        int minPassRate = Integer.MAX_VALUE;
        Long minPassProblemId = Long.MAX_VALUE;
        for (ProblemVO problemVO : problemVoS) {
            problemVO.setPassRate(problemPassCount.getOrDefault(problemVO.getId(), 0) * 100 / problemSubmitCount.getOrDefault(problemVO.getId(), 1));
            problemVO.setSubmissions(problemSubmitCount.getOrDefault(problemVO.getId(), 0));
            if (problemVO.getPassRate() < minPassRate) {
                minPassRate = problemVO.getPassRate();
                minPassProblemId = problemVO.getId();
            }
        }
        Long finalMinPassProblemId = minPassProblemId;
        statVO.getTopRateVO().setDifficultTitle(Objects.requireNonNull(problemVoS.stream().filter(p -> p.getId().equals(finalMinPassProblemId)).findFirst().orElse(null)).getTitle());
        statVO.setProblemVO(problemVoS);

        // 题目判题状态矩形图数据 && 题目每日提交数量折线图数据
        // 获取比赛的开始和结束时间
        Date startTime = contest.getStartTime();
        Date endTime = contest.getEndTime();
        long totalDuration = endTime.getTime() - startTime.getTime();
        // 5%步长，共20个时间段
        int stepCount = 20;
        problems.sort(Comparator.comparing(AdminContestProblemBO::getDisplayId));
        List<DataSetVO> countDataSetVO = new ArrayList<>();
        List<Integer> submitDataSetVO = new ArrayList<>(Collections.nCopies(stepCount, 0));
        for (AdminContestProblemBO problem : problems) {
            DataSetVO barDataSetVO = DataSetVO.builder()
                    .type("bar")
                    .label(String.valueOf(problem.getDisplayId()))
                    .data(new ArrayList<>(Collections.nCopies(5, 0)))
                    .build();
            for (AdminContestProblemStatusBO status : records) {
                if (status.getProblemId().equals(problem.getId())) {
                    switch (status.getStatus()) {
                        case JudgeConstants.ACCEPTED ->
                                barDataSetVO.getData().set(0, barDataSetVO.getData().get(0) + 1);
                        case JudgeConstants.WRONG_ANSWER ->
                                barDataSetVO.getData().set(1, barDataSetVO.getData().get(1) + 1);
                        case JudgeConstants.RUNTIME_ERROR ->
                                barDataSetVO.getData().set(2, barDataSetVO.getData().get(2) + 1);
                        case JudgeConstants.COMPILE_ERROR ->
                                barDataSetVO.getData().set(3, barDataSetVO.getData().get(3) + 1);
                        case JudgeConstants.TIME_LIMIT_EXCEEDED ->
                                barDataSetVO.getData().set(4, barDataSetVO.getData().get(4) + 1);
                    }
                    long submitTime = status.getSubmitTime().getTime();
                    int stepIndex = (int) ((submitTime - startTime.getTime()) * stepCount / totalDuration);
                    if (stepIndex >= 0 && stepIndex < stepCount) {
                        submitDataSetVO.set(stepIndex, submitDataSetVO.get(stepIndex) + 1);
                    }
                }
            }
            countDataSetVO.add(barDataSetVO);
        }
        statVO.setCountDataSetVO(countDataSetVO);
        statVO.setSubmitDataSetVO(submitDataSetVO);
        return statVO;
    }

    @Override
    public String updateContestStatus(AdminContestStatusUpdateDTO data) {
        Contest contest = Contest.builder()
                .id(data.getId())
                .visible(data.getStatus())
                .build();
        contestMapper.updateById(contest);
        redisCacheManager.clearContestCacheOnUpdate(data.getId());
        return "更新成功";
    }

    @Override
    public List<String> uploadImages(MultipartFile[] files) {
        List<String> names = FileUtils.uploadFiles(FileConstants.CONTEST_FILE_BASE_PATH, files);
        return names.stream()
                .map(path -> "/api/c/contest/upload/" + path)
                .toList();
    }

    @Override
    public List<AdminParseUsers> getAdminContestCollaborators(String content) {
        return userInfoMapper.getCollaborators(content);
    }

    /**
     * 为新增的合作者异步初始化权限
     *
     * @param userIds 用户id列表
     * @author ThackerayEnoch
     * @since 2025/4/12 14:20
     **/
    private void collaboratorInit(List<Long> userIds) {
        List<UserRole> userRoles = userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>()
                .in(UserRole::getUid, userIds));
        Set<Long> existUsers = new HashSet<>();
        for (UserRole userRole : userRoles) {
            if (userRole != null && userRole.getRoleId() <= PermConstans.ROLE_COLLABORATOR) {
                existUsers.add(userRole.getUid());
            }
        }
        Set<Long> needToAdd = userIds.stream()
                .filter(id -> !existUsers.contains(id))
                .collect(Collectors.toSet());
        if (!needToAdd.isEmpty()) {
            List<UserRole> toAdd = needToAdd.stream()
                    .map(userId -> UserRole.builder()
                            .uid(userId)
                            .roleId(PermConstans.ROLE_COLLABORATOR)
                            .createTime(new Date())
                            .updateTime(new Date())
                            .build())
                    .toList();
            userRoleMapper.batchInsert(toAdd);
        }
    }
}
