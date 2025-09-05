package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Issues;
import com.doj.pojo.vo.IssuesVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface IssuesMapper extends BaseMapper<Issues> {
    List<IssuesVO> getAllIssues(@Param("offset") int offset, @Param("priority") int priority,
                                @Param("status") int[] status, @Param("visibleAll") boolean visibleAll,
                                @Param("type") int type,@Param("isOwn") boolean isOwn,@Param("uid")Long uid);

    Integer getIssueCount(@Param("priority") int priority, @Param("status") int[] status,
                         @Param("accessAll") boolean accessAll, @Param("type") int type,@Param("isOwn") boolean isOwn,@Param("uid")Long uid);
}