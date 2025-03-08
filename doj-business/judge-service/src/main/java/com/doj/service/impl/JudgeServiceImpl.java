package com.doj.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.doj.constant.*;
import com.doj.dao.JudgeEntityService;
import com.doj.dao.JudgeServerEntityService;
import com.doj.dao.UserInfoEntityService;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.enums.impl.JudgeStatusEnum;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.model.ResultData;
import com.doj.pojo.domain.*;
import com.doj.pojo.dto.RejudgeDTO;
import com.doj.pojo.dto.SubmitJudgeDTO;
import com.doj.pojo.dto.ToJudgeDTO;
import com.doj.pojo.mapper.*;
import com.doj.service.JudgeMQSender;
import com.doj.service.JudgeService;
import com.doj.util.AuthUtils;
import com.doj.utils.IpUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 判题服务接口实现类
 *
 * @author ThackerayEnoch
 * @since 2025/1/10 15:26
 **/
@Service
@RequiredArgsConstructor
@Transactional
public class JudgeServiceImpl implements JudgeService {

    private static final Logger log = LoggerFactory.getLogger(JudgeServiceImpl.class);
    private final ContestMapper contestMapper;
    private final JudgeMQSender judgeMQSender;
    private final ProblemMapper problemMapper;
    private final JudgeEntityService judgeEntityService;
    private final UserInfoEntityService userInfoEntityService;
    private final ContestSolvedProblemMapper contestSolvedProblemMapper;
    private final ContestUserSolvedMapper contestUserSolvedMapper;
    private final UserSolvedProblemMapper userSolvedProblemMapper;
    private final ProblemStatisticsMapper problemStatisticsMapper;
    @Value("${judge.token}")
    private String judgeToken;


    @Override
    public ResultData<Judge> submitProblemJudge(SubmitJudgeDTO judgeDto, HttpServletRequest request) {
        Long uid = AuthUtils.getLoginUserId();
        Set<String> perm = AuthUtils.getLoginUserPerms();
        if (ObjectUtils.isEmpty(uid)) {
            throw new APIException(CommonStatusEnum.UNAUTHORIZED, "无效Token");
        }
        // 权限校验，即用户有没有权限提交竞赛题目
        if (ObjectUtils.isNotEmpty(judgeDto.getCid()) && judgeDto.getCid() != 0) {
            Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                    .eq(Contest::getId, judgeDto.getCid())
                    .select(Contest::getAuth, Contest::getStartTime, Contest::getEndTime));
            Date now = new Date();
            if (now.before(contest.getStartTime())) {
                throw new APIException(ContestStatusEnum.CONTEST_NOT_START);
            } else if (now.after(contest.getEndTime())) {
                throw new APIException(ContestStatusEnum.CONTEST_END);
            }
            if (!Objects.equals(contest.getAuth(), ContestConstants.CONTEST_AUTH_PUBLIC) && !perm.contains("judge:submit:all")) {
                throw new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED);
            }
        }
        // 题目权限校验，隐藏题目不支持普通用户提交，OI模式和特判和交互正在开发中，不支持提交
        Problem problem = problemMapper.selectOne(new LambdaQueryWrapper<Problem>()
                .select(Problem::getAuth, Problem::getType, Problem::getJudgeMode)
                .eq(Problem::getId, judgeDto.getPid()));
        if (!Objects.equals(problem.getAuth(), ProblemConstants.PROBLEM_AUTH_PUBLIC) && !perm.contains("judge:submit:all")) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED);
        }
        // 正在开发中的功能不支持提交
        if (problem.getType() == ProblemConstants.PROBLEM_TYPE_OI) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED, "OI模式正在开发中，暂不支持提交");
        }
        if (Objects.equals(problem.getJudgeMode(), ProblemConstants.PROBLEM_JUDGE_MODE_SPJ) || Objects.equals(problem.getJudgeMode(), ProblemConstants.PROBLEM_JUDGE_MODE_INTERACTIVE)) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED, "特判和交互判题正在开发中，暂不支持提交");
        }

        // 数据库查询用户信息和获取请求Request
        UserInfo userInfo = userInfoEntityService.getBaseMapper().selectOne(new LambdaQueryWrapper<UserInfo>()
                .select(UserInfo::getNickname)
                .eq(UserInfo::getId, uid));
        // 构建Judge实体
        Judge judge = new Judge()
                .setPId(judgeDto.getPid())
                .setUId(uid)
                .setCid(judgeDto.getCid())
                .setGid(judgeDto.getGid())
                .setDisplayPid("P" + judgeDto.getPid())
                .setNickname(userInfo.getNickname())
                .setStatus(Constants.Judge.STATUS_PENDING.getStatus())
                .setShare(false)
                .setTime(0)
                .setMemory(0)
                .setLength(judgeDto.getCode().getBytes(StandardCharsets.UTF_8).length)
                .setCode(judgeDto.getCode())
                .setLanguage(judgeDto.getLanguage())
                .setIp(IpUtils.getUserIpAddr(request))
                .setCreateTime(new Date())
                .setUpdateTime(new Date());
        // 保存到数据库
        judgeEntityService.save(judge);
        // 构建ToJudgeDTO

        ToJudgeDTO toJudgeDTO = ToJudgeDTO.builder()
                .judge(judge)
                .token(judgeToken)
                .remoteJudgeProblem(null)
                .isHasSubmitIdRemoteReJudge(false)
                .username(null)
                .password(null)
                .judgeServerIp(null)
                .judgeServerPort(null)
                .build();
        // 发送评测任务
        judgeMQSender.sendJudgeRequest(toJudgeDTO);
        return null;
    }

    @Override
    public ResultData<JSONObject> getJudgeStatus(Long submitId) {
        Judge judge = judgeEntityService.getById(submitId);
        if (judge == null) {
            return new ResultData<>(CommonStatusEnum.NOT_FOUND, "未找到评测记录");
        }
        JSONObject judgeJson = new JSONObject();
        judgeJson.put("submitId", judge.getSubmitId());
        judgeJson.put("status", judge.getStatus());
        judgeJson.put("time", judge.getTime());
        judgeJson.put("memory", judge.getMemory());
        judgeJson.put("score", judge.getScore());
        judgeJson.put("judger", judge.getJudger());

        return new ResultData<>(CommonStatusEnum.SUCCESS, "查询成功", judgeJson);
    }

    @Override
    public String rejudge(RejudgeDTO dto) {
        List<Judge> judges = new ArrayList<>();
        switch (dto.getType()) {
            case "contest" -> judges = contestRejudge(dto);
            case "contestProblem" -> judges = contestProblemRejudge(dto);
            case "problem" -> judges = problemRejudge(dto);
            case "submitId" -> judges.add(submitIdRejudge(dto));
            default -> throw new APIException(JudgeStatusEnum.REJUDGE_TYPE_NOT_SUPPORT);
        }
        judges.removeIf(Objects::isNull);
        if (judges.isEmpty()) {
            throw new APIException(JudgeStatusEnum.JUDGE_NOT_FOUND);
        }
        List<ToJudgeDTO> toJudges = new ArrayList<>();
        for (Judge judge : judges) {
            judge.setStatus(Constants.Judge.STATUS_PENDING.getStatus());
            judge.setScore(0);
            judge.setTime(0);
            judge.setMemory(0);
            judge.setErrorMessage("");
            judge.setJudger(null);
            judge.setUpdateTime(new Date());
            ToJudgeDTO toJudgeDTO = ToJudgeDTO.builder()
                    .judge(judge)
                    .token(judgeToken)
                    .remoteJudgeProblem(null)
                    .isHasSubmitIdRemoteReJudge(false)
                    .username(null)
                    .password(null)
                    .judgeServerIp(null)
                    .judgeServerPort(null)
                    .isRejudge(true)
                    .build();
            toJudges.add(toJudgeDTO);
        }
        judgeEntityService.updateBatchById(judges, judges.size());
        for (ToJudgeDTO toJudgeDTO : toJudges) {
            judgeMQSender.sendJudgeRequest(toJudgeDTO);
        }
        return "重判成功";
    }

    @Override
    public List<Judge> contestRejudge(RejudgeDTO dto) {
        if (ObjectUtils.isEmpty(dto.getContestId()) || dto.getContestId() == 0) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST, "比赛ID无效");
        }
        Contest contest = contestMapper.selectById(dto.getContestId());
        if (ObjectUtils.isEmpty(contest)) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
        }
        List<Judge> judges = judgeEntityService.getBaseMapper().selectList(new LambdaQueryWrapper<Judge>()
                .eq(Judge::getCid, dto.getContestId()));
        // 清除作业题目记录和作业用户题目记录
        contestSolvedProblemMapper.delete(new LambdaQueryWrapper<ContestSolvedProblem>()
                .eq(ContestSolvedProblem::getContestId, dto.getContestId()));
        contestUserSolvedMapper.delete(new LambdaQueryWrapper<ContestUserSolved>()
                .eq(ContestUserSolved::getContestId, dto.getContestId()));
        return judges;
    }

    @Override
    public List<Judge> contestProblemRejudge(RejudgeDTO dto) {
        if (ObjectUtils.isEmpty(dto.getContestId()) || dto.getContestId() == 0) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST, "比赛ID无效");
        }
        Contest contest = contestMapper.selectById(dto.getContestId());
        if (ObjectUtils.isEmpty(contest)) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
        }
        if (ObjectUtils.isEmpty(dto.getProblemId())) {
            throw new APIException(ProblemEnum.PROBLEM_NOT_FOUND, "题目ID不能为空");
        }
        List<Judge> judges = judgeEntityService.getBaseMapper().selectList(new LambdaQueryWrapper<Judge>()
                .eq(Judge::getCid, dto.getContestId())
                .eq(Judge::getPId, dto.getProblemId()));
        // 清除作业题目记录和作业用户题目记录
        contestSolvedProblemMapper.delete(new LambdaQueryWrapper<ContestSolvedProblem>()
                .eq(ContestSolvedProblem::getContestId, dto.getContestId())
                .eq(ContestSolvedProblem::getProblemId, dto.getProblemId()));
        contestUserSolvedMapper.delete(new LambdaQueryWrapper<ContestUserSolved>()
                .eq(ContestUserSolved::getContestId, dto.getContestId())
                .eq(ContestUserSolved::getProblemId, dto.getProblemId()));
        return judges;
    }

    @Override
    public List<Judge> problemRejudge(RejudgeDTO dto) {
        if (ObjectUtils.isEmpty(dto.getProblemId())) {
            throw new APIException(ProblemEnum.PROBLEM_NOT_FOUND, "题目ID不能为空");
        }
        List<Judge> judges = judgeEntityService.getBaseMapper().selectList(new LambdaQueryWrapper<Judge>()
                .eq(Judge::getPId, dto.getProblemId())
                .ne(Judge::getCid, 0));
        userSolvedProblemMapper.delete(new LambdaQueryWrapper<UserSolvedProblem>()
                .eq(UserSolvedProblem::getProblemId, dto.getProblemId()));
        return judges;
    }

    @Override
    public Judge submitIdRejudge(RejudgeDTO dto) {
        if (ObjectUtils.isEmpty(dto.getSubmitId())) {
            throw new APIException(JudgeStatusEnum.JUDGE_NOT_FOUND, "评测记录不存在");
        }
        // 由判题机进行比赛题目AC记录，比赛用户AC记录，以及用户AC记录的重建。
        Judge judge = judgeEntityService.getBaseMapper().selectById(dto.getSubmitId());
        if (judge.getCid() != 0) {
            Contest contest = contestMapper.selectById(judge.getCid());
            if (ObjectUtils.isEmpty(contest)) {
                throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
            }
            List<Judge> judges = judgeEntityService.getBaseMapper().selectList(new LambdaQueryWrapper<Judge>()
                    .eq(Judge::getCid, judge.getCid())
                    .eq(Judge::getPId, judge.getPId())
                    .eq(Judge::getUId, judge.getUId())
                    .orderByAsc(Judge::getSubmitId));
            long total = 0;
            boolean ac = false;
            for (Judge j : judges) {
                total++;
                if (j.getSubmitId().equals(judge.getSubmitId())) {
                    ac = true;
                    break;
                }
            }
            contestSolvedProblemMapper.update(new LambdaUpdateWrapper<ContestSolvedProblem>()
                    .eq(ContestSolvedProblem::getContestId, judge.getCid())
                    .eq(ContestSolvedProblem::getProblemId, judge.getPId())
                    .setSql("total = total - " + total)
                    .setSql("solved = solved - " + (ac ? 1 : 0)));
            contestUserSolvedMapper.update(new LambdaUpdateWrapper<ContestUserSolved>()
                    .eq(ContestUserSolved::getContestId, judge.getCid())
                    .eq(ContestUserSolved::getProblemId, judge.getPId())
                    .eq(ContestUserSolved::getUserId, judge.getUId())
                    .set(ContestUserSolved::getSolvedTime, null)
                    .set(ContestUserSolved::getIsSolved, false)
                    .set(ContestUserSolved::getSolvedSubmitId, null)
                    .set(ContestUserSolved::getTries, 0)
                    .set(ContestUserSolved::getPenalty, 0)
                    .set(ContestUserSolved::getScore, 0));
        } else {
            List<Judge> judges = judgeEntityService.getBaseMapper().selectList(new LambdaQueryWrapper<Judge>()
                    .eq(Judge::getPId, judge.getPId())
                    .eq(Judge::getUId, judge.getUId())
                    .orderByAsc(Judge::getSubmitId));
            long total = 0;
            boolean ac = false;
            long wa = 0;
            long tle = 0;
            long mle = 0;
            long re = 0;
            long ce = 0;
            long other = 0;
            for (Judge j : judges) {
                total++;
                if (j.getStatus() == JudgeConstants.ACCEPTED) {
                    ac = true;
                    break;
                }
                switch (j.getStatus()) {
                    case JudgeConstants.WRONG_ANSWER -> wa++;
                    case JudgeConstants.TIME_LIMIT_EXCEEDED -> tle++;
                    case JudgeConstants.MEMORY_LIMIT_EXCEEDED -> mle++;
                    case JudgeConstants.RUNTIME_ERROR -> re++;
                    case JudgeConstants.COMPILE_ERROR -> ce++;
                    default -> other++;
                }
            }
            userSolvedProblemMapper.update(new LambdaUpdateWrapper<UserSolvedProblem>()
                    .eq(UserSolvedProblem::getUserId, judge.getUId())
                    .eq(UserSolvedProblem::getProblemId, judge.getPId())
                    .set(UserSolvedProblem::getSolvedTime, null)
                    .set(UserSolvedProblem::getIsSolved, false)
                    .set(UserSolvedProblem::getSubmitId, null)
                    .set(UserSolvedProblem::getScore, 0));
            problemStatisticsMapper.update(new LambdaUpdateWrapper<ProblemStatistics>()
                    .eq(ProblemStatistics::getProblemId, judge.getPId())
                    .setSql("submission_count = submission_count - " + total)
                    .setSql("ac_count = ac_count - " + (ac ? 1 : 0))
                    .setSql("wa_count = wa_count - " + wa)
                    .setSql("tle_count = tle_count - " + tle)
                    .setSql("mle_count = mle_count - " + mle)
                    .setSql("re_count = re_count - " + re)
                    .setSql("ce_count = ce_count - " + ce)
                    .setSql("other_count = other_count - " + other));
        }
        return judge;
    }
}