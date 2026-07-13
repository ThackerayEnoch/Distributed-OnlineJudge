package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.AuthConstants;
import com.doj.constant.OperationType;
import com.doj.constant.PermConstans;
import com.doj.domain.UserInfo;
import com.doj.domain.UserRole;
import com.doj.enums.impl.UserStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.UserInfoMapper;
import com.doj.mapper.UserRoleMapper;
import com.doj.pojo.dao.UserInfoServiceMapper;
import com.doj.pojo.dto.AdminCreateUserInfoDTO;
import com.doj.pojo.dto.AdminUpdateUserDTO;
import com.doj.pojo.dto.EnableUser;
import com.doj.pojo.dto.UpdateUserExpireTimeDTO;
import com.doj.pojo.vo.AdminUserInfoVO;
import com.doj.service.AdminUserService;
import com.doj.service.OperationLogService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author ThackerayEnoch
 * @since 2025/2/23 13:12
 */
@Service
@Transactional
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final UserInfoMapper userInfoMapper;
    private final UserRoleMapper userRoleMapper;
    private final UserInfoServiceMapper userInfoServiceMapper;
    private final PasswordEncoder passwordEncoder;
    private final OperationLogService operationLogService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public List<AdminUserInfoVO> getAdminUserInfo(Integer offset, Integer limit, String content) {
        return userInfoMapper.getAdminUsers(offset, limit, content);
    }

    @Override
    public Integer getAdminUserCount(String content) {
        return userInfoMapper.getAdminUserCount(content);
    }

    @Override
    public String updateUserInfo(AdminUpdateUserDTO data) {
        Long uid = AuthUtils.getLoginUserId();
        Set<String> perms = AuthUtils.getLoginUserPerms();
        UserInfo userInfo = userInfoMapper.selectById(data.getId());
        UserRole role = userRoleMapper.selectOne(new LambdaQueryWrapper<>(UserRole.class).eq(UserRole::getUid, data.getId()));
        if (ObjectUtils.isEmpty(userInfo)) {
            throw new APIException(UserStatusEnum.USER_NOT_FOUND);
        }
        if (ObjectUtils.isNotEmpty(role) && !Objects.equals(data.getId(), uid)) {
            if (role.getRoleId().equals(PermConstans.ROLE_TEACHER) && !perms.contains("user:update:teacher")) {
                throw new AccessDeniedException("您没有权限更新教师信息");
            }
            if (role.getRoleId().equals(PermConstans.ROLE_PROBLEM_EDITOR) && !perms.contains("user:update:problem_editor")) {
                throw new AccessDeniedException("您没有权限更新题目编辑信息");
            }
            if (role.getRoleId().equals(PermConstans.ROLE_ADMIN) && !perms.contains("user:update:admin")) {
                throw new AccessDeniedException("您没有权限更新管理员信息");
            }
            if (role.getRoleId().equals(PermConstans.ROLE_SYSADMIN) && !perms.contains("user:update:sysadmin")) {
                throw new AccessDeniedException("权限不足, 禁止访问");
            }
        }
        userInfo.setNickname(data.getNickname());
        userInfo.setStatus(!data.getStatus());
        userInfo.setUpdateTime(new Date());
        if (ObjectUtils.isNotEmpty(data.getPassword())) {
            if ((data.getPassword().length() < 8 || data.getPassword().length() > 20) && !data.getPassword().equals("reset")) {
                throw new APIException(UserStatusEnum.PASSWORD_LENGTH_ERROR, "密码长度应在8-20之间");
            }
            if (data.getPassword().equals("reset")) {
                data.setPassword(AuthConstants.DEFAULT_PASSWORD);
            }
            userInfo.setPassword(passwordEncoder.encode(data.getPassword()));
            userInfo.setIsLoggedIn(false);
        }
        userInfoMapper.updateById(userInfo);
        // 清除缓存
        redisTemplate.delete("user::" + uid);
        String content = AuthUtils.getLoginUser().getNickname() + "更新了用户 " + userInfo.getUsername() + " 的信息";
        operationLogService.simpleRecordOperation(OperationType.UPDATE, "更新用户信息", userInfo.getId(), "USER", new Date(), content);
        return "更新成功";
    }

    @Override
    public String addUserInfo(AdminCreateUserInfoDTO data) {
        if (ObjectUtils.isNotEmpty(data.getPassword())) {
            if ((data.getPassword().length() < 8 || data.getPassword().length() > 20) && !data.getPassword().equals("reset")) {
                throw new APIException(UserStatusEnum.PASSWORD_LENGTH_ERROR, "密码长度应在8-20之间");
            }
            if (data.getPassword().equals("reset")) {
                data.setPassword(AuthConstants.DEFAULT_PASSWORD);
            }
        }
        UserInfo userInfo = UserInfo.builder()
                .username(data.getUsername().trim())
                .number(data.getUsername().trim())
                .nickname(data.getNickname())
                .realname(data.getNickname())
                .password(passwordEncoder.encode(data.getPassword().trim()))
                .status(false)
                .isLoggedIn(false)
                .email(data.getEmail())
                .school("济南大学")
                .course(data.getMajor())
                .createTime(new Date())
                .updateTime(new Date())
                .expireTime(new Date(data.getExpireTime()))
                .build();
        try {
            userInfoMapper.insert(userInfo);
        } catch (DuplicateKeyException e) {
            throw new APIException(UserStatusEnum.USER_ALREADY_EXIST, "用户名重复");
        }
        return "添加成功";
    }

    @Override
    public String addUserInfoBatch(List<AdminCreateUserInfoDTO> data) {
        // 1. 输入数据校验（防止同一批次内重复）
        Set<String> inputUsernamesSet = new HashSet<>();
        List<String> duplicateUsernames = data.stream()
                .map(AdminCreateUserInfoDTO::getUsername)
                .filter(username -> !inputUsernamesSet.add(username))
                .toList();
        if (!duplicateUsernames.isEmpty()) {
            throw new APIException(UserStatusEnum.EXPORT_USERNAME_REPEAT);
        }
        // 密码和用户名长度校验
        data.forEach(item -> {
            if ((item.getPassword().length() < 8 || item.getPassword().length() > 20) && !item.getPassword().equals("reset")) {
                throw new APIException(UserStatusEnum.PASSWORD_LENGTH_ERROR, "密码长度应在8-20之间");
            }
            if (item.getPassword().equals("reset")) {
                item.setPassword(AuthConstants.DEFAULT_PASSWORD);
            }
            if (item.getUsername().length() < 6 || item.getUsername().length() > 32) {
                throw new APIException(UserStatusEnum.USERNAME_LENGTH_ERROR);
            }
        });

        // 2. 查询优化：建立快速查找的Map结构
        List<String> inputUsernames = data.stream()
                .map(AdminCreateUserInfoDTO::getUsername)
                .collect(Collectors.toList());
        Map<String, UserInfo> existUserMap = userInfoMapper.selectList(
                        new LambdaQueryWrapper<UserInfo>().in(UserInfo::getUsername, inputUsernames)
                                .select(UserInfo::getId, UserInfo::getUsername, UserInfo::getNickname, UserInfo::getIsLoggedIn))
                .stream()
                .collect(Collectors.toMap(UserInfo::getUsername, Function.identity()));

        // 3. 分离处理逻辑：使用分区操作优化流处理
        Date now = new Date();

        Map<Boolean, List<AdminCreateUserInfoDTO>> partitionedData = data.stream()
                .collect(Collectors.partitioningBy(
                        item -> existUserMap.containsKey(item.getUsername())));

        List<UserInfo> existUserInfoBatch = partitionedData.get(true).stream()
                .map(item -> {
                    UserInfo existUser = existUserMap.get(item.getUsername());
                    boolean finalIsLoggedIn = existUser.getIsLoggedIn() || !item.getNeedChangePassword();
                    return UserInfo.builder()
                            .id(existUser.getId())
                            .nickname(item.getNickname())
                            .realname(item.getNickname())
                            .isLoggedIn(finalIsLoggedIn)
                            .expireTime(new Date(item.getExpireTime()))
                            .updateTime(now)
                            .build();
                })
                .collect(Collectors.toList());

        List<UserInfo> newUserInfoBatch = partitionedData.get(false).stream()
                .map(item -> UserInfo.builder()
                        .username(item.getUsername())
                        .number(item.getUsername())
                        .nickname(item.getNickname())
                        .realname(item.getNickname())
                        .isLoggedIn(!item.getNeedChangePassword())
                        .password(passwordEncoder.encode(item.getPassword().trim()))
                        .status(false)
                        .email(item.getEmail())
                        .school("济南大学")
                        .course(item.getMajor())
                        .createTime(now)
                        .updateTime(now)
                        .expireTime(new Date(item.getExpireTime()))
                        .build())
                .collect(Collectors.toList());

        // 4. 批处理优化：避免空操作
        try {
            if (!newUserInfoBatch.isEmpty()) {
                userInfoServiceMapper.saveBatch(newUserInfoBatch);
            }
            if (!existUserInfoBatch.isEmpty()) {
                userInfoServiceMapper.updateBatchById(existUserInfoBatch);
            }
        } catch (DuplicateKeyException e) {
            throw new APIException(UserStatusEnum.USER_ALREADY_EXIST, "用户名存在重复，违反唯一性约束");
        }
        String content = AuthUtils.getLoginUser().getNickname() + "导入了" + data.size() + "名用户";
        operationLogService.simpleRecordOperation(OperationType.IMPORT, "导入用户", null, null, new Date(), content);
        return "导入成功";
    }

    @Override
    public String enableUser(List<EnableUser> users) {
        List<String> usernames = users.stream().map(EnableUser::getUsername).toList();
        List<UserInfo> userInfos = userInfoMapper.selectList(new LambdaQueryWrapper<UserInfo>()
                .in(UserInfo::getUsername, usernames)
                .select(UserInfo::getId, UserInfo::getUsername, UserInfo::getStatus));
        if (ObjectUtils.isEmpty(userInfos)) {
            throw new APIException(UserStatusEnum.USER_NOT_FOUND);
        }
        userInfos.removeIf(userInfo -> Objects.equals(userInfo.getStatus(), AuthConstants.USER_ENABLE));
        if (ObjectUtils.isEmpty(userInfos)) {
            throw new APIException(UserStatusEnum.USER_ALREADY_ENABLE);
        }
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        Date now = new Date();
        for (UserInfo userInfo : userInfos) {
            String rawPassword = users.stream()
                    .filter(user -> user.getUsername().equals(userInfo.getUsername()))
                    .map(EnableUser::getPassword)
                    .findFirst()
                    .orElseThrow(() -> new APIException(UserStatusEnum.PASSWORD_NOT_FOUND));
            userInfo.setStatus(AuthConstants.USER_ENABLE);
            userInfo.setPassword(passwordEncoder.encode(rawPassword));
            userInfo.setUpdateTime(now);
        }
        userInfoServiceMapper.updateBatchById(userInfos);
        return "启用成功";
    }

    @Override
    public String updateUserExpireTime(UpdateUserExpireTimeDTO dto) {
        UserInfo userInfo = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getId, dto.getId())
                .select(UserInfo::getId, UserInfo::getExpireTime));
        if (ObjectUtils.isEmpty(userInfo)) {
            throw new APIException(UserStatusEnum.USER_NOT_FOUND);
        }
        UserRole role = userRoleMapper.selectOne(new LambdaQueryWrapper<>(UserRole.class)
                .eq(UserRole::getUid, dto.getId())
                .select(UserRole::getUid, UserRole::getRoleId));
        if (ObjectUtils.isNotEmpty(role)) {
            if (role.getRoleId().equals(PermConstans.ROLE_SYSADMIN) && !AuthUtils.getLoginUserPerms().contains("user:update:sysadmin")) {
                throw new AccessDeniedException("权限不足, 禁止访问");
            }
            if (role.getRoleId().equals(PermConstans.ROLE_ADMIN) && !AuthUtils.getLoginUserPerms().contains("user:update:admin")) {
                throw new AccessDeniedException("权限不足, 禁止访问");
            }
            if (role.getRoleId().equals(PermConstans.ROLE_TEACHER) && !AuthUtils.getLoginUserPerms().contains("user:update:teacher")) {
                throw new AccessDeniedException("权限不足, 禁止访问");
            }
        }
        userInfo.setUpdateTime(new Date());
        userInfo.setExpireTime(new Date(dto.getExpireTime()));
        userInfoMapper.updateById(userInfo);
        return "更新成功";
    }
}
