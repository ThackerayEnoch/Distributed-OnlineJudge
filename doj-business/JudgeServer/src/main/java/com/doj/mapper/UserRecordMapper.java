package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.common.entity.UserRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserRecordMapper extends BaseMapper<UserRecord> {
    int deleteByPrimaryKey(Integer id);
    @Override
    int insert(UserRecord record);

    int insertSelective(UserRecord record);

    UserRecord selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(UserRecord record);

    int updateByPrimaryKey(UserRecord record);
}