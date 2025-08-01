package com.doj.service;

import com.doj.pojo.vo.ContestProblemsVO;
import com.doj.pojo.vo.ContestSummaryVO;
import com.doj.pojo.vo.Rank.RankVO;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.util.List;

/**
 * 比赛详情API实现
 * @author ThackerayEnoch
 **/
public interface ContestInfoService {
    ContestSummaryVO getContestDetail(Long contestId);
    List<ContestProblemsVO> getContestProblems(Long contestId);
    RankVO getContestRank(Long contestId);
    ResponseEntity<Resource> loadContestImages(String filename);
}
