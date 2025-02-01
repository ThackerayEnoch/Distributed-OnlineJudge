package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Perm;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
@Mapper
public interface PermMapper extends BaseMapper<Perm> {
    // 形参类型不同就得每个都加@Param，都一样在mapper-xml里写parameterType="类型"，如果参数多的话可以用一个类封装
    List<Perm> selectPerms(@Param("type") String type, @Param("parentId") List<Long> parentId, @Param("offset") int offset, @Param("limit") int limit);

    Integer selectPermsCount(@Param("type") String type,@Param("parentId") List<Long> parentId);
}