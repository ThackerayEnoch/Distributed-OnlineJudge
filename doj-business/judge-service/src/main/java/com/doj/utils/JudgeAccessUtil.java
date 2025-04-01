package com.doj.utils;

import cn.hutool.core.lang.Pair;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.ContestConstants;
import com.doj.constant.LanguageConstants;
import com.doj.constant.LanguageNumberConstants;
import com.doj.constant.ProblemConstants;
import com.doj.dao.ProblemCacheService;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.enums.impl.JudgeStatusEnum;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.pojo.domain.Contest;
import com.doj.pojo.domain.ContestUser;
import com.doj.pojo.domain.GroupUser;
import com.doj.pojo.domain.Problem;
import com.doj.pojo.dto.SubmitJudgeDTO;
import com.doj.pojo.mapper.ContestMapper;
import com.doj.pojo.mapper.ContestUserMapper;
import com.doj.pojo.mapper.GroupUserMapper;
import com.doj.pojo.mapper.ProblemMapper;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 代码评判服务合法性检查
 *
 * @author ThackerayEnoch
 * @since 2025/3/11 11:39
 */
@Component
@RequiredArgsConstructor
public class JudgeAccessUtil {
    private final ContestMapper contestMapper;
    private final ProblemMapper problemMapper;
    private final ContestUserMapper contestUserMapper;
    private final GroupUserMapper groupUserMapper;
    private final ProblemCacheService problemCacheService;

    public void validateSubmissionInfo(SubmitJudgeDTO judgeDto) {
        Long uid = AuthUtils.getLoginUserId();
        Set<String> perm = AuthUtils.getLoginUserPerms();
        if (ObjectUtils.isEmpty(uid)) {
            throw new APIException(CommonStatusEnum.UNAUTHORIZED, "无效Token");
        }
        // 参数合法性检验
        if (ObjectUtils.isEmpty(judgeDto.getPid()) || ObjectUtils.isEmpty(judgeDto.getLanguage()) || ObjectUtils.isEmpty(judgeDto.getCode())) {
            throw new APIException(JudgeStatusEnum.PARAM_REQUIRED);
        }
        if (judgeDto.getCode().getBytes(StandardCharsets.UTF_8).length < 20) {
            throw new APIException(JudgeStatusEnum.INVALID_PARAM, "代码长度不能小于20");
        }
        if (judgeDto.getCode().getBytes(StandardCharsets.UTF_8).length > 65565) {
            throw new APIException(JudgeStatusEnum.INVALID_PARAM, "代码长度不能大于65565");
        }
        if (!LanguageConstants.getAllLanguages().contains(judgeDto.getLanguage())) {
            throw new APIException(JudgeStatusEnum.INVALID_PARAM, "不支持的语言");
        }
        if (judgeDto.getIsRemote()) {
            throw new APIException(JudgeStatusEnum.INVALID_PARAM, "远程判题正在开发中暂不支持提交");
        }
        // 权限校验，即用户有没有权限提交竞赛题目
        Pair<Boolean, APIException> result = problemCacheService.userAccessCheck(judgeDto.getPid(), judgeDto.getCid(), uid);
        if (!result.getKey()) {
            throw result.getValue();
        }
        // 比赛时间校验
        if (ObjectUtils.isNotEmpty(judgeDto.getCid()) && judgeDto.getCid() != 0) {
            Contest contest = problemCacheService.contestTimeCache(judgeDto.getCid());
            if(ObjectUtils.isEmpty(contest)){
                throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
            }
            long currentTime = System.currentTimeMillis();
            if(contest.getStartTime().after(new Date(currentTime))){
                throw new APIException(ContestStatusEnum.CONTEST_NOT_START);
            }
            if(contest.getEndTime().before(new Date(currentTime))){
                throw new APIException(ContestStatusEnum.CONTEST_HAS_ENDED);
            }
        }
        // 比赛提交语言校验
        List<Integer> lids = problemCacheService.getLanguages(judgeDto.getPid(), judgeDto.getCid());
        Integer languageId = LanguageNumberConstants.NAME_ID_MAP.get(judgeDto.getLanguage());
        if (ObjectUtils.isEmpty(languageId) || !lids.contains(languageId)) {
            throw new APIException(JudgeStatusEnum.INVALID_PARAM, "比赛不支持该语言");
        }
        // 题目权限校验，隐藏题目不支持普通用户提交，OI模式和特判和交互正在开发中，不支持提交
        Problem problem = problemMapper.selectOne(new LambdaQueryWrapper<Problem>()
                .select(Problem::getAuth, Problem::getType, Problem::getJudgeMode)
                .eq(Problem::getId, judgeDto.getPid()));
        if (!Objects.equals(problem.getAuth(), ProblemConstants.PROBLEM_AUTH_PUBLIC) && !perm.contains("judge:submit:all")) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED, "隐藏题目不支持提交");
        }
        // 正在开发中的功能不支持提交
        if (problem.getType() == ProblemConstants.PROBLEM_TYPE_OI) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED, "OI模式正在开发中，暂不支持提交");
        }
        if (Objects.equals(problem.getJudgeMode(), ProblemConstants.PROBLEM_JUDGE_MODE_SPJ) || Objects.equals(problem.getJudgeMode(), ProblemConstants.PROBLEM_JUDGE_MODE_INTERACTIVE)) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED, "特判和交互判题正在开发中，暂不支持提交");
        }
    }
}
