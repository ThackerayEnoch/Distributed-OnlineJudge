package com.doj.service;

import com.doj.pojo.dto.JoinHomeworkDTO;
import com.doj.pojo.vo.BlockContestInfoVO;
import com.doj.pojo.vo.HomeworkProblemsVO;
import com.doj.pojo.vo.HomeworkSummaryVO;
import com.doj.pojo.vo.HomeworksVO;
import com.doj.pojo.vo.Rank.RankVO;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

/**
 * 作业服务接口
 *
 * @author ThackerayEnoch
 * @since 2025/1/24 20:04
 **/
public interface HomeworkService {
    List<HomeworksVO> getHomeworks(int currentPage, String type, String content);

    Integer getHomeworksCount(String type, String content);

    HomeworkSummaryVO searchHomeworksById(Long homeworkId);

    List<HomeworkProblemsVO> searchProblemsByHomeworkId(Long homeworkId);

    RankVO searchRankByHomeworkId(Long homeworkId);

    String joinHomework(JoinHomeworkDTO dto);

    BlockContestInfoVO getBlockContestInfo(Long id);

    ResponseEntity<Resource> loadImages(String filename);
}
