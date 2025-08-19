package com.doj.pojo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.pojo.domain.RemoteJudgeAccount;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface RemoteJudgeAccountMapper extends BaseMapper<com.doj.pojo.domain.RemoteJudgeAccount> {
    @Select("select * from `remote_judge_account` where `oj` = #{oj} and `status` = 1 and `is_valid` = 1  for update")
    List<RemoteJudgeAccount> getAvailableAccount(String remoteOJAccountType);

    @Update("update `remote_judge_account` set `status` = 0 where `id` = #{id} and `status` = 1 and `is_valid` = 1")
    int updateAccountStatusById(Long id);

    @Select("select exists(select 1 from `remote_judge_account` where `oj` = #{oj} and `is_valid` = 1)")
    boolean hasAccount(String oj);

    /**
     * 无锁查询可用账户
     */
    List<RemoteJudgeAccount> getAvailableAccountWithoutLock(String remoteOjAccountType);

    /**
     * 原子性地尝试锁定账户（乐观锁）
     */
    int tryLockAccountById(Long id);
}