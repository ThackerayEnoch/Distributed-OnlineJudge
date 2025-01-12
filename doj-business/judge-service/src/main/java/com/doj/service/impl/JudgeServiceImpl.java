package com.doj.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import com.doj.constant.AuthConstants;
import com.doj.constant.Constants;
import com.doj.dao.JudgeEntityService;
import com.doj.dao.JudgeServerEntityService;
import com.doj.dao.UserInfoEntityService;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.JudgeStatusEnum;
import com.doj.model.ResultData;
import com.doj.pojo.domain.Judge;
import com.doj.pojo.domain.JudgeServer;
import com.doj.pojo.domain.UserInfo;
import com.doj.pojo.dto.SubmitJudgeDTO;
import com.doj.pojo.dto.ToJudgeDTO;
import com.doj.service.JudgeMQSender;
import com.doj.service.JudgeService;
import com.doj.utils.IpUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * 判题服务接口实现类
 *
 * @author ThackerayEnoch
 * @since 2025/1/10 15:26
 **/
@Service

public class JudgeServiceImpl implements JudgeService {

    private static final Logger log = LoggerFactory.getLogger(JudgeServiceImpl.class);
    private final RedisTemplate<String, String> redisTemplate;
    @Value("${judge.token}")
    private String judgeToken;
    private JudgeMQSender judgeMQSender;
    private JudgeEntityService judgeEntityService;
    private UserInfoEntityService userInfoEntityService;
    private JudgeServerEntityService judgeServerEntityService;

    // 构造器注入方式，配合 @Value
    public JudgeServiceImpl(
            @Value("${judge.token}") String judgeToken,
            JudgeMQSender judgeMQSender,
            JudgeEntityService judgeEntityService,
            UserInfoEntityService userInfoEntityService,
            JudgeServerEntityService judgeServerEntityService,
            RedisTemplate<String, String> redisTemplate) {
        this.judgeToken = judgeToken;
        this.judgeMQSender = judgeMQSender;
        this.judgeEntityService = judgeEntityService;
        this.userInfoEntityService = userInfoEntityService;
        this.judgeServerEntityService = judgeServerEntityService;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public ResultData<Judge> submitProblemJudge(SubmitJudgeDTO judgeDto, HttpServletRequest request) {
        // 获取请求头中的token
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // 从redis中根据获取含有用户数据的JSON字符串
        System.out.println("token: " + token);
        String userJson = redisTemplate.opsForValue().get("login_token:" + token);
        if (userJson == null) {
            return new ResultData<>(JudgeStatusEnum.INVALID_TOKEN, "无效token");
        }
        // 解析JSON字符串获取用户ID
        Integer uid;
        try {
            Map<String, Object> userMap = JSON.parseObject(userJson, Map.class);
            uid = (Integer) userMap.get("uid");
            if (uid == null) {
                return new ResultData<>(JudgeStatusEnum.TOKEN_EXPIRED, "token已过期");
            }
        } catch (JSONException e) {
            log.atError().log("JSON解析异常:{}", e.getMessage());
            return new ResultData<>(CommonStatusEnum.INTERNAL_SERVER_ERROR, "服务器内部错误");
        }
        // 数据库查询用户信息和获取请求Request
        UserInfo userInfo = userInfoEntityService.getById(uid);
        // 构建Judge实体
        Judge judge = new Judge()
                .setPId(judgeDto.getPid())
                .setUId(Long.valueOf(uid))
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
        // 临时选择第一个评测服务器
        JudgeServer judgeServer = judgeServerEntityService.list().get(0);
        // 构建ToJudgeDTO
        ToJudgeDTO toJudgeDTO = new ToJudgeDTO()
                .setJudge(judge)
                .setToken(judgeToken)
                .setRemoteJudgeProblem(null)
                .setIsHasSubmitIdRemoteReJudge(false)
                .setUsername(null)
                .setPassword(null)
                .setJudgeServerIp(judgeServer.getIp())
                .setJudgeServerPort(judgeServer.getPort());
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
        judgeJson.put("judger",judge.getJudger());

        return new ResultData<>(CommonStatusEnum.SUCCESS, "查询成功", judgeJson);
    }
}