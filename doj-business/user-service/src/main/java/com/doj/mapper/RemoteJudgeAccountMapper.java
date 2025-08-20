package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.pojo.vo.RemoteJudgeAccountVO;

import java.util.List;

public interface RemoteJudgeAccountMapper extends BaseMapper<com.doj.domain.RemoteJudgeAccount> {
    List<RemoteJudgeAccountVO> getRemoteJudgeAccounts(Integer offset, String username, String oj, Integer status,Integer privateStatus);

    Integer getRemoteJudgeAccountCounts(String username, String oj, Integer status,Integer privateStatus);
}