package com.doj.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.AuthConstants;
import com.doj.constant.Constants;
import com.doj.constant.ContestConstants;
import com.doj.constant.ProblemConstants;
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
import com.doj.pojo.dto.SubmitJudgeDTO;
import com.doj.pojo.dto.ToJudgeDTO;
import com.doj.pojo.mapper.ContestMapper;
import com.doj.pojo.mapper.ProblemMapper;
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
        if (ObjectUtils.isNotEmpty(judgeDto.getCid())) {
            Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                    .eq(Contest::getId, judgeDto.getCid())
                    .select(Contest::getAuth)
                    .select(Contest::getStartTime)
                    .select(Contest::getEndTime));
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
                .select(Problem::getAuth)
                .select(Problem::getType)
                .select(Problem::getJudgeMode)
                .eq(Problem::getId, judgeDto.getPid()));
        if (!Objects.equals(problem.getAuth(), ProblemConstants.PROBLEM_AUTH_PUBLIC) && !perm.contains("judge:submit:all")) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED);
        }
        // 正在开发中的功能不支持提交
        if (problem.getType() == ProblemConstants.PROBLEM_TYPE_OI) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED, "OI模式正在开发中，暂不支持提交");
        }
        if(Objects.equals(problem.getJudgeMode(), ProblemConstants.PROBLEM_JUDGE_MODE_SPJ) || Objects.equals(problem.getJudgeMode(), ProblemConstants.PROBLEM_JUDGE_MODE_INTERACTIVE)){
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
        ToJudgeDTO toJudgeDTO = new ToJudgeDTO()
                .setJudge(judge)
                .setToken(judgeToken)
                .setRemoteJudgeProblem(null)
                .setIsHasSubmitIdRemoteReJudge(false)
                .setUsername(null)
                .setPassword(null)
                .setJudgeServerIp(null)
                .setJudgeServerPort(null);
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
    public Judge rejudge(List<Long> submitIds) {
        List<Judge> judges = judgeEntityService.getBaseMapper().selectByIds(submitIds);
        judges.removeIf(Objects::isNull);
        if (judges.isEmpty()) {
            throw new APIException(JudgeStatusEnum.JUDGE_NOT_FOUND);
        }
        List<Long> pidList= new ArrayList<>();
        List<Long> uidList= new ArrayList<>();
        List<Long> cidList= new ArrayList<>();
        for (Judge judge : judges) {
            judge.setStatus(Constants.Judge.STATUS_PENDING.getStatus());
            judge.setScore(0);
            judge.setTime(0);
            judge.setMemory(0);
            judge.setErrorMessage("");
            judge.setJudger(null);
            judge.setUpdateTime(new Date());
            pidList.add(judge.getPId());
            uidList.add(judge.getUId());
            cidList.add(judge.getCid());
        }
        
        return null;
    }
}