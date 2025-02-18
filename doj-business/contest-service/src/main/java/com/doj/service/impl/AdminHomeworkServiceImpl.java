package com.doj.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.AuthConstants;
import com.doj.constant.ContestConstants;
import com.doj.domain.*;
import com.doj.enums.impl.AuthStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.*;
import com.doj.pojo.bo.AdminHomeworksPageBO;
import com.doj.pojo.bo.ContestUserInfoBO;
import com.doj.pojo.dao.ContestLanguageMapperService;
import com.doj.pojo.dao.ContestProblemMapperService;
import com.doj.pojo.dao.ContestUsersMapperService;
import com.doj.pojo.dto.AdminUpdateContestProblemEntityDTO;
import com.doj.pojo.dto.CreateHomeworkDTO;
import com.doj.pojo.vo.*;
import com.doj.service.AdminHomeworkService;
import com.doj.util.AuthUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author ThackerayEnoch
 * @since 2025/2/13 20:14
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AdminHomeworkServiceImpl implements AdminHomeworkService {

    private final RedisTemplate<String, String> redisTemplate;
    private final HttpServletRequest request;
    private final ContestMapper contestMapper;
    private final UserInfoMapper userInfoMapper;
    private final GroupMapper groupMapper;
    private final ContestLanguageMapperService contestLanguageMapperService;
    private final ContestUsersMapperService contestUsersMapperService;
    private final ContestUserMapper contestUserMapper;
    private final ContestProblemMapper contestProblemMapper;
    private final ContestProblemMapperService contestProblemMapperService;

    @Override
    public List<AdminHomeworksVO> getAdminHomeworks(Integer offset, String type) {
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);
        JSONObject userInfo = JSONObject.parseObject(userJson);
        if (userInfo == null) {
            throw new APIException(AuthStatusEnum.TOKEN_EXPIRED, "Token已过期, 请重新登录");
        }
        Long uid = "own".equals(type) ? userInfo.getLong("uid") : -1;

        List<AdminHomeworksPageBO> result = contestMapper.getAdminContests(offset, 20, uid);
        List<AdminHomeworksVO> homeworks = new ArrayList<>();
        for (AdminHomeworksPageBO adminHomeworksPageBO : result) {
            AdminHomeworksVO adminHomeworksVO = AdminHomeworksVO.builder()
                    .id(adminHomeworksPageBO.getId())
                    .title(adminHomeworksPageBO.getTitle())
                    .auth(adminHomeworksPageBO.getAuth())
                    .type(adminHomeworksPageBO.getType())
                    .visible(adminHomeworksPageBO.getVisible())
                    .startTime(adminHomeworksPageBO.getStartTime())
                    .endTime(adminHomeworksPageBO.getEndTime())
                    .creator(adminHomeworksPageBO.getNickname())
                    .build();
            homeworks.add(adminHomeworksVO);
        }
        return homeworks;
    }

    @Override
    public Integer getAdminHomeworksCount(String type) {
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);
        JSONObject userInfo = JSONObject.parseObject(userJson);
        if (userInfo == null) {
            throw new APIException(AuthStatusEnum.TOKEN_EXPIRED, "Token已过期, 请重新登录");
        }
        Long uid = "own".equals(type) ? userInfo.getLong("uid") : -1;
        return contestMapper.getAdminContestsCount(uid);
    }

    @Override
    public List<AdminParseUsers> createHomeworkParseUser(List<String> usernames) {
        List<UserInfo> users = userInfoMapper.selectList(new LambdaQueryWrapper<>(UserInfo.class).in(UserInfo::getUsername, usernames));
        if (users != null) {
            List<AdminParseUsers> result = new ArrayList<>();
            for (UserInfo user : users) {
                AdminParseUsers adminParseUsers = AdminParseUsers.builder()
                        .studentId(user.getNumber())
                        .nickname(user.getNickname())
                        .build();
                result.add(adminParseUsers);
            }
            return result;
        }
        return List.of();
    }

    @Override
    public List<AdminHomeworkGroupVO> createHomeworkParseUserGroup(String type) {
        Long uid = AuthUtils.getLoginUserId();
        return groupMapper.getGroup(type, uid);
    }

    @Override
    public String createHomework(CreateHomeworkDTO data) {
        Long uid = AuthUtils.getLoginUserId();
        Contest homework = Contest.builder()
                .title(data.getTitle())
                .description(data.getDescription())
                .auth(data.getAuth())
                .source(0)
                .contestType(ContestConstants.CONTEST_TYPE_HOMEWORK)
                .password(data.getPassword())
                .visible(data.getVisible())
                .duplicateCheck(data.getDuplicateCheck())
                .groupId(data.getGroupId())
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
        homework.setIsGroup(ObjectUtils.isEmpty(data.getGroupId()));
        try {
            contestMapper.insert(homework);
        } catch (DuplicateKeyException e) {
            throw new APIException(ContestStatusEnum.TITLE_REPEAT, "作业标题重复");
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
        try {
            contestLanguageMapperService.saveBatch(languages);
        } catch (DuplicateKeyException e) {
            throw new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, "作业语言重复，保存失败");
        }
        // 保存用户
        List<ContestUser> users = new ArrayList<>();
        List<UserInfo> userInfoList = userInfoMapper.selectList(new LambdaQueryWrapper<>(UserInfo.class).in(UserInfo::getUsername, data.getUsers()));
        for (UserInfo user : userInfoList) {
            ContestUser contestUser = ContestUser.builder()
                    .contestId(homework.getId())
                    .userId(user.getId())
                    .createTime(new Date())
                    .updateTime(new Date())
                    .build();
            users.add(contestUser);
        }
        try {
            contestUsersMapperService.saveBatch(users);
        } catch (DuplicateKeyException e) {
            throw new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, "作业用户重复，保存失败");
        }

        return "创建成功";
    }

    @Override
    public AdminHomeworkVO getAdminHomework(Long id) {
        Contest contest = contestMapper.selectById(id);
        if (contest == null) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST, "作业不存在");
        }
        List<ContestLanguage> languages = contestLanguageMapperService.getBaseMapper().selectList(new LambdaQueryWrapper<>(ContestLanguage.class).eq(ContestLanguage::getContestId, id));
        List<String> usernames = contestUserMapper.getContestUsernames(id);
        List<Long> languageIds = new ArrayList<>();
        for (ContestLanguage language : languages) {
            languageIds.add(language.getLanguageId());
        }
        return AdminHomeworkVO.builder()
                .id(contest.getId())
                .title(contest.getTitle())
                .description(contest.getDescription())
                .auth(contest.getAuth())
                .type(contest.getType())
                .password(contest.getPassword())
                .visible(contest.getVisible())
                .duplicateCheck(contest.getDuplicateCheck())
                .languages(languageIds)
                .groupId(contest.getGroupId())
                .users(usernames)
                .startTime(contest.getStartTime().getTime())
                .endTime(contest.getEndTime().getTime())
                .createTime(contest.getCreateTime().toString())
                .updateTime(contest.getUpdateTime().toString())
                .build();
    }

    @Override
    public String updateAdminHomework(CreateHomeworkDTO data) {
        // **并行查询：用户信息 & 编程语言**
        CompletableFuture<List<ContestUserInfoBO>> userInfoFuture = CompletableFuture.supplyAsync(() ->
                contestUserMapper.getContestUserInfo(data.getId())

        );
        CompletableFuture<List<ContestLanguage>> languagesFuture = CompletableFuture.supplyAsync(() ->
                contestLanguageMapperService.getBaseMapper().selectList(
                        new LambdaQueryWrapper<ContestLanguage>().eq(ContestLanguage::getContestId, data.getId()))
        );
        // **等待异步任务完成**
        List<ContestUserInfoBO> existUserInfoList = userInfoFuture.join();
        List<ContestLanguage> languages = languagesFuture.join();

        // **构造 Contest 对象（保持 builder 方式）**
        Contest contest = Contest.builder()
                .id(data.getId())
                .title(data.getTitle())
                .description(data.getDescription())
                .auth(data.getAuth())
                .isGroup(ObjectUtils.isEmpty(data.getGroupId()))
                .groupId(data.getGroupId())
                .startTime(new Date(data.getStartTime()))
                .endTime(new Date(data.getEndTime()))
                .visible(data.getVisible())
                .duplicateCheck(data.getDuplicateCheck())
                .updateTime(new Date())
                .build();
        if (data.getAuth().equals(ContestConstants.CONTEST_AUTH_PROTECTED)) {
            contest.setPassword(data.getPassword());
        }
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
            addUserInfos = userInfoMapper.selectList(new LambdaQueryWrapper<>(UserInfo.class).in(UserInfo::getUsername, addUsernames));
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

        try {
            // **并行执行数据库操作**
            List<CompletableFuture<Void>> tasks = new ArrayList<>();

            if (!addLanguages.isEmpty()) {
                tasks.add(CompletableFuture.runAsync(() -> contestLanguageMapperService.saveBatch(addLanguages)));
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
            // **更新 Contest**
            tasks.add(CompletableFuture.runAsync(() ->
                    contestMapper.updateById(contest))
            );
            // **等待所有异步任务完成**
            CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0])).join();
        } catch (Exception e) {
            throw new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, e.getMessage());
        }

        return "更新成功";
    }

    @Override
    public Integer getAdminHomeworkProblemsCount(String type, String content) {
        Long uid = AuthUtils.getLoginUserId();
        return contestProblemMapper.getAdminHomeworkProblemsCount(uid, content, type);
    }

    @Override
    public List<AdminAllProblemVO> getAdminHomeworkAllProblems(Integer offset, String type, String content) {
        Long uid = AuthUtils.getLoginUserId();
        return contestProblemMapper.getAdminHomeworkAllProblems(20, offset, uid, content, type);
    }

    @Override
    public List<AdminProblemVO> getAdminHomeworkProblems(Long id) {
        return contestProblemMapper.getAdminHomeworkProblems(id);
    }

    @Override
    public String addAdminHomeworkProblems(Long id, List<Long> problemIds) {
        List<ContestProblem> existProblems = contestProblemMapper.selectList(new LambdaQueryWrapper<>(ContestProblem.class).eq(ContestProblem::getContestId, id));
        int maxIndex = -1;
        for (ContestProblem existProblem : existProblems) {
            problemIds.remove(existProblem.getProblemId());
            if(existProblem.getDisplayId() > maxIndex) {
                maxIndex = existProblem.getDisplayId();
            }
        }
        List<ContestProblem> problems = new ArrayList<>();
        for (Long problemId : problemIds) {
            ContestProblem contestProblem = ContestProblem.builder()
                    .contestId(id)
                    .displayId(++maxIndex)
                    .problemId(problemId)
                    .createTime(new Date())
                    .updateTime(new Date())
                    .build();
            problems.add(contestProblem);
        }
        try {
            contestProblemMapperService.saveBatch(problems);
        } catch (DuplicateKeyException e) {
            throw new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, "作业题目重复，保存失败");
        }
        return "";
    }

    @Override
    public String updateAdminHomeworkProblems(Long id, List<AdminUpdateContestProblemEntityDTO> problems) {
        List<ContestProblem> existProblems = contestProblemMapper.selectList(new LambdaQueryWrapper<>(ContestProblem.class).eq(ContestProblem::getContestId, id));
        if(existProblems.size() != problems.size()) {
            throw new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, "题目数量不一致，保存失败");
        }
        for(AdminUpdateContestProblemEntityDTO problem : problems) {
            ContestProblem existProblem = existProblems.stream().filter(p -> p.getProblemId().equals(problem.getId())).findFirst().orElse(null);
            if(existProblem == null) {
                throw new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, "题目不存在，保存失败");
            }
            existProblem.setDisplayId(problem.getNumber());
        }
        try{
            contestProblemMapperService.updateBatchById(existProblems);
        } catch (DuplicateKeyException e) {
            throw new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, "作业题目重复，保存失败");
        }
        return "保存成功";
    }

    @Override
    public String deleteAdminHomeworkProblems(Long id, Long problemId) {
        int result = contestProblemMapper.delete(new LambdaQueryWrapper<>(ContestProblem.class).eq(ContestProblem::getContestId, id).eq(ContestProblem::getProblemId, problemId));
        if(result == 0) {
            throw new APIException(ContestStatusEnum.CONTEST_SAVE_ERROR, "删除失败, 作业或题目不存在");
        }
        return "删除成功";
    }

}
