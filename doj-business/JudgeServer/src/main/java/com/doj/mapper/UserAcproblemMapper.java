package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.common.entity.UserAcproblem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserAcproblemMapper extends BaseMapper<UserAcproblem> {
    int deleteByPrimaryKey(Integer id);
    @Override
    int insert(UserAcproblem record);

    int insertSelective(UserAcproblem record);

    UserAcproblem selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(UserAcproblem record);

    int updateByPrimaryKey(UserAcproblem record);
}