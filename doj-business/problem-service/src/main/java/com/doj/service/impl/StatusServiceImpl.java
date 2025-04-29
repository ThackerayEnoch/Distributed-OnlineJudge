package com.doj.service.impl;

import cn.hutool.core.lang.Pair;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.doj.domain.Contest;
import com.doj.domain.ContestProblem;
import com.doj.domain.JudgeCase;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.ContestMapper;
import com.doj.mapper.ContestProblemMapper;
import com.doj.mapper.JudgeMapper;
import com.doj.pojo.dao.ProblemCacheService;
import com.doj.pojo.dto.StatusDetailJudgeDTO;
import com.doj.pojo.dto.StatusListDTO;
import com.doj.pojo.vo.StatusDetailVO;
import com.doj.pojo.vo.StatusVO;
import com.doj.pojo.vo.TestCaseVO;
import com.doj.service.StatusService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 判题状态Service
 *
 * @author ThackerayEnoch
 * @since 2025/1/3 20:31
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatusServiceImpl implements StatusService {
    private final JudgeMapper judgeMapper;
    private final ProblemCacheService problemCacheService;
    private final ContestMapper contestMapper;
    private final ContestProblemMapper contestProblemMapper;

    /**
     * 获取所有判题状态
     *
     * @return 所有判题状态
     */
    @Override
    public List<StatusVO> getAllStatus(StatusListDTO statusListDTO, int pageSize) {
        Long uid = AuthUtils.getLoginUserId();
        Set<String> perms= AuthUtils.getLoginUserPerms();
        // 若请求URL包含contestId 检查是否有权限访问比赛(包含权限检验)
        if (ObjectUtils.isNotEmpty(statusListDTO.getContestId())&&!perms.contains("judge:view:all")) {
            Pair<Boolean, APIException> check = problemCacheService.contestAccessCheck(statusListDTO.getContestId(), uid);
            if (!check.getKey()) {
                throw check.getValue();
            }
        }
        boolean isAdmin = AuthUtils.getLoginUserPerms().contains("judge:view:all");
        Long id = statusListDTO.getUserId();
        if("own".equals(statusListDTO.getType())){
            id = uid;
        }
        // 解析status参数
        List<Integer> statusList = Arrays.stream(Optional.ofNullable(statusListDTO.getStatus()).orElse("").split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(s -> {
                    try {
                        return Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();
        List<StatusVO> result = judgeMapper.getStatusPage(statusListDTO.getCurrentPage(), pageSize, statusListDTO.getContestId(),
                statusListDTO.getProblemId(), statusListDTO.getType(), id, statusList,isAdmin);
        if (ObjectUtils.isNotEmpty(statusListDTO.getContestId()) && statusListDTO.getContestId() >= 1) {
            Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                    .eq(Contest::getId, statusListDTO.getContestId())
                    .select(Contest::getOpenCaseResult, Contest::getCodeShare));
            for (StatusVO statusVO : result) {
                statusVO.setShare(contest.getCodeShare());
            }
        }
        result.forEach(statusVO -> {
            if (AuthUtils.getLoginUserPerms().contains("judge:view:all")) {
                statusVO.setShare(true);
            }
        });
        return result;
    }

    /**
     * 获取所有判题状态的总数量
     *
     * @author ThackerayEnoch
     * @since 2025/1/12 18:45
     **/
    @Override
    // 启用Redis缓存方法结果
    @Cacheable(value = "getStatusCountCache")
    public Integer getStatusCount(StatusListDTO statusListDTO) {
        Long uid = AuthUtils.getLoginUserId();
        // 若请求URL包含contestId 检查是否有权限访问比赛(包含权限检验)
        if (ObjectUtils.isNotEmpty(statusListDTO.getContestId())) {
            Pair<Boolean, APIException> check = problemCacheService.contestAccessCheck(statusListDTO.getContestId(), uid);
            if (!check.getKey()) {
                throw check.getValue();
            }
        }
        boolean isAdmin = AuthUtils.getLoginUserPerms().contains("judge:view:all");
        Long id = statusListDTO.getUserId();
        if("own".equals(statusListDTO.getType())){
            id = uid;
        }
        // 解析status参数
        List<Integer> statusList = Arrays.stream(Optional.ofNullable(statusListDTO.getStatus()).orElse("").split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(s -> {
                    try {
                        return Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();
        return judgeMapper.getStatusCount(statusListDTO.getContestId(),
                statusListDTO.getProblemId(), statusListDTO.getType(), id, statusList,isAdmin);
    }

    /**
     * 根据提交ID获取判题状态具体信息
     *
     * @author ThackerayEnoch
     * @since 2025/1/12 18:45
     **/
    @Override
    public StatusDetailVO getStatusBySubmitId(Long submitId) {
        Long uid = AuthUtils.getLoginUserId();
        Set<String> perms = AuthUtils.getLoginUserPerms();
        StatusDetailJudgeDTO judge = judgeMapper.getJudgeBySubmitId(submitId);
        // 若请求URL包含contestId 检查是否有权限访问比赛(包含权限检验)
        if (ObjectUtils.isNotEmpty(judge.getCId()) && judge.getCId() != 0) {
            Pair<Boolean, APIException> check = problemCacheService.contestAccessCheck(judge.getCId(), uid);
            if (!check.getKey()) {
                throw check.getValue();
            }
        }else{
            // 题目被即将开始的或进行中比赛使用
            if (contestProblemMapper.isUsed(judge.getPId()) && !perms.contains("contest:view:all")) {
                throw new APIException(ContestStatusEnum.CONTEST_PROBLEM_USED);
            }
        }
        List<JudgeCase> cases = new ArrayList<>();
        // 设置是否查询测试点和代码。若比赛开启查看测试点结果，则查询测试点，代码相同，作业优先级高于题目。
        if (judge.getCId() != 0) {
            Contest contest = contestMapper.selectById(judge.getCId());
            if (contest.getOpenCaseResult() || perms.contains("judge:view:all")) {
                cases = judgeMapper.getJudgeCasesBySubmitId(submitId);
            }
            if (!contest.getCodeShare() && !perms.contains("judge:view:all") && !Objects.equals(uid, judge.getUId())) {
                judge.setCode("");
            }
        } else {
            if (judge.getOpenCaseResult() || perms.contains("judge:view:all")) {
                cases = judgeMapper.getJudgeCasesBySubmitId(submitId);
            }
            if (!judge.getCodeShare() && !perms.contains("judge:view:all") && !Objects.equals(uid, judge.getUId())) {
                judge.setCode("");
            }
        }
        // 将JudgeCase转换为TestCaseVO
        List<TestCaseVO> testCaseVOList = new ArrayList<>();
        for (JudgeCase judgeCase : cases) {
            TestCaseVO testCaseVO = new TestCaseVO()
                    .setId(judgeCase.getId())
                    .setStatus(judgeCase.getStatus())
                    .setTime(judgeCase.getTime())
                    .setMemory(judgeCase.getMemory())
                    .setScore(judgeCase.getScore());
            testCaseVOList.add(testCaseVO);
        }
        return new StatusDetailVO()
                .setId(judge.getId())
                .setPId(judge.getPId())
                .setStatus(judge.getStatus())
                .setTime(judge.getTime())
                .setMemory(judge.getMemory())
                .setLength(judge.getLength())
                .setScore(judge.getScore())
                .setLanguage(judge.getLanguage())
                .setTitle(judge.getTitle())
                .setCreateTime(judge.getCreateTime())
                .setNickname(judge.getNickname())
                .setCode(judge.getCode())
                .setErrorMessage(judge.getErrorMessage())
                .setTestcase(testCaseVOList);
    }
}
