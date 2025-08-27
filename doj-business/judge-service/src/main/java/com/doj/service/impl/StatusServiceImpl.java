package com.doj.service.impl;

import com.doj.dao.ProblemCacheService;
import com.doj.pojo.domain.Contest;
import com.doj.pojo.domain.Problem;
import com.doj.pojo.domain.JudgeCase;
import com.doj.pojo.dto.StatusDetailJudgeDTO;
import com.doj.pojo.dto.StatusListDTO;
import com.doj.pojo.mapper.ContestMapper;
import com.doj.pojo.mapper.JudgeMapper;
import com.doj.pojo.vo.StatusDetailVO;
import com.doj.pojo.vo.StatusVO;
import com.doj.pojo.vo.TestCaseVO;
import com.doj.service.StatusService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.*;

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

    /**
     * 获取所有判题状态
     *
     * @return 所有判题状态
     */
    @Override
    public List<StatusVO> getAllStatus(StatusListDTO statusListDTO, int pageSize) {
        Long uid = AuthUtils.getLoginUserId();
        Set<String> perms = AuthUtils.getLoginUserPerms();
        boolean isAdmin = perms.contains("judge:view:all");
        Long id = statusListDTO.getUserId();
        if ("own".equals(statusListDTO.getType())) {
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
                statusListDTO.getProblemId(), statusListDTO.getType(), id, statusList, isAdmin);
        // 设置是否公开代码
        if (ObjectUtils.isNotEmpty(statusListDTO.getContestId()) && statusListDTO.getContestId() >= 1) {
            Contest contest = problemCacheService.contestStaticSimpleInfoCache(statusListDTO.getContestId());
            for (StatusVO statusVO : result) {
                statusVO.setShare(contest.getCodeShare());
            }
        }
        boolean adminOpenCode = perms.contains("judge:view:all");
        result.forEach(statusVO -> {
            if (adminOpenCode) {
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
    public Integer getStatusCount(StatusListDTO statusListDTO) {
        Long uid = AuthUtils.getLoginUserId();
        boolean isAdmin = AuthUtils.getLoginUserPerms().contains("judge:view:all");
        Long id = statusListDTO.getUserId();
        if ("own".equals(statusListDTO.getType())) {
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
                statusListDTO.getProblemId(), statusListDTO.getType(), id, statusList, isAdmin);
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

        List<JudgeCase> cases = new ArrayList<>();
        boolean finalOpenCase = false;
        boolean finalCodeShare = false;
        // 设置是否查询测试点和代码。若比赛开启查看测试点结果，则查询测试点，代码相同，作业优先级高于题目。
        if (ObjectUtils.isNotEmpty(judge.getCId()) && judge.getCId() > 0) {
            Contest contest = problemCacheService.contestStaticSimpleInfoCache(judge.getCId());
            finalCodeShare = contest.getCodeShare() || perms.contains("judge:view:all") || Objects.equals(uid, judge.getUId());
            finalOpenCase = contest.getCodeShare() || perms.contains("judge:view:all");
        } else {
            finalOpenCase = judge.getOpenCaseResult() || perms.contains("judge:view:all");
            finalCodeShare = judge.getCodeShare() || perms.contains("judge:view:all") || Objects.equals(uid, judge.getUId());
        }
        if (finalOpenCase) {
            cases = judgeMapper.getJudgeCasesBySubmitId(submitId);
        }
        if (!finalCodeShare) {
            judge.setCode("");
        }
        // 权限校验
        if (!finalCodeShare && !Objects.equals(uid, judge.getUId())) {
            // 若请求URL包含contestId 检查是否有权限访问比赛(包含权限检验)
            if (ObjectUtils.isNotEmpty(judge.getCId()) && judge.getCId() > 0) {
                problemCacheService.contestAccessCheck(judge.getCId(), uid);
            } else {
                problemCacheService.problemAccessCheck(judge.getPId(), uid);
            }
        }
        // 是否是远程判题
        Problem problem = problemCacheService.problemPermissionCache(judge.getPId());
        boolean isRemote = problem.getIsRemote();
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
                .setOpenCase(finalOpenCase)
                .setCodeShare(finalCodeShare)
                .setIsRemote(isRemote)
                .setCode(judge.getCode())
                .setErrorMessage(judge.getErrorMessage())
                .setTestcase(testCaseVOList);
    }
}
