package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.LoginAuthUser;
import org.apache.ibatis.annotations.Mapper;

import java.util.Set;

/**
 * @author ThackerayEnoch
 */
@Mapper
public interface LoginAuthUserMapper extends BaseMapper<LoginAuthUser> {
    Set<String> selectPermsByUserId(Long userId);
    Long selectRoleIdByUserId(Long userId);
}