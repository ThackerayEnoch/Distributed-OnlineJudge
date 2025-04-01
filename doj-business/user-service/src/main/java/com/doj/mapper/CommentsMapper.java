package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Comments;
import com.doj.pojo.vo.CommentVO;

import java.util.List;

public interface CommentsMapper extends BaseMapper<Comments> {
    List<CommentVO> getIssueComments(Long id);
}