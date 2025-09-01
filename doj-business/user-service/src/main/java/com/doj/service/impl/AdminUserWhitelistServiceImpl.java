package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.AppConstants;
import com.doj.constant.OperationType;
import com.doj.domain.UserIpStrategyEntity;
import com.doj.domain.UserIpWhitelist;
import com.doj.enums.IpMode;
import com.doj.enums.IpType;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.UserInfoMapper;
import com.doj.mapper.UserIpStrategyMapper;
import com.doj.mapper.UserIpWhitelistMapper;
import com.doj.pojo.dao.UserIpWhitelistMapperService;
import com.doj.pojo.dto.UserWhitelistDTO;
import com.doj.pojo.vo.SearchUsersVO;
import com.doj.pojo.vo.UserIpStrategyVO;
import com.doj.service.AdminUserWhitelistService;
import com.doj.service.OperationLogService;
import com.doj.util.AuthUtils;
import com.doj.validator.IpCidrValidator;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @author ThackerayEnoch
 * @since 2025/8/1 17:45
 */
@Service
@Transactional
@RequiredArgsConstructor
public class AdminUserWhitelistServiceImpl implements AdminUserWhitelistService {

    private final UserInfoMapper userInfoMapper;
    private final UserIpStrategyMapper userIpStrategyMapper;
    private final UserIpWhitelistMapper userIpWhitelistMapper;
    private final UserIpWhitelistMapperService userIpWhitelistMapperService;
    private final OperationLogService operationLogService;

    @Override
    public List<UserIpStrategyVO> getAdminUserWhitelist(Integer offset, Integer status, String filter, String searchContent) {
        Long userId = AuthUtils.getLoginUserId();
        if (offset < 0 || (status != 0 && status != 1 && status != 2)) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "非法参数！");
        }
        if (ObjectUtils.isNotEmpty(searchContent) && searchContent.trim().length() > AppConstants.getMaxSearchLength()) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "搜索内容过长！");
        }
        return userIpStrategyMapper.getWhitelists(offset, status, filter, userId, searchContent);
    }

    @Override
    public Integer getAdminUserWhitelistCount(Integer status, String filter, String searchContent) {
        Long userId = AuthUtils.getLoginUserId();
        if ((status != 0 && status != 1 && status != 2) || (!"own".equals(filter) && !"all".equals(filter))) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "非法参数！");
        }
        if (ObjectUtils.isNotEmpty(searchContent) && searchContent.trim().length() > AppConstants.getMaxSearchLength()) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "搜索内容过长！");
        }
        return userIpStrategyMapper.getWhitelistsCount(status, filter, userId, searchContent);
    }

    @Override
    public String createUserWhitelist(UserWhitelistDTO dto) {
        Long creator = AuthUtils.getLoginUserId();
        List<UserIpWhitelist> whitelistV4List = new ArrayList<>();
        List<UserIpWhitelist> whitelistV6List = new ArrayList<>();
        UserIpStrategyEntity strategyEntity = UserIpStrategyEntity.builder()
                .userId(dto.getId())
                .createdUserId(creator)
                .ipv4Mode(dto.getIpv4Mode())
                .ipv6Mode(dto.getIpv6Mode())
                .ipScope(dto.getIpScope())
                .remark(dto.getRemark())
                .isEnabled(true)
                .updateTime(new Date())
                .build();
        if (ObjectUtils.isNotEmpty(dto.getExpireTime())) {
            strategyEntity.setExpireTime(new Date(dto.getExpireTime()));
        }
        // 构建IPv4白名单
        if (dto.getIpv4Mode() == IpMode.WHITELIST) {
            for (String ip : dto.getIpv4()) {
                if (!IpCidrValidator.isValidIPv4CIDR(ip)) {
                    throw new APIException(CommonStatusEnum.BAD_REQUEST, "IPv4 CIDR格式错误！");
                }
                whitelistV4List.add(UserIpWhitelist.builder()
                        .userId(dto.getId())
                        .ipType(IpType.IPv4)
                        .ipCidr(ip.trim())
                        .updateTime(new Date())
                        .build());
            }
            try {
                userIpWhitelistMapperService.saveOrUpdateBatch(whitelistV4List);
            } catch (DuplicateKeyException e) {
                throw new APIException(CommonStatusEnum.DUPLICATE_KEY, "IPv4白名单已存在！");
            }
        }
        // 构建IPv6白名单
        if (dto.getIpv6Mode() == IpMode.WHITELIST) {
            for (String ip : dto.getIpv6()) {
                if (!IpCidrValidator.isValidIPv6CIDR(ip)) {
                    throw new APIException(CommonStatusEnum.BAD_REQUEST, "IPv6 CIDR格式错误！");
                }
                whitelistV6List.add(UserIpWhitelist.builder()
                        .userId(dto.getId())
                        .ipType(IpType.IPv6)
                        .ipCidr(ip.trim())
                        .updateTime(new Date())
                        .build());
            }
            try {
                userIpWhitelistMapperService.saveOrUpdateBatch(whitelistV6List);
            } catch (DuplicateKeyException e) {
                throw new APIException(CommonStatusEnum.DUPLICATE_KEY, "IPv6白名单已存在！");
            }
        }
        try {
            userIpStrategyMapper.insertOrUpdate(strategyEntity);
        } catch (DuplicateKeyException e) {
            throw new APIException(CommonStatusEnum.DUPLICATE_KEY, "该用户的IP策略已存在！");
        }
        return "策略创建成功！";
    }

    @Override
    public String updateUserWhitelistStatus(Long userId, Integer status) {
        Long updater = AuthUtils.getLoginUserId();
        Set<String> perms = AuthUtils.getLoginUserPerms();
        if (userId == null || userId <= 0) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "用户ID不能为空或非法！");
        }
        if (status == null || (status != 0 && status != 1)) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "状态参数非法！");
        }
        UserIpStrategyEntity strategyEntity = userIpStrategyMapper.selectOne(new LambdaQueryWrapper<>(UserIpStrategyEntity.class)
                .select(UserIpStrategyEntity::getCreatedUserId)
                .eq(UserIpStrategyEntity::getUserId, userId));
        if (ObjectUtils.isEmpty(strategyEntity)) {
            throw new APIException(CommonStatusEnum.NOT_FOUND, "用户IP策略不存在！");
        }
        if (!strategyEntity.getCreatedUserId().equals(updater) && !perms.contains("whitelist:update:all")) {
            throw new APIException(CommonStatusEnum.ACCESS_DENIED, "您没有权限更新该用户的IP策略！");
        }
        strategyEntity.setUserId(userId);
        strategyEntity.setUpdateTime(new Date());
        strategyEntity.setIsEnabled(status == 1);
        int rows = userIpStrategyMapper.updateById(strategyEntity);
        if (rows > 0) {
            return "策略状态更新成功！";
        } else {
            return "用户不存在";
        }
    }

    @Override
    public String updateUserWhitelist(UserWhitelistDTO dto) {
        Long updater = AuthUtils.getLoginUserId();
        Set<String> perms = AuthUtils.getLoginUserPerms();
        UserIpStrategyEntity strategyEntity = userIpStrategyMapper.selectOne(new LambdaQueryWrapper<>(UserIpStrategyEntity.class)
                .select(UserIpStrategyEntity::getCreatedUserId, UserIpStrategyEntity::getIpv4Mode, UserIpStrategyEntity::getIpv6Mode)
                .eq(UserIpStrategyEntity::getUserId, dto.getId()));
        if (ObjectUtils.isEmpty(strategyEntity)) {
            throw new APIException(CommonStatusEnum.NOT_FOUND, "用户IP策略不存在！");
        }
        if (!strategyEntity.getCreatedUserId().equals(updater) && !perms.contains("whitelist:update:all")) {
            throw new APIException(CommonStatusEnum.ACCESS_DENIED, "您没有权限更新该用户的IP策略！");
        }
        // 处理IPv4
        if (strategyEntity.getIpv4Mode() == IpMode.WHITELIST) {
            // 删除IPv4白名单
            userIpWhitelistMapper.delete(new LambdaQueryWrapper<UserIpWhitelist>()
                    .eq(UserIpWhitelist::getUserId, dto.getId())
                    .eq(UserIpWhitelist::getIpType, IpType.IPv4));
        }
        if (dto.getIpv4Mode() == IpMode.WHITELIST) {
            // 更新IPv4白名单
            List<UserIpWhitelist> ipv4List = new ArrayList<>();
            for (String ip : dto.getIpv4()) {
                if (!IpCidrValidator.isValidIPv4CIDR(ip)) {
                    throw new APIException(CommonStatusEnum.BAD_REQUEST, "IPv4 CIDR格式错误！");
                }
                ipv4List.add(UserIpWhitelist.builder()
                        .userId(dto.getId())
                        .ipType(IpType.IPv4)
                        .ipCidr(ip.trim())
                        .updateTime(new Date())
                        .build());
            }
            try {
                userIpWhitelistMapperService.saveOrUpdateBatch(ipv4List);
            } catch (DuplicateKeyException e) {
                throw new APIException(CommonStatusEnum.DUPLICATE_KEY, "IPv4白名单已存在！");
            }
        }

        // 处理IPv6
        if (strategyEntity.getIpv6Mode() == IpMode.WHITELIST) {
            // 删除IPv6白名单
            userIpWhitelistMapper.delete(new LambdaQueryWrapper<UserIpWhitelist>()
                    .eq(UserIpWhitelist::getUserId, dto.getId())
                    .eq(UserIpWhitelist::getIpType, IpType.IPv6));
        }
        if (dto.getIpv6Mode() == IpMode.WHITELIST) {
            // 更新IPv6白名单
            List<UserIpWhitelist> ipv6List = new ArrayList<>();
            for (String ip : dto.getIpv6()) {
                if (!IpCidrValidator.isValidIPv6CIDR(ip)) {
                    throw new APIException(CommonStatusEnum.BAD_REQUEST, "IPv6 CIDR格式错误！");
                }
                ipv6List.add(UserIpWhitelist.builder()
                        .userId(dto.getId())
                        .ipType(IpType.IPv6)
                        .ipCidr(ip.trim())
                        .updateTime(new Date())
                        .build());
            }
            try {
                userIpWhitelistMapperService.saveOrUpdateBatch(ipv6List);
            } catch (DuplicateKeyException e) {
                throw new APIException(CommonStatusEnum.DUPLICATE_KEY, "IPv6白名单已存在！");
            }
        }
        // 更新策略实体
        strategyEntity.setUserId(dto.getId());
        strategyEntity.setIpScope(dto.getIpScope());
        strategyEntity.setIpv4Mode(dto.getIpv4Mode());
        strategyEntity.setIpv6Mode(dto.getIpv6Mode());
        strategyEntity.setRemark(dto.getRemark());
        strategyEntity.setUpdateTime(new Date());
        if (ObjectUtils.isNotEmpty(dto.getExpireTime())) {
            strategyEntity.setExpireTime(new Date(dto.getExpireTime()));
        }
        userIpStrategyMapper.updateById(strategyEntity);
        return "策略更新成功！";
    }

    @Override
    public String deleteUserWhitelist(Long userId) {
        Long updater = AuthUtils.getLoginUserId();
        Set<String> perms = AuthUtils.getLoginUserPerms();
        UserIpStrategyEntity strategyEntity = userIpStrategyMapper.selectOne(new LambdaQueryWrapper<>(UserIpStrategyEntity.class)
                .select(UserIpStrategyEntity::getCreatedUserId, UserIpStrategyEntity::getIpv4Mode, UserIpStrategyEntity::getIpv6Mode)
                .eq(UserIpStrategyEntity::getUserId, userId));
        if (ObjectUtils.isEmpty(strategyEntity)) {
            throw new APIException(CommonStatusEnum.NOT_FOUND, "用户IP策略不存在！");
        }
        if (!strategyEntity.getCreatedUserId().equals(updater) && !perms.contains("whitelist:delete:all")) {
            throw new APIException(CommonStatusEnum.ACCESS_DENIED, "您没有权限删除该用户的IP策略！");
        }
        // 删除IPv4白名单
        if (strategyEntity.getIpv4Mode() == IpMode.WHITELIST) {
            userIpWhitelistMapper.delete(new LambdaQueryWrapper<UserIpWhitelist>()
                    .eq(UserIpWhitelist::getUserId, userId)
                    .eq(UserIpWhitelist::getIpType, IpType.IPv4));
        }
        // 删除IPv6白名单
        if (strategyEntity.getIpv6Mode() == IpMode.WHITELIST) {
            userIpWhitelistMapper.delete(new LambdaQueryWrapper<UserIpWhitelist>()
                    .eq(UserIpWhitelist::getUserId, userId)
                    .eq(UserIpWhitelist::getIpType, IpType.IPv6));
        }
        // 删除IP策略
        userIpStrategyMapper.delete(new LambdaQueryWrapper<UserIpStrategyEntity>()
                .eq(UserIpStrategyEntity::getUserId, userId));
        String content = AuthUtils.getLoginUser().getNickname() + "删除了用户ID为 " + userId + " 的IP策略";
        operationLogService.simpleRecordOperation(OperationType.DELETE, "删除用户IP策略", userId, "USER_IP_STRATEGY", new Date(), content);
        return "删除成功";
    }

    @Override
    public List<SearchUsersVO> searchUserWhitelist(String searchContent) {
        return userInfoMapper.searchUserWhitelist(searchContent);
    }
}
