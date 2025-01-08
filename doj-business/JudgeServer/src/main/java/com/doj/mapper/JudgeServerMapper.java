package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.common.entity.JudgeServer;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author ThackerayEnoch
 */
@Mapper
public interface JudgeServerMapper extends BaseMapper<JudgeServer> {
    int deleteByPrimaryKey(Integer id);
    @Override
    int insert(JudgeServer record);

    int insertSelective(JudgeServer record);

    JudgeServer selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(JudgeServer record);

    int updateByPrimaryKey(JudgeServer record);
}