package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.UserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author ThackerayEnoch
 **/
@Mapper
public interface UserInfoMapper extends BaseMapper<UserInfo> {
    List<UserInfo> getUserByRoleId(@Param("roleId") Long roleId, @Param("offset") Integer currentPage,@Param("limit") Integer pageSize);
}