package com.doj.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.doj.common.entity.RemoteJudgeAccount;
import com.doj.dao.RemoteJudgeAccountEntityService;
import com.doj.mapper.RemoteJudgeAccountMapper;
import org.springframework.stereotype.Service;


/**
 * @Author: Himit_ZH
 * @Date: 2021/5/18 17:46
 * @Description:
 */
@Service
public class RemoteJudgeAccountEntityServiceImpl extends ServiceImpl<RemoteJudgeAccountMapper, RemoteJudgeAccount> implements RemoteJudgeAccountEntityService {
}