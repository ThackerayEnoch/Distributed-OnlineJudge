package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Group;
import com.doj.pojo.vo.AdminContestGroupVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface GroupMapper extends BaseMapper<Group> {
    List<AdminContestGroupVO> getGroup(@Param("type") String type, @Param("uid") Long uid);
}