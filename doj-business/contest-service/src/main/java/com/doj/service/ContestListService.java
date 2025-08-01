package com.doj.service;

import com.doj.pojo.dto.JoinContestDTO;
import com.doj.pojo.vo.BlockContestInfoVO;
import com.doj.pojo.vo.ContestListVO;

import java.util.List;

/**
 * 比赛列表API实现
 * @author ThackerayEnoch
 * @since 2025/7/26 21:50
 **/
public interface ContestListService {
    List<ContestListVO> getContests(int currentPage, String type, String content);

    Integer getContestListCount(String type, String content);

    String joinContest(JoinContestDTO dto);

    BlockContestInfoVO getBlockContestInfo(Long id);
}
