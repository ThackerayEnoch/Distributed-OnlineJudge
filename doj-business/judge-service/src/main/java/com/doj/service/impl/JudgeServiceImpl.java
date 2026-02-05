package com.doj.service.impl;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.doj.cache.CacheService;
import com.doj.constant.*;
import com.doj.dao.JudgeEntityService;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.enums.impl.JudgeStatusEnum;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.model.ResultData;
import com.doj.pojo.domain.*;
import com.doj.pojo.dto.CodeEditDTO;
import com.doj.pojo.dto.ProblemStatisticsDTO;
import com.doj.pojo.dto.RejudgeDTO;
import com.doj.pojo.dto.SubmitJudgeDTO;
import com.doj.pojo.dto.ToJudgeDTO;
import com.doj.pojo.mapper.*;
import com.doj.pojo.vo.ContestProblemVO;
import com.doj.pojo.vo.ContestVO;
import com.doj.service.JudgeMQSender;
import com.doj.service.JudgeService;
import com.doj.service.OperationLogService;
import com.doj.util.AuthUtils;
import com.doj.utils.IpUtils;
import com.doj.utils.JudgeAccessUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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

    private final ContestMapper contestMapper;
    private final JudgeMQSender judgeMQSender;
    private final JudgeAccessUtil judgeAccessUtil;
    private final JudgeEntityService judgeEntityService;
    private final ContestSolvedProblemMapper contestSolvedProblemMapper;
    private final RedisTemplate<String, ContestRecord> redisTemplate;
    private final UserSolvedProblemMapper userSolvedProblemMapper;
    private final ProblemStatisticsMapper problemStatisticsMapper;
    private final ContestRecordMapper contestRecordMapper;
    private final ContestProblemMapper contestProblemMapper;
    private final JudgeCaseMapper judgeCaseMapper;
    private final CacheService cacheService;
    private final OperationLogService operationLogService;
    @Value("${judge.token}")
    private String judgeToken;


    @Override
    public Long submitProblemJudge(SubmitJudgeDTO judgeDto, HttpServletRequest request) {
        // 合法性检查
        judgeAccessUtil.validateSubmissionInfo(judgeDto);
        // 获取用户ID
        Long uid = AuthUtils.getLoginUserId();
        // 数据库查询用户信息和获取请求Request
        String nickname = cacheService.getUserNickname(uid);
        Problem problem = cacheService.getProblemSimpleStaticInfo(judgeDto.getPid());
        // 构建Judge实体
        Judge judge = new Judge()
                .setPId(judgeDto.getPid())
                .setUId(uid)
                .setCid(judgeDto.getCid())
                .setGid(judgeDto.getGid())
                .setDisplayPid(problem.getDisplayId())
                .setNickname(nickname)
                .setStatus(Constants.Judge.STATUS_PENDING.getStatus())
                .setShare(problem.getCodeShare())
                .setIsRejudge(false)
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
        if (judge.getCid() > 0) {
            // 初始化比赛记录
            initContestRecord(judge);
        }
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
        if (judgeDto.getIsRemote()) {
            toJudgeDTO.setRemoteJudgeProblem(problem.getDisplayId());
            if (!cacheService.hasRemoteJudgeAccount(problem.getDisplayId().split("-")[0])) {
                throw new APIException(JudgeStatusEnum.REMOTE_JUDGE_ACCOUNT_NOT_AVAILABLE);
            }
            judgeMQSender.sendRemoteJudgeWaitingRequest(toJudgeDTO);
            return judge.getSubmitId();
        }
        // 发送评测任务
        judgeMQSender.sendJudgeRequest(toJudgeDTO);
        return judge.getSubmitId();
    }

    public void initContestRecord(Judge judge) {
        long time = DateUtil.between(cacheService.getContestTime(judge.getCid()).getStartTime(), judge.getCreateTime(), DateUnit.SECOND);
        ContestRecord contestRecord = ContestRecord.builder()
                .contestId(judge.getCid())
                .problemId(judge.getPId())
                .userId(judge.getUId())
                .cpid(cacheService.getProblemInContestDisplayId(judge.getCid(), judge.getPId()))
                .submitId(judge.getSubmitId())
                .displayId(judge.getDisplayPid())
                .nickname(judge.getNickname())
                .status(JudgeConstants.PENDING)
                .submitTime(judge.getCreateTime())
                .time((int) time)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        contestRecordMapper.insert(contestRecord);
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
        judgeJson.put("queueSize",cacheService.getJudgeQueueSize());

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
        // Map to store the counts for each ProblemID
        Map<Long, Map<String, Integer>> problemStatusCounts = new HashMap<>();
        for (Judge judge : judges) {
            // 获取全局统计
            Long problemId = judge.getPId();
            Integer status = judge.getStatus();
            problemStatusCounts.putIfAbsent(problemId, new HashMap<>());
            Map<String, Integer> statusCounts = problemStatusCounts.get(problemId);
            statusCounts.put("submissionCount", statusCounts.getOrDefault("submissionCount", 0) + 1);
            switch (status) {
                case JudgeConstants.ACCEPTED ->
                        statusCounts.put("ac_count", statusCounts.getOrDefault("ac_count", 0) + 1);
                case JudgeConstants.WRONG_ANSWER ->
                        statusCounts.put("wa_count", statusCounts.getOrDefault("wa_count", 0) + 1);
                case JudgeConstants.TIME_LIMIT_EXCEEDED ->
                        statusCounts.put("tle_count", statusCounts.getOrDefault("tle_count", 0) + 1);
                case JudgeConstants.MEMORY_LIMIT_EXCEEDED ->
                        statusCounts.put("mle_count", statusCounts.getOrDefault("mle_count", 0) + 1);
                case JudgeConstants.RUNTIME_ERROR ->
                        statusCounts.put("re_count", statusCounts.getOrDefault("re_count", 0) + 1);
                case JudgeConstants.COMPILE_ERROR ->
                        statusCounts.put("ce_count", statusCounts.getOrDefault("ce_count", 0) + 1);
                default -> statusCounts.put("other_count", statusCounts.getOrDefault("other_count", 0) + 1);
            }
            // 更新判题状态
            judge.setStatus(Constants.Judge.STATUS_PENDING.getStatus());
            judge.setScore(0);
            judge.setTime(0);
            judge.setMemory(0);
            judge.setErrorMessage("");
            judge.setJudger(null);
            judge.setUpdateTime(new Date());
            judge.setIsRejudge(true);
            ToJudgeDTO toJudgeDTO = ToJudgeDTO.builder()
                    .judge(judge)
                    .token(judgeToken)
                    .remoteJudgeProblem(judge.getDisplayPid())
                    .isHasSubmitIdRemoteReJudge(ObjectUtils.isNotEmpty(judge.getVjudgeSubmitId()))
                    .username(judge.getVjudgeUsername())
                    .password(judge.getVjudgePassword())
                    .judgeServerIp(null)
                    .judgeServerPort(null)
                    .build();
            toJudges.add(toJudgeDTO);
        }
        List<ProblemStatisticsDTO> statues = problemStatusCounts.entrySet().stream()
                .map(entry -> {
                    Long problemId = entry.getKey();
                    Map<String, Integer> counts = entry.getValue();
                    return new ProblemStatisticsDTO(
                            problemId,
                            counts.getOrDefault("ac_count", 0),
                            counts.getOrDefault("wa_count", 0),
                            counts.getOrDefault("tle_count", 0),
                            counts.getOrDefault("mle_count", 0),
                            counts.getOrDefault("re_count", 0),
                            counts.getOrDefault("ce_count", 0),
                            counts.getOrDefault("submissionCount", 0),
                            counts.getOrDefault("other_count", 0)
                    );
                })
                .toList();
        for (ProblemStatisticsDTO statisticsDTO : statues) {
            problemStatisticsMapper.rejudgeUpdateProblemStatistics(statisticsDTO);
        }
        List<Long> submitIds = judges.stream().map(Judge::getSubmitId).toList();
        judgeEntityService.getBaseMapper().update(new LambdaUpdateWrapper<Judge>()
                .set(Judge::getStatus, Constants.Judge.STATUS_PENDING.getStatus())
                .set(Judge::getScore, 0)
                .set(Judge::getTime, 0)
                .set(Judge::getMemory, 0)
                .set(Judge::getErrorMessage, "")
                .set(Judge::getJudger, "")
                .set(Judge::getUpdateTime, new Date())
                .in(Judge::getSubmitId, submitIds));
        contestRecordMapper.update(new LambdaUpdateWrapper<ContestRecord>()
                .set(ContestRecord::getStatus, JudgeConstants.PENDING)
                .in(ContestRecord::getSubmitId, submitIds));
        judgeCaseMapper.delete(new LambdaQueryWrapper<JudgeCase>()
                .in(JudgeCase::getSubmitId, submitIds));
        for (ToJudgeDTO toJudgeDTO : toJudges) {
            if (toJudgeDTO.getIsHasSubmitIdRemoteReJudge()) {
                if (!cacheService.hasRemoteJudgeAccount(toJudgeDTO.getJudge().getDisplayPid().split("-")[0])) {
                    continue;
                }
                // 远程判题提交失败或等待超时未判题需要重新提交
                if (toJudgeDTO.getJudge().getStatus() == JudgeConstants.PENDING) {
                    toJudgeDTO.setIsHasSubmitIdRemoteReJudge(false);
                    toJudgeDTO.getJudge().setIsRejudge(false);
                }
                judgeMQSender.sendRemoteJudgeWaitingRequest(toJudgeDTO);
            } else {
                judgeMQSender.sendJudgeRequest(toJudgeDTO);
            }
        }
        String title = "", targetType = "", content = AuthUtils.getLoginUser().getNickname();
        Long targetId = null;
        switch (dto.getType()) {
            case "contest":
                title = "比赛重判";
                targetType = "CONTEST";
                targetId = dto.getContestId();
                content += " 重判了比赛ID为 " + dto.getContestId() + " 的所有提交";
                break;
            case "contestProblem":
                title = "比赛题目重判";
                targetType = "CONTEST_PROBLEM";
                targetId = dto.getContestId();
                content += " 重判了比赛ID为 " + dto.getContestId() + " 题目ID为 " + dto.getProblemId() + " 的所有提交";
                break;
            case "problem":
                title = "题目重判";
                targetType = "PROBLEM";
                targetId = dto.getProblemId();
                content += " 重判了题目ID为 " + dto.getProblemId() + " 的所有提交";
                break;
            case "submitId":
                title = "提交重判";
                targetType = "SUBMIT";
                targetId = dto.getSubmitId();
                content += " 重判了提交ID为 " + dto.getSubmitId() + " 的提交";
                break;
            default:
        }
        operationLogService.simpleRecordOperation(OperationType.REJUDGE, title, targetId, targetType, new Date(), content);
        return "重判成功";
    }

    @Override
    public List<Judge> contestRejudge(RejudgeDTO dto) {
        if (ObjectUtils.isEmpty(dto.getContestId()) || dto.getContestId() == 0) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST, "比赛ID无效");
        }
        boolean exists = contestMapper.exists(new LambdaQueryWrapper<Contest>()
                .eq(Contest::getId, dto.getContestId()));
        if (!exists) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
        }
        // 清除redis缓存头为ContestRecord
        String key = "contest:records:" + dto.getContestId();
        redisTemplate.delete(key);
        List<Judge> judges = judgeEntityService.getBaseMapper().selectList(new LambdaQueryWrapper<Judge>()
                .eq(Judge::getCid, dto.getContestId())
                .orderByAsc(Judge::getSubmitId));
        // 清除作业题目记录和作业用户题目记录
        contestSolvedProblemMapper.delete(new LambdaQueryWrapper<ContestSolvedProblem>()
                .eq(ContestSolvedProblem::getContestId, dto.getContestId()));
        return judges;
    }

    @Override
    public List<Judge> contestProblemRejudge(RejudgeDTO dto) {
        if (ObjectUtils.isEmpty(dto.getContestId()) || dto.getContestId() == 0) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST, "比赛ID无效");
        }
        boolean exists = contestMapper.exists(new LambdaQueryWrapper<Contest>()
                .eq(Contest::getId, dto.getContestId()));
        if (!exists) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
        }
        if (ObjectUtils.isEmpty(dto.getProblemId())) {
            throw new APIException(ProblemEnum.PROBLEM_NOT_FOUND, "题目ID不能为空");
        }
        // 清除redis缓存头为ContestRecord
        String key = "contest:records:" + dto.getContestId();
        redisTemplate.delete(key);
        List<Judge> judges = judgeEntityService.getBaseMapper().selectList(new LambdaQueryWrapper<Judge>()
                .eq(Judge::getCid, dto.getContestId())
                .eq(Judge::getPId, dto.getProblemId())
                .orderByAsc(Judge::getSubmitId));
        // 清除作业题目记录和作业用户题目记录
        contestSolvedProblemMapper.delete(new LambdaQueryWrapper<ContestSolvedProblem>()
                .eq(ContestSolvedProblem::getContestId, dto.getContestId())
                .eq(ContestSolvedProblem::getProblemId, dto.getProblemId()));
        return judges;
    }

    @Override
    public List<Judge> problemRejudge(RejudgeDTO dto) {
        if (ObjectUtils.isEmpty(dto.getProblemId())) {
            throw new APIException(ProblemEnum.PROBLEM_NOT_FOUND, "题目ID不能为空");
        }
        List<Judge> judges = judgeEntityService.getBaseMapper().selectList(new LambdaQueryWrapper<Judge>()
                .eq(Judge::getPId, dto.getProblemId())
                .ne(Judge::getCid, 0)
                .orderByAsc(Judge::getSubmitId));
        userSolvedProblemMapper.delete(new LambdaQueryWrapper<UserSolvedProblem>()
                .eq(UserSolvedProblem::getProblemId, dto.getProblemId()));
        return judges;
    }

    @Override
    public Judge submitIdRejudge(RejudgeDTO dto) {
        if (ObjectUtils.isEmpty(dto.getSubmitId())) {
            throw new APIException(JudgeStatusEnum.JUDGE_NOT_FOUND, "评测记录不存在");
        }
        Judge judge = judgeEntityService.getById(dto.getSubmitId());
        if (ObjectUtils.isEmpty(judge)) {
            throw new APIException(JudgeStatusEnum.JUDGE_NOT_FOUND, "评测记录不存在");
        }
        // 用户统计
        userSolvedProblemMapper.delete(new LambdaQueryWrapper<UserSolvedProblem>()
                .eq(UserSolvedProblem::getUserId, judge.getUId())
                .eq(UserSolvedProblem::getProblemId, judge.getPId()));
        if (judge.getCid() != 0) {
            // 比赛统计
            UpdateWrapper<ContestSolvedProblem> contestSolvedProblemUpdateWrapper = new UpdateWrapper<>();
            contestSolvedProblemUpdateWrapper
                    .eq("contest_id", judge.getCid())
                    .eq("problem_id", judge.getPId())
                    .setSql("total = total - 1");
            if (judge.getStatus() == JudgeConstants.ACCEPTED) {
                contestSolvedProblemUpdateWrapper.setSql("solved = solved - 1");
            }
            // 清除redis缓存头为ContestRecord
            String hashKey = "contest:records:" + dto.getContestId();
            String fieldKey = judge.getSubmitId().toString();
            redisTemplate.opsForHash().delete(hashKey, fieldKey);
            contestSolvedProblemMapper.update(contestSolvedProblemUpdateWrapper);
        }
        return judge;
    }

    @Override
    public List<ContestVO> getContestList(String content) {
        return contestMapper.searchContest(content);
    }

    @Override
    public List<ContestProblemVO> getContestProblemList(Long contestId) {
        return contestProblemMapper.getContestProblem(contestId);
    }
    
    @Override
    public ResultData<CodeEditDTO> getCodeBySubmitId(Long submitId) {
        // 获取提交记录
        Judge judge = judgeEntityService.getById(submitId);
        if (judge == null) {
            return ResultData.fail(CommonStatusEnum.NOT_FOUND.getCode(), "提交记录不存在");
        }
        
        // 获取当前用户ID
        Long currentUserId = AuthUtils.getLoginUserId();
        
        // 验证权限：只能获取自己的代码或有管理员权限
        if (!judge.getUId().equals(currentUserId)) {
            // 检查是否有权限查看他人代码（例如管理员）
            // 这里可以根据实际需求添加权限判断
            // 如果代码是公开分享的，也可以查看
            if (!Boolean.TRUE.equals(judge.getShare())) {
                return ResultData.fail(CommonStatusEnum.ACCESS_DENIED.getCode(), "无权限查看该提交代码");
            }
        }
        
        // 构建返回对象
        CodeEditDTO codeEditDTO = new CodeEditDTO()
                .setSubmitId(judge.getSubmitId())
                .setPid(judge.getPId())
                .setLanguage(judge.getLanguage())
                .setCode(judge.getCode())
                .setStatus(judge.getStatus())
                .setSubmitTime(DateUtil.format(judge.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
        
        return ResultData.ok(codeEditDTO);
    }
    
    @Override
    public ResultData<CodeEditDTO> getLastSubmissionCode(Long pid, Long cid) {
        // 获取当前用户ID
        Long currentUserId = AuthUtils.getLoginUserId();
        
        // 查询用户在该题目的最后一次提交
        LambdaQueryWrapper<Judge> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Judge::getUId, currentUserId)
                .eq(Judge::getPId, pid);
        
        // 如果指定了比赛ID，则只查询该比赛的提交
        if (cid != null && cid > 0) {
            queryWrapper.eq(Judge::getCid, cid);
        }
        
        queryWrapper.orderByDesc(Judge::getCreateTime)
                .last("LIMIT 1");
        
        Judge judge = judgeEntityService.getBaseMapper().selectOne(queryWrapper);
        
        if (judge == null) {
            return ResultData.fail(CommonStatusEnum.NOT_FOUND.getCode(), "暂无提交记录");
        }
        
        // 构建返回对象
        CodeEditDTO codeEditDTO = new CodeEditDTO()
                .setSubmitId(judge.getSubmitId())
                .setPid(judge.getPId())
                .setLanguage(judge.getLanguage())
                .setCode(judge.getCode())
                .setStatus(judge.getStatus())
                .setSubmitTime(DateUtil.format(judge.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
        
        return ResultData.ok(codeEditDTO);
    }
}