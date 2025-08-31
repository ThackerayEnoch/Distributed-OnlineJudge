package com.doj.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.pojo.vo.TagVO;
import com.doj.service.FileService;
import com.doj.constant.FileConstants;
import com.doj.domain.UserSolvedProblem;
import com.doj.model.ImageData;
import com.doj.service.TagService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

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
        List<ProblemAndStatisticsVO> staticInfo = problemCacheService.loadSearchProblemListStaticInfo(content);
        if (ObjectUtils.isEmpty(staticInfo)) {
            return List.of();
        }
        // 已拿到所有content匹配数据，先进行tagId筛选，再进行分页
        List<ProblemAndStatisticsVO> matchedTagProblems = new ArrayList<>();
        if (ObjectUtils.isNotEmpty(tagIds)) {
            Set<Long> tagIdSet = new HashSet<>(tagIds);
            for (ProblemAndStatisticsVO problem : staticInfo) {
                if (ObjectUtils.isEmpty(problem.getTags())) {
                    continue;
                }
                Set<Long> problemTagIds = problem.getTags().stream()
                        .map(TagVO::getId)
                        .collect(Collectors.toSet());
                if (!Collections.disjoint(problemTagIds, tagIdSet)) {
                    matchedTagProblems.add(problem);
                }
            }
        } else {
            matchedTagProblems.addAll(staticInfo);
        }
        // 模拟分页 currentPage是offset, pageSize是Limit
        int fromIndex = Math.min(currentPage, matchedTagProblems.size());
        int toIndex = Math.min(fromIndex + pageSize, matchedTagProblems.size());
        if (fromIndex >= toIndex || matchedTagProblems.isEmpty()) {
            return List.of();
        }
        List<ProblemAndStatisticsVO> pagedProblems = matchedTagProblems.subList(fromIndex, toIndex);
        if (!pagedProblems.isEmpty()) {
            List<Long> pagedProblemIds = pagedProblems.stream()
                    .map(ProblemAndStatisticsVO::getId)
                    .toList();
            // 获取用户做题状态
            List<UserSolvedProblem> userSolvedProblems = userSolvedProblemMapper.selectList(new LambdaQueryWrapper<UserSolvedProblem>()
                    .in(UserSolvedProblem::getProblemId, pagedProblemIds)
                    .eq(UserSolvedProblem::getUserId, uid)
                    .select(UserSolvedProblem::getProblemId, UserSolvedProblem::getIsSolved));
            Map<Long, Boolean> userSolvedStatusMap = userSolvedProblems.stream()
                    .collect(Collectors.toMap(UserSolvedProblem::getProblemId, UserSolvedProblem::getIsSolved));
            // 拼接数据
            for (ProblemAndStatisticsVO problem : pagedProblems) {
                problem.setHasDo(userSolvedStatusMap.getOrDefault(problem.getId(), null));
            }
        }
        return pagedProblems;
    }

    /**
     * 获取所有题目数量
     *
     * @author ThackerayEnoch
     * @since 2025/1/12 18:45
     **/
    @Override
    @Cacheable(value = "problemsCountCache", key = "#content+ ':' + #tagIds")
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
