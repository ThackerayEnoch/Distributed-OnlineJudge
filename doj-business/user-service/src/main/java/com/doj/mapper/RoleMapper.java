package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Role;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author ThackerayEnoch
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {
    Integer getUserCountByRoleId(Long roleId);
    
}