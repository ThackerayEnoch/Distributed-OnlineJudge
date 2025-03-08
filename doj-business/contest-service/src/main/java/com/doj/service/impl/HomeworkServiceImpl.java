package com.doj.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.doj.constant.AuthConstants;
import com.doj.domain.JudgeCase;
import com.doj.mapper.ContestMapper;
import com.doj.mapper.ContestProblemMapper;
import com.doj.mapper.ContestRecordMapper;
import com.doj.pojo.dto.HomeworkDTO;
import com.doj.pojo.dto.StatusDetailJudgeDTO;
import com.doj.pojo.vo.PersonalHomeworkProblemsVO;
import com.doj.pojo.vo.StatusDetailVO;
import com.doj.pojo.vo.SubmissionStatusVO;
import com.doj.pojo.vo.TestCaseVO;
import com.doj.pojo.vo.HomeworkProblemsStatusVO;
import com.doj.pojo.vo.HomeworkSummaryVO;
import com.doj.pojo.vo.HomeworksVO;
import com.doj.service.HomeworkService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.concurrent.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 作业服务实现类
 *
 * @author ThackerayEnoch
 * @since 2025/1/24 20:03
 */
@Slf4j
@Service
@Transactional
@AllArgsConstructor
public class HomeworkServiceImpl implements HomeworkService {

    private ContestMapper contestMapper;
    private ContestProblemMapper contestProblemMapper;
    private ContestRecordMapper contestRecordMapper;
    private final RedisTemplate<String, String> redisTemplate;
    private HttpServletRequest request;

    /**
     * 获取所有作业
     *
     * @param currentPage 当前页
     * @return 作业列表
     */
    @Override
    public List<HomeworksVO> getHomeworks(int currentPage) {
        // Retrieve the token from the request header
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // Retrieve user JSON object from Redis using the token
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);

        JSONObject userInfo = JSONObject.parseObject(userJson);


        List<HomeworkDTO> result = contestMapper.getHomeworks(currentPage, 30, (Integer) userInfo.get("uid"));
        List<HomeworksVO> res = new ArrayList<>();
        for (HomeworkDTO homeworkDTO : result) {
            HomeworksVO homeworksVO = new HomeworksVO();
            homeworksVO.setId(homeworkDTO.getId());
            homeworksVO.setUid(homeworkDTO.getUid());
            homeworksVO.setAuth(homeworkDTO.getAuth());
            homeworksVO.setVisible(homeworkDTO.getVisible());
            homeworksVO.setTotal(homeworkDTO.getTotal());
            homeworksVO.setSolved(homeworkDTO.getSolved());
            homeworksVO.setNickname(homeworkDTO.getNickname());
            homeworksVO.setDescription(homeworkDTO.getDescription());
            homeworksVO.setTitle(homeworkDTO.getTitle());
            homeworksVO.setStartTime(homeworkDTO.getStartTime());
            homeworksVO.setEndTime(homeworkDTO.getEndTime());
            res.add(homeworksVO);
        }
        return res;
    }

    @Override
    @Cacheable(value = "getHomeworksCount")
    public Integer getHomeworksCount() {
        return contestMapper.getHomeworksCount();
    }

    @Override
    public List<HomeworksVO> searchHomeworks(int currentPage, String type, String homeworkName) {
        // Retrieve the token from the request header
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // Retrieve user JSON object from Redis using the token
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);

        JSONObject userInfo = JSONObject.parseObject(userJson);

        List<HomeworkDTO> result = contestMapper.searchHomeworks(currentPage, 30, (Integer) userInfo.get("uid"), homeworkName, type);
        List<HomeworksVO> res = new ArrayList<>();
        for (HomeworkDTO homeworkDTO : result) {
            HomeworksVO homeworksVO = new HomeworksVO();
            homeworksVO.setId(homeworkDTO.getId());
            homeworksVO.setUid(homeworkDTO.getUid());
            homeworksVO.setAuth(homeworkDTO.getAuth());
            homeworksVO.setVisible(homeworkDTO.getVisible());
            homeworksVO.setTotal(homeworkDTO.getTotal());
            homeworksVO.setSolved(homeworkDTO.getSolved());
            homeworksVO.setNickname(homeworkDTO.getNickname());
            homeworksVO.setDescription(homeworkDTO.getDescription());
            homeworksVO.setTitle(homeworkDTO.getTitle());
            homeworksVO.setStartTime(homeworkDTO.getStartTime());
            homeworksVO.setEndTime(homeworkDTO.getEndTime());
            res.add(homeworksVO);
        }
        return res;
    }

    @Override
    public Integer searchHomeworksCount(String type, String homeworkName) {
        // Retrieve the token from the request header
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // Retrieve user JSON object from Redis using the token
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);

        JSONObject userInfo = JSONObject.parseObject(userJson);
        return contestMapper.searchHomeworksCount(type, homeworkName, (Integer) userInfo.get("uid"));
    }

    @Override
    public HomeworkSummaryVO searchHomeworksById(Long homeworkId) {
        // Retrieve the token from the request header
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // Retrieve user JSON object from Redis using the token
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);

        JSONObject userInfo = JSONObject.parseObject(userJson);
        HomeworkSummaryVO homeworkDTO = contestMapper.searchHomeworksById(homeworkId, (Integer) userInfo.get("uid"));
        return homeworkDTO;
    }

    @Override
    public List<PersonalHomeworkProblemsVO> searchProblemsByHomeworkId(Long homeworkId) {
        // Retrieve the token from the request header
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // Retrieve user JSON object from Redis using the token
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);

        JSONObject userInfo = JSONObject.parseObject(userJson);
        return contestProblemMapper.searchProblemsByHomeworkId(homeworkId, (Integer) userInfo.get("uid"));
    }

    @Override
    public List<HomeworkProblemsStatusVO> searchProblemsStatusByHomeworkId(Long homeworkId) {
        return contestProblemMapper.searchProblemsStatusByHomeworkId(homeworkId);
    }

    @Override
    public List<SubmissionStatusVO> searchSubmissionStatusesByHomeworkId(int currentPage, Long homeworkId, Boolean type) {
        // Retrieve the token from the request header
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // Retrieve user JSON object from Redis using the token
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);

        JSONObject userInfo = JSONObject.parseObject(userJson);
        return contestRecordMapper.searchSubmissionStatusesByHomeworkId(currentPage, 30, homeworkId, (Integer) userInfo.get("uid"), type);
    }

    @Override
    public Integer searchSubmissionStatusesCountByHomeworkId(Long homeworkId, Boolean type) {
        // Retrieve the token from the request header
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // Retrieve user JSON object from Redis using the token
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);

        JSONObject userInfo = JSONObject.parseObject(userJson);
        return contestRecordMapper.searchSubmissionStatusesCountByHomeworkId(homeworkId, (Integer) userInfo.get("uid"), type);
    }

    @Override
    public StatusDetailVO searchSubmissionStatusesById(Long submitId) {
        StatusDetailJudgeDTO judge = contestRecordMapper.getJudgeBySubmitId(submitId);
        List<JudgeCase> cases = contestRecordMapper.getJudgeCasesBySubmitId(submitId);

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

    @Override
    public Boolean searchAuthByHomeworkId(Long homeworkId) {
        // Retrieve the token from the request header
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // Retrieve user JSON object from Redis using the token
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);

        JSONObject userInfo = JSONObject.parseObject(userJson);
        JSONObject res =  contestMapper.searchAuthByHomeworkId(homeworkId, (Integer) userInfo.get("uid"));
        if(res == null) {
            return false;
        }
        return true;
    }

    @Override
    public List<Map<String,Object>> searchRankByHomeworkId(Long homeworkId) {
        int totalProblems = contestRecordMapper.getHomeworkProblemsCount(homeworkId);
        int cnt = (int) Math.ceil(totalProblems / 20.0);

        ExecutorService executor = Executors.newFixedThreadPool(cnt);
        List<Future<List<Map<String, Object>>>> futures = new ArrayList<>();

        for (int i = 0; i < cnt; i++) {
            final int num = i * 20;
            futures.add(executor.submit(() -> {
                List<Integer> problemIds = new ArrayList<>();
                for (int j = num; j < num + 20 && j < totalProblems; j++) {
                    problemIds.add(j);
                }
                return contestRecordMapper.getRankByHomeworkId(homeworkId, problemIds);
            }));
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Future<List<Map<String, Object>>> future : futures) {
            try {
                result.addAll(future.get());
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }

        executor.shutdown();
        return result;
    }
    
}
