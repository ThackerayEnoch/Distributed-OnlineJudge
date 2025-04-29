package com.doj.service.impl;

import cn.hutool.core.lang.Pair;
import com.alibaba.fastjson2.JSONObject;
import com.doj.Service.FileService;
import com.doj.constant.FileConstants;
import com.doj.domain.Contest;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.model.ImageData;
import com.doj.pojo.dao.ProblemTagCacheService;
import com.doj.pojo.vo.TagVO;
import com.doj.service.TagService;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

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
    private final ProblemStatisticsMapper problemStatisticsMapper;
    private final TagService tagService;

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
    public ProblemVO getProblemById(Long problemId, Long contestId) {
        Long uid = AuthUtils.getLoginUserId();
        Set<String> perms = AuthUtils.getLoginUserPerms();
        if (!perms.contains("problem:view")) {
            boolean isCreatorOrCollaborator = false;
            if (ObjectUtils.isNotEmpty(contestId)) {
                isCreatorOrCollaborator = problemCacheService.isCreatorOrCollaborator(contestId, uid);
            }
            Pair<Boolean, APIException> pair2 = problemCacheService.userAccessCheck(problemId, contestId, uid);
            if (!pair2.getKey() && !isCreatorOrCollaborator) {
                throw pair2.getValue();
            }
            if (ObjectUtils.isNotEmpty(contestId) && !perms.contains("contest:view:all") && !isCreatorOrCollaborator) {
                Contest contest = problemCacheService.contestTimeCache(contestId);
                if (ObjectUtils.isEmpty(contest)) {
                    throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
                }
                long currentTime = System.currentTimeMillis();
                if (contest.getStartTime().after(new Date(currentTime))) {
                    throw new APIException(ContestStatusEnum.CONTEST_NOT_START);
                }
            }
        }
        ProblemVO result = problemMapper.getProblemById(problemId);
        if (result.getAuth() != ProblemConstants.PROBLEM_AUTH_PUBLIC && !perms.contains("problem:view:all") && !perms.contains("problem:view")) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED);
        }
        List<Integer> problemLanguages = problemCacheService.getLanguages(problemId, contestId);
        result.setAllowLanguages(problemLanguages);
        // 设置标签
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
        Set<String> perms = AuthUtils.getLoginUserPerms();
        Pair<Boolean, APIException> pair = problemCacheService.userAccessCheck(problemId, contestId, uid);
        if (!pair.getKey()) {
            throw pair.getValue();
        }
        boolean isCreatorOrCollaborator = false;
        if (ObjectUtils.isNotEmpty(contestId)) {
            isCreatorOrCollaborator = problemCacheService.isCreatorOrCollaborator(contestId, uid);
        }
        if (ObjectUtils.isNotEmpty(contestId) && !perms.contains("contest:view:all") && !isCreatorOrCollaborator) {
            Pair<Boolean, APIException> pair2 = problemCacheService.contestTimeCheck(contestId);
            if (!pair2.getKey()) {
                throw pair.getValue();
            }
        }
        ProblemStatVO problemStatVO = ProblemStatVO.builder()
                .totalSubmission(0)
                .solvedCount(0)
                .userScore(0)
                .isSolved(null)
                .build();
        ProblemStatBO statistics;
        if (ObjectUtils.isNotEmpty(contestId)) {
            statistics = problemStatisticsMapper.getContestProblemStat(problemId, contestId, uid);
        } else {
            statistics = problemStatisticsMapper.getProblemStat(problemId, uid);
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
