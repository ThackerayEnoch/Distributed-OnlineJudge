package com.doj.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.doj.constant.AuthConstants;
import com.doj.constant.Constants;
import com.doj.domain.Problem;
import com.doj.domain.ProblemLanguage;
import com.doj.enums.impl.AuthStatusEnum;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.mapper.ProblemLanguageMapper;
import com.doj.mapper.ProblemMapper;
import com.doj.pojo.bo.AdminProblemBO;
import com.doj.pojo.dao.ProblemLanguageEntityMapper;
import com.doj.pojo.dto.AdminCreateProblemDTO;
import com.doj.pojo.dto.AdminCreateProblemFileDTO;
import com.doj.pojo.dto.AdminCreateProblemSampleDTO;
import com.doj.pojo.vo.AdminProblemsVO;
import com.doj.service.AdminProblemService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Admin里的题目管理部分Service实现类
 *
 * @author ThackerayEnoch
 * @since 2025/2/6 21:41
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminProblemServiceImpl implements AdminProblemService {

    private final ProblemLanguageEntityMapper problemLanguageEntityMapper;
    private final ProblemMapper problemMapper;
    private final RedisTemplate<String, String> redisTemplate;
    private final HttpServletRequest request;


    @Override
    public List<AdminProblemsVO> getAdminProblems(Integer offset) {
        List<AdminProblemBO> result = problemMapper.getAdminProblems(offset, 10);
        return result.stream()
                .map(adminProblemBO -> AdminProblemsVO.builder()
                        .id(adminProblemBO.getId())
                        .displayId(adminProblemBO.getDisplayId())
                        .title(adminProblemBO.getTitle())
                        .creator(adminProblemBO.getCreatedUser())
                        .createTime(adminProblemBO.getCreateTime())
                        .modifier(adminProblemBO.getModifiedUser())
                        .updateTime(adminProblemBO.getUpdateTime())
                        .status(adminProblemBO.getAuth())
                        .build())
                .collect(Collectors.toList());

    }

    @Override
    public Integer getAdminProblemsCount() {
        return problemMapper.getAdminProblemsCount();
    }

    @Override
    public String updateProblemStatus(Long id, Integer status) {
        LambdaUpdateWrapper<Problem> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Problem::getId, id)
                .set(Problem::getAuth, status);
        try {
            problemMapper.update(null, updateWrapper);
        } catch (EmptyResultDataAccessException e) {
            throw new APIException(ProblemEnum.PROBLEM_NOT_FOUND);
        }
        return "更新成功";
    }

    @Override
    @Transactional
    public String createProblem(AdminCreateProblemDTO problem) {
        // 题目DisplayId查询
        if (ObjectUtils.isNotEmpty(problem.getDisplayId())) {
            LambdaQueryWrapper<Problem> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Problem::getDisplayId, problem.getDisplayId());
            List<Problem> problems = problemMapper.selectList(queryWrapper);
            if (!problems.isEmpty()) {
                throw new APIException(ProblemEnum.PROBLEM_ALREADY_EXIST);
            }
        }
        // 获取用户信息
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);
        if (ObjectUtils.isEmpty(userJson)) {
            throw new APIException(AuthStatusEnum.TOKEN_EXPIRED);
        }
        JSONObject userInfo = JSONObject.parseObject(userJson);

        // 构建Problem对象
        Problem newProblem = Problem.builder()
                .title(problem.getTitle())
                .judgeMode(problem.getJudgeMode() == 0 ? "default" : problem.getJudgeMode() == 1 ? "spj" : "interactive")
                .title(problem.getTitle())
                .type(problem.getProblemType())
                .timeLimit(problem.getTimeLimit())
                .memoryLimit(problem.getMemoryLimit())
                .stackLimit(problem.getStackLimit())
                .description(problem.getProblemDesc())
                .input(problem.getInputDesc())
                .output(problem.getOutputDesc())
                .source(1)
                .difficulty(problem.getSelectedDifficulty())
                .hint(problem.getHintDesc())
                .auth(problem.getAuth())
                .ioScore(100)
                .codeShare(problem.getShare())
                .openCaseResult(problem.getJudgeCaseStatus())
                .isRemoveEndBlank(problem.getRemoveBlank())
                .caseVersion("1.0.0")
                .isUploadCase(false)
                .createdUser((Integer) userInfo.get("uid"))
                .modifiedUser((Integer) userInfo.get("uid"))
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        // 字段特殊处理
        // 输入输出样例
        JSONObject inputJson = new JSONObject();
        JSONObject outputJson = new JSONObject();
        for (AdminCreateProblemSampleDTO sample : problem.getSamples()) {
            inputJson.put(sample.getInput(), sample.getInput());
            outputJson.put(sample.getOutput(), sample.getOutput());
        }
        newProblem.setInputExamples(inputJson.toJSONString());
        newProblem.setOutputExamples(outputJson.toJSONString());

        // ACM OI模式
        if (problem.getProblemType() == 0) {
            // ACM模式
            newProblem.setIoScore(100);
            newProblem.setJudgeCaseMode(problem.getAcmJudgeCaseMode() == 1 ? Constants.JudgeCaseMode.ERGODIC_WITHOUT_ERROR.toString() : Constants.JudgeCaseMode.DEFAULT.toString());
        } else {
            // OI模式
            int totalScore = 0;
            for (AdminCreateProblemSampleDTO sample : problem.getSamples()) {
                totalScore += sample.getScore();
            }
            newProblem.setIoScore(totalScore);
            // OI判题模式
            String caseMode = "";
            if (problem.getOiJudgeCaseMode() == 0) {
                caseMode = Constants.JudgeCaseMode.DEFAULT.toString();
            } else if (problem.getOiJudgeCaseMode() == 1) {
                caseMode = Constants.JudgeCaseMode.SUBTASK_LOWEST.toString();
            } else {
                caseMode = Constants.JudgeCaseMode.SUBTASK_AVERAGE.toString();
            }
            newProblem.setJudgeCaseMode(caseMode);

        }

        // 用户文件
        if (problem.getUserJudgeFile()) {
            JSONObject userFiles = new JSONObject();
            for (AdminCreateProblemFileDTO file : problem.getUserFiles()) {
                userFiles.put(file.getName(), file.getCode());
            }
            newProblem.setUserExtraFile(userFiles.toJSONString());
        }
        // 特判文件
        if (problem.getSpjJudgeFile()) {
            JSONObject spjFiles = new JSONObject();
            for (AdminCreateProblemFileDTO file : problem.getSpjFiles()) {
                spjFiles.put(file.getName(), file.getCode());
            }
            newProblem.setJudgeExtraFile(spjFiles.toJSONString());
        }
        // 特判或者交互模式
        if (problem.getJudgeMode() == 1 | problem.getJudgeMode() == 2) {
            if ("C++".equals(problem.getSpjLanguage()) || "C".equals(problem.getSpjLanguage())) {
                newProblem.setSpjCode(problem.getSpjCode());
                newProblem.setSpjLanguage(problem.getSpjLanguage());
            }
        }
        // 将题目信息插入数据库
        try {
            problemMapper.insert(newProblem);
        } catch (Exception e) {
            log.atError().log(e.toString());
            throw new APIException(ProblemEnum.PROBLEM_CREATE_FAILED);
        }
        if (ObjectUtils.isNotEmpty(newProblem.getId())) {
            // 处理提交语言
            if (problem.getSelectedLanguages().isEmpty()) {
                throw new APIException(ProblemEnum.MUST_HAVE_ONE_LANGUAGE);
            }
            List<ProblemLanguage> languages = new ArrayList<>();
            for (Long languageId : problem.getSelectedLanguages()) {
                ProblemLanguage language = ProblemLanguage.builder()
                        .pid(newProblem.getId())
                        .lid(languageId)
                        .build();
                languages.add(language);
            }
            try {
                problemLanguageEntityMapper.saveBatch(languages);
            } catch (Exception e) {
                log.atError().log(e.toString());
                throw new APIException(ProblemEnum.LANGUAGE_SAVE_FAILED);
            }
            // 处理displayId
            if (ObjectUtils.isNotEmpty(problem.getDisplayId())) {
                newProblem.setDisplayId(problem.getDisplayId());
            } else {
                newProblem.setDisplayId("P" + newProblem.getId());
                problemMapper.updateById(newProblem);
            }
            // 更新displayId
            LambdaUpdateWrapper<Problem> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Problem::getId, newProblem.getId())
                    .set(Problem::getDisplayId, newProblem.getDisplayId())
                    .set(Problem::getUpdateTime, new Date());
            problemMapper.update(null, updateWrapper);
        } else {
            log.atError().log("创建题目后获取题目ID失败");
            throw new APIException(ProblemEnum.PROBLEM_CREATE_FAILED);
        }

        return "创建成功";
    }

}
