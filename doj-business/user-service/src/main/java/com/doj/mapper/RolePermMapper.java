package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Perm;
import com.doj.domain.RolePerm;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
@Mapper
public interface RolePermMapper extends BaseMapper<RolePerm> {

    List<Perm> selectPermsByRoleId(Long roleId);
}