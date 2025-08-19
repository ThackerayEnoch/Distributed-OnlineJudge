package com.doj.pojo.dao.impl;

import com.doj.pojo.mapper.RemoteJudgeAccountMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/19 21:52
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RemoteAccountMapperServiceImpl implements com.doj.pojo.dao.RemoteAccountMapperService {

    private final RemoteJudgeAccountMapper remoteJudgeAccountMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int tryLockAccountInTransaction(Long accountId) {
        return remoteJudgeAccountMapper.tryLockAccountById(accountId);
    }
}
