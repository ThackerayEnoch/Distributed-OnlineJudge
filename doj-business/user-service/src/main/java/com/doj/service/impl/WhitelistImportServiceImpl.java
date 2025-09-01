package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.OperationType;
import com.doj.domain.UserInfo;
import com.doj.domain.UserIpStrategyEntity;
import com.doj.domain.UserIpWhitelist;
import com.doj.enums.IpMode;
import com.doj.enums.IpType;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.UserInfoMapper;
import com.doj.mapper.UserIpStrategyMapper;
import com.doj.mapper.UserIpWhitelistMapper;
import com.doj.pojo.dao.UserIpStrategyService;
import com.doj.pojo.dao.UserIpWhitelistMapperService;
import com.doj.pojo.dto.UserWhitelistDTO;
import com.doj.pojo.vo.WhitelistImportParseVO;
import com.doj.service.OperationLogService;
import com.doj.service.WhitelistImportService;
import com.doj.util.AuthUtils;
import com.doj.validator.IpCidrValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/4 21:30
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class WhitelistImportServiceImpl implements WhitelistImportService {

    private final UserInfoMapper userInfoMapper;
    private final UserIpWhitelistMapper userIpWhitelistMapper;
    private final UserIpWhitelistMapperService userIpWhitelistMapperService;
    private final UserIpStrategyMapper userIpStrategyMapper;
    private final UserIpStrategyService userIpStrategyService;
    private final OperationLogService operationLogService;

    @Override
    public List<WhitelistImportParseVO> parseUsers(List<String> usernames) {

        List<UserInfo> userInfos = userInfoMapper.selectList(new LambdaQueryWrapper<UserInfo>()
                .in(UserInfo::getUsername, usernames)
                .select(UserInfo::getId, UserInfo::getUsername, UserInfo::getNickname));
        return userInfos.stream()
                .map(userInfo -> WhitelistImportParseVO.builder()
                        .userId(userInfo.getId())
                        .username(userInfo.getUsername())
                        .nickname(userInfo.getNickname())
                        .build())
                .toList();
    }

    @Override
    public String importWhitelist(List<UserWhitelistDTO> dto) {
        if (dto == null || dto.isEmpty()) {
            return "导入的白名单列表不能为空";
        }
        Long createdUserId = AuthUtils.getLoginUserId();
        // 删除旧策略
        List<Long> oldUserIds = dto.stream()
                .map(UserWhitelistDTO::getId)
                .toList();
        userIpStrategyMapper.delete(new LambdaQueryWrapper<UserIpStrategyEntity>()
                .in(UserIpStrategyEntity::getUserId, oldUserIds));
        userIpWhitelistMapper.delete(new LambdaQueryWrapper<UserIpWhitelist>()
                .in(UserIpWhitelist::getUserId, oldUserIds));
        // 准备新策略
        List<UserIpStrategyEntity> strategyEntities = new ArrayList<>();
        List<UserIpWhitelist> whitelists = new ArrayList<>();
        for (UserWhitelistDTO userWhitelistDTO : dto) {
            UserIpStrategyEntity strategyEntity = UserIpStrategyEntity.builder()
                    .userId(userWhitelistDTO.getId())
                    .ipScope(userWhitelistDTO.getIpScope())
                    .ipv4Mode(userWhitelistDTO.getIpv4Mode())
                    .ipv6Mode(userWhitelistDTO.getIpv6Mode())
                    .remark(userWhitelistDTO.getRemark())
                    .isEnabled(true)
                    .createdUserId(createdUserId)
                    .updateTime(new Date())
                    .build();
            if (userWhitelistDTO.getExpireTime() != null) {
                strategyEntity.setExpireTime(new Date(userWhitelistDTO.getExpireTime()));
            }
            strategyEntities.add(strategyEntity);
            // IP配置
            if (userWhitelistDTO.getIpv4Mode() != null && userWhitelistDTO.getIpv4Mode() == IpMode.WHITELIST) {
                for (String ipv4 : userWhitelistDTO.getIpv4()) {
                    if (!IpCidrValidator.isValidIPv4CIDR(ipv4)) {
                        throw new APIException(CommonStatusEnum.BAD_REQUEST, "无效的IPv4 CIDR格式: " + ipv4);
                    }
                    whitelists.add(UserIpWhitelist.builder()
                            .userId(userWhitelistDTO.getId())
                            .ipType(IpType.IPv4)
                            .ipCidr(ipv4)
                            .updateTime(new Date())
                            .build());
                }
            }
            if (userWhitelistDTO.getIpv6Mode() != null && userWhitelistDTO.getIpv6Mode() == IpMode.WHITELIST) {
                for (String ipv6 : userWhitelistDTO.getIpv6()) {
                    if (!IpCidrValidator.isValidIPv6CIDR(ipv6)) {
                        throw new APIException(CommonStatusEnum.BAD_REQUEST, "无效的IPv6 CIDR格式: " + ipv6);
                    }
                    whitelists.add(UserIpWhitelist.builder()
                            .userId(userWhitelistDTO.getId())
                            .ipType(IpType.IPv6)
                            .ipCidr(ipv6)
                            .updateTime(new Date())
                            .build());
                }
            }
        }
        try {
            // 插入或更新用户IP策略
            if (!whitelists.isEmpty()) {
                userIpWhitelistMapperService.saveOrUpdateBatch(whitelists);
            }
            if (!strategyEntities.isEmpty()) {
                userIpStrategyService.saveOrUpdateBatch(strategyEntities);
            }
        } catch (DuplicateKeyException e) {
            log.error("导入白名单失败: {}", e.getMessage());
            throw new APIException(CommonStatusEnum.DUPLICATE_KEY, "导入白名单失败: " + e.getMessage());
        }
        String content = AuthUtils.getLoginUser().getNickname() + "导入了用户登录策略，共" + dto.size() + "个用户";
        operationLogService.simpleRecordOperation(OperationType.IMPORT, "导入用户登录策略", null, null, new Date(), content);
        return "导入成功";
    }
}
