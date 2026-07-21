package com.doj.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.AuthConstants;
import com.doj.constant.PermConstans;
import com.doj.domain.Role;
import com.doj.domain.UserInfo;
import com.doj.domain.UserRole;
import com.doj.domain.UserSolvedProblem;
import com.doj.enums.impl.UserStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.UserInfoMapper;
import com.doj.mapper.UserRoleMapper;
import com.doj.mapper.UserSolvedProblemMapper;
import com.doj.pojo.dto.*;
import com.doj.pojo.vo.UserInfoVO;
import com.doj.service.UserService;
import com.doj.util.AuthUtils;
import com.doj.util.CookieUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/24 23:01
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserInfoMapper userInfoMapper;
    private final UserRoleMapper userRoleMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;
    private final PasswordEncoder passwordEncoder;
    private final UserSolvedProblemMapper userSolvedProblemMapper;

    @Override
    @Cacheable(value = "user", key = "#id")
    public UserInfoVO getUserInfo(Long id) {
        UserInfo user = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getId, id)
                .select(UserInfo::getNickname, UserInfo::getCourse, UserInfo::getEmail));
        if (ObjectUtils.isEmpty(user)) {
            throw new APIException(UserStatusEnum.USER_NOT_FOUND);
        }
        UserRole role = userRoleMapper.selectOne(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUid, id));
        boolean isSelf = Objects.equals(AuthUtils.getLoginUserId(), id);
        boolean isAdmin = role != null && !Objects.equals(role.getRoleId(), PermConstans.ROLE_USER);
        if (!isSelf && !isAdmin) {
            throw new APIException(UserStatusEnum.USER_NOT_FOUND);
        }
        String tag = "";
        if (ObjectUtils.isNotEmpty(role)) {
            if (Objects.equals(role.getRoleId(), PermConstans.ROLE_TEACHER)) {
                tag = "Teacher";
            } else if (Objects.equals(role.getRoleId(), PermConstans.ROLE_ADMIN)) {
                tag = "Admin";
            } else if (Objects.equals(role.getRoleId(), PermConstans.ROLE_SYSADMIN)) {
                tag = "SysAdmin";
            } else if (Objects.equals(role.getRoleId(), PermConstans.ROLE_PROBLEM_EDITOR)) {
                tag = "ProblemEditor";
            }
        }
        List<UserSolvedProblem> solvedProblems = userSolvedProblemMapper.selectList(new LambdaQueryWrapper<UserSolvedProblem>()
                .eq(UserSolvedProblem::getUserId, id));
        int totalSubmitCount = solvedProblems.size();
        int solvedCount = 0;
        for (UserSolvedProblem solvedProblem : solvedProblems) {
            if (solvedProblem.getIsSolved()) {
                solvedCount++;
            }
        }
        return UserInfoVO.builder()
                .nickname(user.getNickname())
                .course(user.getCourse())
                .email(user.getEmail())
                .tag(tag)
                .totalSubmitCount(totalSubmitCount)
                .solvedCount(solvedCount)
                .rank(0)
                .build();
    }

    @Override
    public String updateUserInfo(UserInfoUpdateDTO data) {
        Long uid = AuthUtils.getLoginUserId();
        UserInfo userInfo = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getId, uid)
                .select(UserInfo::getNickname));
        if (!data.getNickname().equals(userInfo.getNickname()) && !AuthUtils.getLoginUserPerms().contains("user:update:nickname")) {
            throw new APIException(UserStatusEnum.UPDATE_ACCESS_DENIED, "您没有权限更新昵称");
        }
        userInfo.setId(uid);
        userInfo.setNickname(data.getNickname());
        userInfo.setEmail(data.getEmail());
        userInfoMapper.updateById(userInfo);
        // 清除缓存
        redisTemplate.delete("user::" + uid);
        return "更新成功，请重新登录应用更改";

    }

    @Override
    public String updatePassword(UserPasswordUpdateDTO data) {
        Long uid = AuthUtils.getLoginUserId();
        UserInfo userInfo = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getId, uid)
                .select(UserInfo::getPassword));
        if (!passwordEncoder.matches(data.getOldPassword(), userInfo.getPassword())) {
            throw new APIException(UserStatusEnum.PASSWORD_ERROR, "原密码错误");
        }
        String noBlankPassword = StrUtil.cleanBlank(data.getNewPassword());
        userInfo.setPassword(passwordEncoder.encode(noBlankPassword));
        userInfo.setId(uid);
        userInfoMapper.updateById(userInfo);
        return "更新成功";
    }

    @Override
    public String updateFirstPassword(FirstUpdatePasswordDTO data, HttpServletRequest request) {
        Long uid = AuthUtils.getLoginUserId();
        UserInfo userInfo = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getId, uid)
                .select(UserInfo::getId, UserInfo::getIsLoggedIn));
        if (ObjectUtils.isEmpty(userInfo)) {
            throw new APIException(UserStatusEnum.USER_NOT_FOUND);
        }
        if (userInfo.getIsLoggedIn()) {
            throw new APIException(UserStatusEnum.PASSWORD_ERROR, "您不是首次修改密码,请使用个人页面处的修改密码功能");
        }
        String noBlankPassword = StrUtil.cleanBlank(data.getPassword());
        userInfo.setPassword(passwordEncoder.encode(noBlankPassword));
        userInfo.setIsLoggedIn(true);
        userInfoMapper.updateById(userInfo);
        String key = AuthConstants.LOGIN_TOKEN_PREFIX + CookieUtil.getCookieItem(request, AuthConstants.AUTHORIZATION);
        String userInfoJson = stringRedisTemplate.opsForValue().get(key);
        if (StringUtils.hasText(userInfoJson)) {
            JSONObject updatedUserInfoJson = JSONObject.parseObject(userInfoJson);
            updatedUserInfoJson.put("isLoggedIn", true);
            stringRedisTemplate.opsForValue().set(key, updatedUserInfoJson.toJSONString());
        }
        return "修改成功";
    }
}
