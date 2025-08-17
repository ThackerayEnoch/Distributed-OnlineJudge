package com.doj.service.impl;

import cn.hutool.core.lang.Pair;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.doj.Service.FileService;
import com.doj.constant.FileConstants;
import com.doj.constant.JudgeConstants;
import com.doj.domain.Contest;
import com.doj.domain.ContestRecord;
import com.doj.domain.UserSolvedProblem;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.model.ImageData;
import com.doj.pojo.dao.ProblemTagCacheService;
import com.doj.pojo.vo.TagVO;
import com.doj.service.TagService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import com.doj.constant.ProblemConstants;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.mapper.*;
import com.doj.pojo.bo.ProblemStatBO;
import com.doj.pojo.dao.ProblemCacheService;
import com.doj.pojo.vo.ProblemAndStatisticsVO;
import com.doj.pojo.vo.ProblemStatVO;
import com.doj.pojo.vo.ProblemVO;
import com.doj.service.ProblemService;
import com.doj.util.AuthUtils;
import com.doj.util.FileUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Problem模块Service实现类
 *
 * @author ThackerayEnoch
 * @since 2025/1/2 14:01
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProblemServiceImpl implements ProblemService {
    private final FileService fileService;
    private final ProblemMapper problemMapper;
    private final ProblemCacheService problemCacheService;
    private final TagService tagService;
    private final ContestRecordMapper contestRecordMapper;
    private final UserSolvedProblemMapper userSolvedProblemMapper;

    /**
     * 获取所有题目
     *
     * @return 所有题目
     */
    @Override
    public List<ProblemAndStatisticsVO> getAllProblems(int currentPage, String content, int pageSize, List<Long> tagIds) {
        Long uid = AuthUtils.getLoginUserId();
        return problemMapper.getProblemsPage(currentPage, content, pageSize, uid, tagIds);
    }

    /**
     * 获取所有题目数量
     *
     * @author ThackerayEnoch
     * @since 2025/1/12 18:45
     **/
    @Override
    public JSONObject getProblemsCount(String content, List<Long> tagIds) {
        JSONObject json = new JSONObject();
        json.put("count", problemMapper.getProblemsCount(content, tagIds));
        json.put("totalProblems", problemMapper.getTotalProblems());
        return json;
    }

    /**
     * 根据题目ID获取题目信息
     *
     * @author ThackerayEnoch
     * @since 2025/1/12 18:46
     **/
    @Override
    @Cacheable(value = "getProblemByIdCache", key = "#problemId+ ':' + #contestId")
    public ProblemVO getProblemById(Long problemId, Long contestId) {
        ProblemVO result = problemCacheService.getProblemCache(problemId);
        List<Integer> problemLanguages = problemCacheService.getLanguages(problemId, contestId);
        result.setAllowLanguages(problemLanguages);
        result.setTags(tagService.getTags(problemId));
        return result;
    }

    /**
     * 获取Problem详情统计信息
     *
     * @author ThackerayEnoch
     * @since 2025/3/2 22:53
     **/
    @Override
    public ProblemStatVO getProblemStatistics(Long problemId, Long contestId) {
        Long uid = AuthUtils.getLoginUserId();
        ProblemStatVO problemStatVO = ProblemStatVO.builder()
                .totalSubmission(0)
                .solvedCount(0)
                .userScore(0)
                .isSolved(null)
                .build();
        ProblemStatBO statistics = problemCacheService.getStatisticsCache(problemId, contestId);
        if (contestId != null && contestId > 0) {
            statistics.setIsSolved(contestRecordMapper.getContestUserStat(contestId, problemId, uid));
        } else {
            UserSolvedProblem userSolvedProblem = userSolvedProblemMapper.selectOne(new LambdaQueryWrapper<UserSolvedProblem>()
                    .eq(UserSolvedProblem::getProblemId, problemId)
                    .eq(UserSolvedProblem::getUserId, uid)
                    .select(UserSolvedProblem::getId, UserSolvedProblem::getScore, UserSolvedProblem::getIsSolved));
            if (userSolvedProblem != null) {
                statistics.setIsSolved(userSolvedProblem.getIsSolved());
            }
        }
        if (ObjectUtils.isNotEmpty(statistics)) {
            problemStatVO.setTotalSubmission(statistics.getTotalSubmission());
            problemStatVO.setSolvedCount(statistics.getSolvedCount());
            problemStatVO.setIsSolved(statistics.getIsSolved());
            problemStatVO.setUserScore(statistics.getScore());
        }

        return problemStatVO;
    }

    @Override
    public ResponseEntity<Resource> loadFile(String fileName) {
        ImageData imageData = fileService.getCachedImageData(FileConstants.PROBLEM_FILE_BASE_PATH, fileName);
        ByteArrayResource resource = new ByteArrayResource(imageData.getContent());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(FileUtils.getImageContentType(fileName)))
                .body(resource);
    }
}
