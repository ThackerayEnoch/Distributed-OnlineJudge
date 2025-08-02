package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.UserInfo;
import com.doj.pojo.vo.AdminUserInfoVO;
import com.doj.pojo.vo.SearchUsersVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author ThackerayEnoch
 **/
@Mapper
public interface UserInfoMapper extends BaseMapper<UserInfo> {
    List<UserInfo> getUserByRoleId(@Param("roleId") Long roleId, @Param("offset") Integer currentPage,@Param("limit") Integer pageSize);
    // Admin User
    List<AdminUserInfoVO> getAdminUsers(@Param("offset") int offset, @Param("limit") int limit, @Param("content") String content);
    Integer getAdminUserCount(@Param("content") String content);

    List<SearchUsersVO> searchUserWhitelist(@Param("content")String  searchContent);
}