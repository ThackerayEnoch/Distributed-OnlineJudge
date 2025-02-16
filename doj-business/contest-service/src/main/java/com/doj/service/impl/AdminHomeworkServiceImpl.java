package com.doj.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.AuthConstants;
import com.doj.constant.ContestConstants;
import com.doj.domain.Contest;
import com.doj.domain.ContestLanguage;
import com.doj.domain.ContestUser;
import com.doj.domain.UserInfo;
import com.doj.enums.impl.AuthStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.ContestMapper;
import com.doj.mapper.GroupMapper;
import com.doj.mapper.UserInfoMapper;
import com.doj.pojo.bo.AdminHomeworksPageBO;
import com.doj.pojo.dao.ContestLanguageMapperService;
import com.doj.pojo.dao.ContestUsersMapperService;
import com.doj.pojo.dto.CreateHomeworkDTO;
import com.doj.pojo.vo.AdminHomeworkGroupVO;
import com.doj.pojo.vo.AdminHomeworksVO;
import com.doj.pojo.vo.AdminParseUsers;
import com.doj.service.AdminHomeworkService;
import com.doj.util.AuthUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.DateFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        if(data.getStartTime() > data.getEndTime()) {
            throw new APIException(ContestStatusEnum.DATE_FORMAT_ERROR, "开始时间不能大于结束时间");
        }
        homework.setIsGroup(ObjectUtils.isEmpty(data.getGroupId()));
        try {
            homework.setStartTime(new Date(data.getStartTime()));
            homework.setEndTime(new Date(data.getEndTime()));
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
}
