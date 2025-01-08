package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.common.entity.RemoteJudgeAccount;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RemoteJudgeAccountMapper extends BaseMapper<RemoteJudgeAccount> {
    int deleteByPrimaryKey(Integer id);
    @Override
    int insert(RemoteJudgeAccount record);

    int insertSelective(RemoteJudgeAccount record);

    RemoteJudgeAccount selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(RemoteJudgeAccount record);

    int updateByPrimaryKey(RemoteJudgeAccount record);
}