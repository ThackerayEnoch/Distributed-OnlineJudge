package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Issues;
import com.doj.domain.IssuesVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface IssuesMapper extends BaseMapper<Issues> {
    List<IssuesVO> getAllIssues(@Param("offset") Integer offset, @Param("priority") Integer priority,
                                @Param("status") Integer status, @Param("visibleAll") Boolean visibleAll);
}