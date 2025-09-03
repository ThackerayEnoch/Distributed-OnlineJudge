package com.doj.service.impl;

import com.doj.domain.RemoteJudgeAccount;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.RemoteJudgeAccountMapper;
import com.doj.pojo.dto.CreateRemoteAccountDTO;
import com.doj.pojo.dto.UpdateRemoteAccountDTO;
import com.doj.service.ConnectionTestStrategy;
import com.doj.service.RemoteAccountService;
import com.doj.pojo.vo.RemoteJudgeAccountVO;
import com.doj.service.factory.ConnectionTestStrategyFactory;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/20 12:20
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class RemoteAccountServiceImpl implements RemoteAccountService {

    private final RemoteJudgeAccountMapper remoteJudgeAccountMapper;
    private final ConnectionTestStrategyFactory connectionTestStrategyFactory;

    @Override
    public List<RemoteJudgeAccountVO> getAdminRemoteJudgeAccounts(Integer offset, String username, String oj, Integer status, Integer privateStatus) {
        if (offset < 0 || status < 0) {
            return List.of();
        }
        return remoteJudgeAccountMapper.getRemoteJudgeAccounts(offset, username, oj, status, privateStatus);
    }

    @Override
    public Integer getAdminRemoteJudgeAccountCounts(String username, String oj, Integer status, Integer privateStatus) {
        if (status < 0) {
            return 0;
        }
        return remoteJudgeAccountMapper.getRemoteJudgeAccountCounts(username, oj, status, privateStatus);
    }

    @Override
    public String createRemoteJudgeAccount(CreateRemoteAccountDTO dto) {
        Long uid = AuthUtils.getLoginUserId();
        RemoteJudgeAccount remoteJudgeAccount = RemoteJudgeAccount.builder()
                .username(dto.getUsername())
                .password(dto.getPassword())
                .oj(dto.getOj())
                .isPrivate(dto.getIsPrivate())
                .isValid(dto.getIsValid())
                .createTime(new Date())
                .updateTime(new Date())
                .creator(uid)
                .build();
        try {
            remoteJudgeAccountMapper.insert(remoteJudgeAccount);
        } catch (DuplicateKeyException e) {
            throw new APIException(CommonStatusEnum.DUPLICATE_KEY, "该远程OJ的账户已导入");
        }
        return "导入成功";
    }

    @Override
    public String updateRemoteJudgeAccount(UpdateRemoteAccountDTO dto) {
        RemoteJudgeAccount remoteJudgeAccount = RemoteJudgeAccount.builder()
                .id(dto.getId())
                .username(dto.getUsername())
                .isPrivate(dto.getIsPrivate())
                .isValid(dto.getIsValid())
                .updateTime(new Date())
                .build();
        if (ObjectUtils.isNotEmpty(dto.getPassword())) {
            remoteJudgeAccount.setPassword(dto.getPassword());
        }
        remoteJudgeAccountMapper.updateById(remoteJudgeAccount);
        return "更新成功";
    }

    @Override
    public String deleteRemoteJudgeAccount(Long id) {
        int count = remoteJudgeAccountMapper.deleteById(id);
        if (count > 0) {
            return "删除成功";
        } else {
            throw new APIException(CommonStatusEnum.NOT_FOUND, "远程评测账号不存在");
        }
    }

    @Override
    public String testConnection(Long id) {
        RemoteJudgeAccount remoteJudgeAccount = remoteJudgeAccountMapper.selectById(id);
        if (remoteJudgeAccount == null) {
            throw new APIException(CommonStatusEnum.NOT_FOUND, "远程评测账号不存在");
        }
        ConnectionTestStrategy instance = connectionTestStrategyFactory.getConnectionTestStrategy(remoteJudgeAccount.getOj());
        return instance.testConnection(remoteJudgeAccount.getUsername(), remoteJudgeAccount.getPassword());
    }
}
